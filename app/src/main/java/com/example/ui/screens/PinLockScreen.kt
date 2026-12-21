package com.example.ui.screens

import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Check
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.ui.UiStrings
import com.example.ui.components.DeveloperFooter
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.WarningRose

@Composable
fun PinLockScreen(
    expectedLength: Int,
    strings: UiStrings,
    onSubmitPin: (String) -> Boolean
) {
    val dotCount = expectedLength.coerceIn(4, 6)
    var pin by remember { mutableStateOf("") }
    var isError by remember { mutableStateOf(false) }

    fun attemptUnlock(candidate: String) {
        if (candidate.length < 4) return
        val ok = onSubmitPin(candidate)
        if (!ok) {
            isError = true
            pin = ""
        }
    }

    fun handleDigit(digit: String) {
        if (pin.length >= 6) return
        isError = false
        val updated = pin + digit
        pin = updated
        if (updated.length == dotCount) {
            attemptUnlock(updated)
        }
    }

    Box(
        modifier = Modifier
            .fillMaxSize()
            .background(Brush.verticalGradient(listOf(NavyDeep, NavyMid, Color(0xFF0A1D35))))
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .statusBarsPadding()
                .navigationBarsPadding(),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Spacer(modifier = Modifier.weight(1f))

            Box(
                modifier = Modifier
                    .size(72.dp)
                    .clip(CircleShape)
                    .background(SkyLight.copy(alpha = 0.16f))
                    .border(1.5.dp, SkyLight.copy(alpha = 0.5f), CircleShape),
                contentAlignment = Alignment.Center
            ) {
                Icon(Icons.Rounded.Lock, contentDescription = strings.pinLockTitle, tint = SkyLight, modifier = Modifier.size(34.dp))
            }

            Spacer(modifier = Modifier.height(16.dp))
            Text(strings.pinLockTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = Color.White, textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(6.dp))
            Text(strings.pinLockSubtitle, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFBAE6FD), textAlign = TextAlign.Center)
            Spacer(modifier = Modifier.height(26.dp))

            Row(horizontalArrangement = Arrangement.spacedBy(14.dp)) {
                repeat(dotCount) { index ->
                    val filled = index < pin.length
                    Box(
                        modifier = Modifier
                            .size(16.dp)
                            .clip(CircleShape)
                            .background(when { isError -> WarningRose; filled -> SkyLight; else -> Color.White.copy(alpha = 0.18f) })
                            .border(1.5.dp, if (isError) WarningRose else Color.White.copy(alpha = 0.5f), CircleShape)
                    )
                }
            }

            Spacer(modifier = Modifier.height(12.dp))
            Text(
                text = if (isError) strings.pinWrongError else " ",
                style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                color = Color(0xFFFDA4AF),
                textAlign = TextAlign.Center
            )
            Spacer(modifier = Modifier.height(20.dp))

            val rows = listOf(
                listOf("1", "2", "3"),
                listOf("4", "5", "6"),
                listOf("7", "8", "9"),
                listOf("DEL", "0", "OK")
            )
            Column(verticalArrangement = Arrangement.spacedBy(14.dp), horizontalAlignment = Alignment.CenterHorizontally) {
                rows.forEach { row ->
                    Row(horizontalArrangement = Arrangement.spacedBy(24.dp)) {
                        row.forEach { key ->
                            when (key) {
                                "DEL" -> Box(
                                    modifier = Modifier.size(70.dp).clip(CircleShape).clickable {
                                        if (pin.isNotEmpty()) { pin = pin.dropLast(1); isError = false }
                                    }.testTag("pin_backspace"),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Backspace", tint = Color.White, modifier = Modifier.size(25.dp))
                                }
                                "OK" -> Surface(
                                    modifier = Modifier.size(70.dp).clip(CircleShape).clickable(enabled = pin.length >= 4) {
                                        attemptUnlock(pin)
                                    },
                                    shape = CircleShape,
                                    color = if (pin.length >= 4) SuccessGreen else Color.White.copy(alpha = 0.08f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Icon(Icons.Rounded.Check, contentDescription = "Unlock", tint = Color.White, modifier = Modifier.size(26.dp))
                                    }
                                }
                                else -> Surface(
                                    modifier = Modifier.size(70.dp).clip(CircleShape).clickable { handleDigit(key) }.testTag("pin_key_$key"),
                                    shape = CircleShape,
                                    color = Color.White.copy(alpha = 0.12f)
                                ) {
                                    Box(contentAlignment = Alignment.Center) {
                                        Text(key, fontSize = 25.sp, fontWeight = FontWeight.SemiBold, color = Color.White)
                                    }
                                }
                            }
                        }
                    }
                }
            }

            Spacer(modifier = Modifier.weight(1f))
            DeveloperFooter(darkStyle = true)
        }
    }
}
