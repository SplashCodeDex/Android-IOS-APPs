#!/usr/bin/env bash
set -euo pipefail

# DeXStudio Affected-App & Core SDK Matrix Detector
# Auto-discovers apps under apps/<slug>/ and classifies git changes (or explicit flags)
# into matrix outputs for .github/workflows/ci.yml.

SCRIPT_DIR="$(cd "$(dirname "${BASH_SOURCE[0]}")" && pwd)"
ROOT_DIR="$(cd "$SCRIPT_DIR/.." && pwd)"

BASE_REF=""
HEAD_REF="HEAD"
DIFF_MODE="two-dot"
FORCE_ALL="false"
FORCE_APPS=""
FORCE_CORE_SDK="false"
CHANGED_FILES_PATH=""
CANARY_LIMIT="${CANARY_LIMIT:-5}"
GITHUB_OUTPUT_PATH=""

usage() {
    cat <<'EOF'
Usage: scripts/detect-affected.sh [options]
  --base <ref>               Base git SHA/ref
  --head <ref>               Head git SHA/ref (default: HEAD)
  --diff-mode <mode>         two-dot (base..head) or three-dot (base...head)
  --all                      Run Core SDK + all discovered apps on Android/Desktop and iOS
  --apps <csv>               Run specific comma-separated app slugs
  --core-sdk                 Force Core SDK checks on
  --changed-files <path>     Read changed repo-relative paths from file instead of git diff
  --canary-limit <int>       Max app count before switching Core SDK/global blasts to canary set (default: 5)
  --github-output <path>     Append outputs to GitHub Actions GITHUB_OUTPUT file
EOF
}

while [[ $# -gt 0 ]]; do
    case "$1" in
        --base)
            BASE_REF="${2:-}"
            shift 2
            ;;
        --head)
            HEAD_REF="${2:-HEAD}"
            shift 2
            ;;
        --diff-mode)
            DIFF_MODE="${2:-two-dot}"
            shift 2
            ;;
        --all)
            FORCE_ALL="true"
            shift
            ;;
        --apps)
            FORCE_APPS="${2:-}"
            shift 2
            ;;
        --core-sdk)
            FORCE_CORE_SDK="true"
            shift
            ;;
        --changed-files)
            CHANGED_FILES_PATH="${2:-}"
            shift 2
            ;;
        --canary-limit)
            CANARY_LIMIT="${2:-5}"
            shift 2
            ;;
        --github-output)
            GITHUB_OUTPUT_PATH="${2:-}"
            shift 2
            ;;
        -h|--help)
            usage
            exit 0
            ;;
        *)
            echo "Error: Unknown argument: $1" >&2
            usage >&2
            exit 1
            ;;
    esac
done

if [[ "$DIFF_MODE" != "two-dot" && "$DIFF_MODE" != "three-dot" ]]; then
    echo "Error: --diff-mode must be 'two-dot' or 'three-dot' (got '$DIFF_MODE')" >&2
    exit 1
fi

export DEXSTUDIO_ROOT_DIR="$ROOT_DIR"
export DEXSTUDIO_BASE_REF="$BASE_REF"
export DEXSTUDIO_HEAD_REF="$HEAD_REF"
export DEXSTUDIO_DIFF_MODE="$DIFF_MODE"
export DEXSTUDIO_FORCE_ALL="$FORCE_ALL"
export DEXSTUDIO_FORCE_APPS="$FORCE_APPS"
export DEXSTUDIO_FORCE_CORE_SDK="$FORCE_CORE_SDK"
export DEXSTUDIO_CHANGED_FILES_PATH="$CHANGED_FILES_PATH"
export DEXSTUDIO_CANARY_LIMIT="$CANARY_LIMIT"
export DEXSTUDIO_GITHUB_OUTPUT_PATH="$GITHUB_OUTPUT_PATH"

python3 <<'PYEOF'
import json
import os
import re
import subprocess
import sys
from pathlib import Path

