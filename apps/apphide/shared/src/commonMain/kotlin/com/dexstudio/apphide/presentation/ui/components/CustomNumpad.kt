package com.dexstudio.apphide.presentation.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.dexstudio.core.sharedui.designsystem.theme.DeXStudioTheme
import com.dexstudio.core.sharedui.util.pressScale

@Composable
fun CustomNumpad(
    onDigitClick: (String) -> Unit,
    onBackspaceClick: () -> Unit,
    modifier: Modifier = Modifier,
) {
    val keys = listOf(
        listOf("1", "2", "3"),
        listOf("4", "5", "6"),
        listOf("7", "8", "9"),
        listOf("", "0", "DEL"),
    )

    Column(
        verticalArrangement = Arrangement.spacedBy(16.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        modifier = modifier.fillMaxWidth(),
    ) {
        keys.forEach { row ->
            Row(
                horizontalArrangement = Arrangement.spacedBy(24.dp),
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
            ) {
                Spacer(modifier = Modifier.weight(1f))
                row.forEach { key ->
                    when (key) {
                        "" -> Box(modifier = Modifier.size(72.dp))
                        "DEL" -> Box(
                            modifier = Modifier
                                .size(72.dp)
                                .pressScale(onClick = onBackspaceClick),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = "⌫",
                                style = DeXStudioTheme.textStyles.tileHeading,
                                color = Color(0xFF8E8E93),
                            )
                        }
                        else -> Box(
                            modifier = Modifier
                                .size(72.dp)
                                .background(Color(0xFF1C1C1E), CircleShape)
                                .pressScale(onClick = { onDigitClick(key) }),
                            contentAlignment = Alignment.Center,
                        ) {
                            Text(
                                text = key,
                                style = DeXStudioTheme.textStyles.displayHero,
                                color = Color.White,
                                textAlign = TextAlign.Center,
                            )
                        }
                    }
                }
                Spacer(modifier = Modifier.weight(1f))
            }
        }
    }
}
