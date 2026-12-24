package com.wave.app.ui.lock

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.safeDrawingPadding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.Backspace
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wave.app.ui.theme.NegativeRed

const val PIN_LENGTH = 4

@Composable
fun PinLockScreen(correctPin: String, onUnlocked: () -> Unit, onSwitchProfile: () -> Unit) {
    var enteredPin by rememberSaveable { mutableStateOf("") }
    var showError by rememberSaveable { mutableStateOf(false) }

    fun onDigit(digit: Char) {
        if (enteredPin.length >= PIN_LENGTH) return
        showError = false
        enteredPin += digit
        if (enteredPin.length == PIN_LENGTH) {
            if (enteredPin == correctPin) onUnlocked() else {
                showError = true
                enteredPin = ""
            }
        }
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .background(MaterialTheme.colorScheme.background)
            .safeDrawingPadding()
            .padding(24.dp),
        horizontalAlignment = Alignment.CenterHorizontally,
        verticalArrangement = Arrangement.Center
    ) {
        Icon(Icons.Rounded.Lock, contentDescription = null, tint = MaterialTheme.colorScheme.primary, modifier = Modifier.size(48.dp))
        Spacer(Modifier.height(16.dp))
        Text("PIN kodunu gir", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(24.dp))
        PinDots(filledCount = enteredPin.length)
        Spacer(Modifier.height(12.dp))
        Text(
            if (showError) "PIN yanlış, tekrar dene" else " ",
            color = NegativeRed,
            style = MaterialTheme.typography.bodyMedium
        )
        Spacer(Modifier.height(24.dp))
        NumberPad(
            onDigit = ::onDigit,
            onDelete = { enteredPin = enteredPin.dropLast(1) }
        )
        Spacer(Modifier.height(16.dp))
        TextButton(onClick = onSwitchProfile) { Text("Profil değiştir") }
    }
}

@Composable
private fun PinDots(filledCount: Int) {
    Row(horizontalArrangement = Arrangement.spacedBy(16.dp)) {
        repeat(PIN_LENGTH) { index ->
            Box(
                modifier = Modifier
                    .size(16.dp)
                    .clip(CircleShape)
                    .background(
                        if (index < filledCount) MaterialTheme.colorScheme.primary
                        else MaterialTheme.colorScheme.outline
                    )
            )
        }
    }
}

@Composable
private fun NumberPad(onDigit: (Char) -> Unit, onDelete: () -> Unit) {
    val rows = listOf("123", "456", "789", " 0<")
    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
        rows.forEach { row ->
            Row(horizontalArrangement = Arrangement.spacedBy(20.dp)) {
                row.forEach { key ->
                    Box(
                        modifier = Modifier
                            .size(72.dp)
                            .clip(CircleShape)
                            .background(if (key == ' ') MaterialTheme.colorScheme.background else MaterialTheme.colorScheme.surfaceContainer)
                            .clickable(enabled = key != ' ') {
                                if (key == '<') onDelete() else onDigit(key)
                            },
                        contentAlignment = Alignment.Center
                    ) {
                        when (key) {
                            '<' -> Icon(Icons.AutoMirrored.Rounded.Backspace, contentDescription = "Sil")
                            ' ' -> Unit
                            else -> Text(key.toString(), fontSize = 26.sp, fontWeight = FontWeight.Medium)
                        }
                    }
                }
            }
        }
    }
}