root = Path(os.environ["DEXSTUDIO_ROOT_DIR"])
base_ref = os.environ["DEXSTUDIO_BASE_REF"].strip()
head_ref = os.environ["DEXSTUDIO_HEAD_REF"].strip() or "HEAD"
diff_mode = os.environ["DEXSTUDIO_DIFF_MODE"].strip()
force_all = os.environ["DEXSTUDIO_FORCE_ALL"] == "true"
force_apps_raw = os.environ["DEXSTUDIO_FORCE_APPS"].strip()
force_core_sdk = os.environ["DEXSTUDIO_FORCE_CORE_SDK"] == "true"
changed_files_path = os.environ["DEXSTUDIO_CHANGED_FILES_PATH"].strip()
canary_limit = int(os.environ["DEXSTUDIO_CANARY_LIMIT"] or "5")
github_output_path = os.environ["DEXSTUDIO_GITHUB_OUTPUT_PATH"].strip()

apps_dir = root / "apps"
all_apps = []
if apps_dir.is_dir():
    for entry in sorted(apps_dir.iterdir(), key=lambda p: p.name):
        if not entry.is_dir():
            continue
        if (
            (entry / "shared" / "build.gradle.kts").is_file()
            and (entry / "android" / "build.gradle.kts").is_file()
            and (entry / "desktop" / "build.gradle.kts").is_file()
        ):
            all_apps.append(entry.name)

all_apps_set = set(all_apps)


def select_canary_apps(direct_android: set[str], direct_ios: set[str]) -> tuple[list[str], str]:
    if len(all_apps) <= canary_limit:
        return list(all_apps), f"all {len(all_apps)} apps (<= canary limit {canary_limit})"
    env_canaries = os.environ.get("CANARY_APPS", "").strip()
    if env_canaries:
        raw = [x.strip() for x in env_canaries.split(",") if x.strip()]
    else:
        raw = ["apphide", "calculator", "timer"]
    canary = [a for a in raw if a in all_apps_set]
    if not canary:
        canary = all_apps[:3]
    return canary, f"canary set {canary} (> canary limit {canary_limit}, total apps: {len(all_apps)})"


def is_ignored(path: str) -> bool:
    if path.endswith(".md"):
        return True
    if path.startswith("docs/") or path.startswith(".agents/"):
        return True
    if path == ".gitignore" or os.path.basename(path).startswith("LICENSE"):
        return True
    if path == ".github/workflows/release-app.yml":
        return True
    if path.startswith("apps/"):
        parts = path.split("/")
        if len(parts) >= 3 and parts[2] == "store":
            return True
    return False


def is_global_build(path: str) -> bool:
    if path in {
        "build.gradle.kts",
        "settings.gradle.kts",
        "gradle.properties",
        "gradlew",
        "gradlew.bat",
        ".github/workflows/ci.yml",
        "scripts/detect-affected.sh",
    }:
        return True
    if path.startswith("gradle/"):
        return True
    return False


def git_commit_exists(ref: str) -> bool:
    if not ref or re.fullmatch(r"0+", ref):
        return False
    res = subprocess.run(
        ["git", "-C", str(root), "rev-parse", "--verify", "--quiet", f"{ref}^{{commit}}"],
        stdout=subprocess.DEVNULL,
        stderr=subprocess.DEVNULL,
    )
    return res.returncode == 0


run_core_sdk = force_core_sdk
android_apps: set[str] = set()
ios_apps: set[str] = set()
reason = ""

if force_all:
    run_core_sdk = True
    android_apps.update(all_apps)
    ios_apps.update(all_apps)
    reason = f"Forced full run (--all): Core SDK + {len(all_apps)} app(s)."
elif force_apps_raw:
    requested = [x.strip() for x in force_apps_raw.split(",") if x.strip()]
    unknown = [x for x in requested if x not in all_apps_set]
    if unknown:
        print(
            f"Error: Unknown app(s) in --apps={force_apps_raw}: {unknown}. Available apps: {all_apps}",
            file=sys.stderr,
        )
        sys.exit(1)
    android_apps.update(requested)
    ios_apps.update(requested)
    reason = f"Manual app selection (--apps={','.join(requested)}, run_core_sdk={str(run_core_sdk).lower()})."
