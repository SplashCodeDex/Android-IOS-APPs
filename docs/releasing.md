# Releasing & Scaling DeXStudio Apps

DeXStudio is structured to scale to **100+ apps** inside a single monorepo without rebuilding untouched apps, duplicating signing configs, or crowding a single GitHub Releases feed.

---

## 1. Affected-Only CI & Canary Strategy

Every push and pull request runs [`.github/workflows/ci.yml`](../.github/workflows/ci.yml), which calls [`scripts/detect-affected.sh`](../scripts/detect-affected.sh):

- **Auto-discovery (`settings.gradle.kts` & `detect-affected.sh`):** Any directory under `apps/<slug>/` containing `shared/`, `android/`, and `desktop/` `build.gradle.kts` files is discovered automatically.
- **Per-app isolation:**
  - Editing `apps/<slug>/android/` or `apps/<slug>/desktop/` tests and builds **only that app** on Ubuntu (`-PactiveApp=<slug>`), skipping macOS runners completely.
  - Editing `apps/<slug>/ios/` tests and builds **only that app** on macOS (`-PactiveApp=<slug>`).
  - Editing `apps/<slug>/shared/` tests and builds **only that app** across Android, Desktop, and iOS.
  - Editing `apps/<slug>/store/`, `docs/`, or `*.md` skips builds completely.
- **Core SDK & global build changes (`dexstudio-core-sdk/**`, `gradle/**`, root `build.gradle.kts`):**
  - Always runs Core SDK tests with `-PactiveApp=none`.
  - When `total_apps <= 5` (default `CANARY_LIMIT=5`), tests **all** discovered apps.
  - When `total_apps > 5`, tests the **canary set** (`CANARY_APPS`, default `apphide,calculator,timer`) plus any directly modified apps, keeping PR CI fast at 100+ apps.
  - You can run a full portfolio sweep anytime via **Actions → DeXStudio KMP CI → Run workflow**.

---

## 2. Per-App Release CD Workflow

[`.github/workflows/release-app.yml`](../.github/workflows/release-app.yml) builds and publishes **one app at a time** so all 100+ apps keep independent release lifecycles.

### Triggering a Release

1. **Manual dispatch (recommended for store tracks):**
   Open **GitHub → Actions → Release DeXStudio App → Run workflow** and choose:
   - `app`: app slug under `apps/` (e.g. `timer`)
   - `version_name` / `version_code`: optional overrides (default: `android/build.gradle.kts` `versionName` and `github.run_number`)
   - `platforms`: `all`, `android`, `desktop`, `ios`, or `android-and-desktop`
   - `android_play_track`: `none`, `internal`, `alpha`, `beta`, or `production`
   - `android_play_status`: `draft` or `completed`
   - `ios_upload_testflight`: `true` to archive and upload a signed `.ipa` to TestFlight

2. **Per-app Git tag (staging build):**
   ```bash
   git tag apps/timer/v1.0.0
   git push origin apps/timer/v1.0.0
   ```
   This builds signed Android (`.aab`/`.apk`), Desktop (`.deb`/`.dmg`/`.msi`), and Release iOS simulator verification artifacts and uploads them as workflow artifacts without publishing to store tracks.

---

## 3. Centralized Android Release Signing

Android release signing is configured once in root [`build.gradle.kts`](../build.gradle.kts) via environment variables (`ANDROID_KEYSTORE_PATH`, `ANDROID_STORE_PASSWORD`, `ANDROID_KEY_ALIAS`, `ANDROID_KEY_PASSWORD`) so every app inherits the same configuration-cache-safe setup.

> [!CAUTION]
> **Generate a brand-new upload keystore before publishing.**
> A legacy `my-upload-key.jks` file was previously tracked in Git history and has been removed. **Never** reuse that key for production apps.

Generate a fresh upload keystore locally:
```bash
keytool -genkeypair -v \
  -keystore dexstudio-upload.jks \
  -alias dexstudio-upload \
  -keyalg RSA -keysize 2048 -validity 10000
```
Then base64-encode it (without storing the `.jks` file in Git; `*.jks` is ignored by `.gitignore`):
```bash
base64 -w 0 dexstudio-upload.jks   # Linux
base64 -i dexstudio-upload.jks        # macOS
```

---

## 4. Required GitHub Actions Secrets

Configure these under **Repository Settings → Secrets and variables → Actions** (or per-environment secrets for production approvals):

| Secret | Required For | Description |
| --- | --- | --- |
| `ANDROID_KEYSTORE_BASE64` | Signed Android `.aab`/`.apk` | Base64-encoded `.jks` upload keystore |
| `ANDROID_STORE_PASSWORD` | Signed Android `.aab`/`.apk` | Keystore password |
| `ANDROID_KEY_ALIAS` | Signed Android `.aab`/`.apk` | Key alias (e.g. `dexstudio-upload`) |
| `ANDROID_KEY_PASSWORD` | Signed Android `.aab`/`.apk` | Key password |
| `GOOGLE_PLAY_SERVICE_ACCOUNT_JSON` | Google Play upload (`track != none`) | Google Cloud service account JSON granted Play Console release permissions |
| `APPLE_CERTIFICATE_BASE64` | Signed iOS `.ipa` / TestFlight | Base64-encoded Apple Distribution `.p12` certificate |
| `APPLE_CERTIFICATE_PASSWORD` | Signed iOS `.ipa` / TestFlight | Password for the `.p12` certificate |
| `APPLE_PROVISIONING_PROFILE_BASE64` | Signed iOS `.ipa` / TestFlight | Base64-encoded App Store distribution `.mobileprovision` |
| `APPLE_TEAM_ID` | Signed iOS `.ipa` / TestFlight | 10-character Apple Developer Team ID |
| `APP_STORE_CONNECT_API_KEY_ID` | TestFlight upload | App Store Connect API Key ID |
| `APP_STORE_CONNECT_API_ISSUER_ID` | TestFlight upload | App Store Connect Issuer UUID |
| `APP_STORE_CONNECT_API_KEY_BASE64` | TestFlight upload | Base64-encoded `.p8` private key |

> [!NOTE]
> If you scale to separate bundle IDs on iOS without wildcard provisioning profiles, consider migrating `ios_upload_testflight` to Fastlane `match` so one certificate/profile repository manages all 100+ provisioning profiles automatically.

---

## 5. Store Metadata-as-Code

Every app created directly or via `./scripts/new-app.sh` stores its release notes and listing text under `apps/<slug>/store/`:

```
apps/<slug>/store/
├── android/
│   ├── en-US/
│   │   ├── title.txt
│   │   ├── short_description.txt
│   │   └── full_description.txt
│   └── whatsnew/
│       └── whatsnew-en-US          # Passed automatically to Google Play upload
└── ios/
    └── en-US/
        ├── name.txt
        ├── subtitle.txt
        ├── description.txt
        └── release_notes.txt
```

Editing files under `apps/<slug>/store/` does not trigger Kotlin/Xcode compilation in CI.
