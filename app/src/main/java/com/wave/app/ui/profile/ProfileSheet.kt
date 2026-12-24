package com.wave.app.ui.profile

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardCapitalization
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.wave.app.data.NICKNAME_MAX_LENGTH
import com.wave.app.data.Profile
import com.wave.app.ui.components.FormSheet
import com.wave.app.ui.theme.SoftTurquoise
import com.wave.app.ui.theme.WaveBlue
import com.wave.app.util.turkishLocale

@Composable
fun ProfileAvatar(name: String, modifier: Modifier = Modifier, size: Dp = 42.dp) {
    Box(
        modifier = modifier
            .size(size)
            .clip(CircleShape)
            .background(Brush.linearGradient(listOf(WaveBlue, SoftTurquoise))),
        contentAlignment = Alignment.Center
    ) {
        Text(
            name.take(1).uppercase(turkishLocale),
            color = Color.White,
            fontWeight = FontWeight.Bold,
            fontSize = 18.sp
        )
    }
}

@Composable
fun ProfileSheet(
    profiles: List<Profile>,
    activeId: Int,
    onDismiss: () -> Unit,
    onSelect: (Int) -> Unit,
    onCreate: (String) -> Unit
) {
    var showCreateDialog by rememberSaveable { mutableStateOf(false) }

    FormSheet(title = "Profiller", onDismiss = onDismiss) {
        Text(
            "Her profilin gelirleri, harcamaları, hedefleri ve ayarları ayrı tutulur.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSurfaceVariant
        )
        Spacer(Modifier.height(12.dp))
        profiles.forEach { profile ->
            ProfileRow(
                profile = profile,
                isActive = profile.id == activeId,
                onClick = { if (profile.id == activeId) onDismiss() else onSelect(profile.id) }
            )
        }
        Spacer(Modifier.height(12.dp))
        FilledTonalButton(
            onClick = { showCreateDialog = true },
            modifier = Modifier.fillMaxWidth().height(52.dp),
            shape = MaterialTheme.shapes.medium
        ) {
            Icon(Icons.Rounded.Add, contentDescription = null)
            Spacer(Modifier.width(4.dp))
            Text("Yeni profil")
        }
    }

    if (showCreateDialog) {
        CreateProfileDialog(
            existingNames = profiles.map { it.name },
            onDismiss = { showCreateDialog = false },
            onCreate = onCreate
        )
    }
}

@Composable
private fun ProfileRow(profile: Profile, isActive: Boolean, onClick: () -> Unit) {
    Row(
        modifier = Modifier
            .fillMaxWidth()
            .clip(MaterialTheme.shapes.medium)
            .clickable(onClick = onClick)
            .padding(vertical = 8.dp, horizontal = 4.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        ProfileAvatar(profile.name)
        Spacer(Modifier.width(12.dp))
        Text(
            profile.name,
            modifier = Modifier.weight(1f),
            style = MaterialTheme.typography.bodyLarge,
            fontWeight = if (isActive) FontWeight.SemiBold else FontWeight.Normal,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        if (isActive) {
            Icon(Icons.Rounded.CheckCircle, contentDescription = "Seçili profil", tint = MaterialTheme.colorScheme.primary)
        }
    }
}

@Composable
private fun CreateProfileDialog(existingNames: List<String>, onDismiss: () -> Unit, onCreate: (String) -> Unit) {
    var text by rememberSaveable { mutableStateOf("") }
    val name = text.trim()
    val isTaken = existingNames.any { it.lowercase(turkishLocale) == name.lowercase(turkishLocale) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Yeni profil") },
        text = {
            OutlinedTextField(
                value = text,
                onValueChange = { text = it.take(NICKNAME_MAX_LENGTH) },
                label = { Text("Profil adı") },
                singleLine = true,
                isError = isTaken,
                supportingText = { if (isTaken) Text("Bu isimde bir profil var") },
                keyboardOptions = KeyboardOptions(capitalization = KeyboardCapitalization.Words),
                shape = MaterialTheme.shapes.medium
            )
        },
        confirmButton = {
            TextButton(onClick = { onCreate(name) }, enabled = name.isNotEmpty() && !isTaken) { Text("Oluştur") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}