else:
    changed_files: list[str] | None = None
    diff_note = ""

    if changed_files_path:
        cf_file = Path(changed_files_path)
        if not cf_file.is_file():
            print(f"Error: --changed-files path does not exist: {changed_files_path}", file=sys.stderr)
            sys.exit(1)
        changed_files = [
            line.strip().lstrip("./")
            for line in cf_file.read_text(encoding="utf-8").splitlines()
            if line.strip()
        ]
        diff_note = f"from {changed_files_path}"
    else:
        if not git_commit_exists(head_ref):
            print(f"Error: Head ref '{head_ref}' could not be resolved.", file=sys.stderr)
            sys.exit(1)

        effective_range = None
        if git_commit_exists(base_ref):
            sep = "..." if diff_mode == "three-dot" else ".."
            effective_range = f"{base_ref}{sep}{head_ref}"
        elif diff_mode == "two-dot" and git_commit_exists(f"{head_ref}~1"):
            effective_range = f"{head_ref}~1..{head_ref}"

        if effective_range is None:
            run_core_sdk = True
            selected, scope_desc = select_canary_apps(android_apps, ios_apps)
            android_apps.update(selected)
            ios_apps.update(selected)
            reason = f"Base ref missing/unresolvable ('{base_ref}'); fallback to Core SDK + {scope_desc}."
        else:
            diff_res = subprocess.run(
                ["git", "-C", str(root), "diff", "--name-only", effective_range],
                capture_output=True,
                text=True,
                check=False,
            )
            if diff_res.returncode != 0:
                run_core_sdk = True
                selected, scope_desc = select_canary_apps(android_apps, ios_apps)
                android_apps.update(selected)
                ios_apps.update(selected)
                reason = f"git diff failed for '{effective_range}'; fallback to Core SDK + {scope_desc}."
            else:
                changed_files = [line.strip() for line in diff_res.stdout.splitlines() if line.strip()]
                diff_note = f"diff {effective_range}"

    if changed_files is not None:
        global_or_core_hit = False
        ignored_count = 0
        for path in changed_files:
            if is_ignored(path):
                ignored_count += 1
                continue
            if is_global_build(path):
                run_core_sdk = True
                global_or_core_hit = True
                continue
            if path.startswith("dexstudio-core-sdk/"):
                run_core_sdk = True
                global_or_core_hit = True
                continue
            if path.startswith("apps/"):
                parts = path.split("/", 2)
                if len(parts) >= 2:
                    slug = parts[1]
                    rest = parts[2] if len(parts) > 2 else ""
                    if slug not in all_apps_set:
                        continue
                    if rest.startswith("store/") or rest.endswith(".md"):
                        ignored_count += 1
                        continue
                    if rest.startswith("android/") or rest.startswith("desktop/"):
                        android_apps.add(slug)
                    elif rest.startswith("ios/"):
                        ios_apps.add(slug)
                    else:
                        android_apps.add(slug)
                        ios_apps.add(slug)

        if global_or_core_hit:
            selected, scope_desc = select_canary_apps(android_apps, ios_apps)
            android_apps.update(selected)
            ios_apps.update(selected)
            reason = f"Core SDK or global build/CI change ({diff_note}); running Core SDK + {scope_desc}."
        elif android_apps or ios_apps or run_core_sdk:
            reason = (
                f"Targeted change ({diff_note}): "
                f"android/desktop={sorted(android_apps)}, ios={sorted(ios_apps)}, "
                f"core_sdk={str(run_core_sdk).lower()}."
            )
        else:
            reason = (
                f"No build-affecting changes ({diff_note}; "
                f"{len(changed_files)} changed file(s), {ignored_count} ignored)."
            )

all_apps_sorted = sorted(all_apps)
android_sorted = [a for a in all_apps_sorted if a in android_apps]
ios_sorted = [a for a in all_apps_sorted if a in ios_apps]

outputs = {
    "all_apps_json": json.dumps(all_apps_sorted, separators=(",", ":")),
    "run_core_sdk": "true" if run_core_sdk else "false",
    "android_apps_json": json.dumps(android_sorted, separators=(",", ":")),
    "ios_apps_json": json.dumps(ios_sorted, separators=(",", ":")),
    "has_android_apps": "true" if android_sorted else "false",
    "has_ios_apps": "true" if ios_sorted else "false",
    "reason": reason.replace("\n", " ").strip(),
}

if github_output_path:
    with open(github_output_path, "a", encoding="utf-8") as fh:
        for key, val in outputs.items():
            fh.write(f"{key}={val}\n")

for key, val in outputs.items():
    print(f"{key}={val}")
PYEOF
