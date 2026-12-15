package com.wave.app.ui.settings

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.AssistChip
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.wave.app.data.Category
import com.wave.app.data.RecurringItem
import com.wave.app.ui.components.AmountField
import com.wave.app.ui.home.CategoryPicker
import com.wave.app.ui.lock.PIN_LENGTH
import com.wave.app.ui.theme.NegativeRed
import com.wave.app.util.displayName
import com.wave.app.util.parseAmount
import com.wave.app.util.toInputText
import java.time.YearMonth

private data class Preset(val title: String, val category: Category)

private val expensePresets = listOf(
    Preset("Kira", Category.RENT),
    Preset("YouTube Premium", Category.SUBSCRIPTION),
    Preset("Spotify", Category.SUBSCRIPTION),
    Preset("Netflix", Category.SUBSCRIPTION),
    Preset("ChatGPT", Category.SUBSCRIPTION),
    Preset("İnternet", Category.INTERNET)
)

private val fixedExpenseCategories = listOf(Category.RENT, Category.SUBSCRIPTION, Category.INTERNET, Category.OTHER)

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
fun RecurringItemSheet(
    isIncome: Boolean,
    existing: RecurringItem?,
    onDismiss: () -> Unit,
    onSave: (RecurringItem) -> Unit,
    onDelete: (() -> Unit)?
) {
    var title by rememberSaveable { mutableStateOf(existing?.title ?: if (isIncome) "Maaş" else "") }
    var amountText by rememberSaveable { mutableStateOf(existing?.amount?.toInputText() ?: "") }
    var category by rememberSaveable {
        mutableStateOf(existing?.let { Category.fromName(it.category) } ?: if (isIncome) Category.OTHER else Category.SUBSCRIPTION)
    }
    var dayText by rememberSaveable { mutableStateOf(existing?.dayOfMonth?.toString() ?: "1") }
    val amount = parseAmount(amountText)
    val day = dayText.toIntOrNull()?.takeIf { it in 1..31 }

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            val heading = when {
                isIncome && existing == null -> "Düzenli gelir ekle"
                isIncome -> "Geliri düzenle"
                existing == null -> "Sabit gider ekle"
                else -> "Sabit gideri düzenle"
            }
            Text(heading, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            if (!isIncome && existing == null) {
                FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    expensePresets.forEach { preset ->
                        AssistChip(
                            onClick = {
                                title = preset.title
                                category = preset.category
                            },
                            label = { Text(preset.title) }
                        )
                    }
                }
                Spacer(Modifier.height(8.dp))
            }
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Ad") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            Spacer(Modifier.height(12.dp))
            AmountField(value = amountText, onValueChange = { amountText = it }, label = "Aylık tutar")
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = dayText,
                onValueChange = { input -> dayText = input.filter { it.isDigit() }.take(2) },
                label = { Text("Ayın kaçında? (1-31)") },
                singleLine = true,
                isError = day == null,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            if (!isIncome) {
                Spacer(Modifier.height(12.dp))
                Text("Kategori", style = MaterialTheme.typography.labelLarge)
                Spacer(Modifier.height(8.dp))
                CategoryPicker(selected = category, onSelect = { category = it }, options = fixedExpenseCategories)
            }
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (amount != null && day != null && title.isNotBlank()) {
                        onSave(
                            RecurringItem(
                                id = existing?.id ?: 0,
                                title = title.trim(),
                                amount = amount,
                                category = category.name,
                                isIncome = isIncome,
                                dayOfMonth = day,
                                lastAddedMonth = existing?.lastAddedMonth ?: ""
                            )
                        )
                    }
                },
                enabled = amount != null && day != null && title.isNotBlank(),
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) { Text("Kaydet") }
            if (onDelete != null) {
                TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) { Text("Sil", color = NegativeRed) }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
fun BudgetDialog(category: Category, currentLimit: Double?, onDismiss: () -> Unit, onSave: (Double) -> Unit) {
    var limitText by remember { mutableStateOf(currentLimit?.toInputText() ?: "") }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${category.label} için aylık limit") },
        text = { AmountField(value = limitText, onValueChange = { limitText = it }, label = "Limit") },
        confirmButton = { TextButton(onClick = { onSave(parseAmount(limitText) ?: 0.0) }) { Text("Kaydet") } },
        dismissButton = {
            if (currentLimit != null) {
                TextButton(onClick = { onSave(0.0) }) { Text("Limiti kaldır", color = NegativeRed) }
            } else {
                TextButton(onClick = onDismiss) { Text("Vazgeç") }
            }
        }
    )
}

@Composable
fun SetPinDialog(onDismiss: () -> Unit, onConfirm: (String) -> Unit) {
    var pin by remember { mutableStateOf("") }
    var repeatPin by remember { mutableStateOf("") }
    val isValid = pin.length == PIN_LENGTH && pin == repeatPin

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("PIN belirle") },
        text = {
            Column {
                PinField(value = pin, onValueChange = { pin = it }, label = "4 haneli PIN")
                Spacer(Modifier.height(8.dp))
                PinField(value = repeatPin, onValueChange = { repeatPin = it }, label = "PIN tekrar")
                if (repeatPin.length == PIN_LENGTH && pin != repeatPin) {
                    Text("PIN'ler eşleşmiyor", color = NegativeRed, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = { TextButton(onClick = { onConfirm(pin) }, enabled = isValid) { Text("Kaydet") } },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}

@Composable
private fun PinField(value: String, onValueChange: (String) -> Unit, label: String) {
    OutlinedTextField(
        value = value,
        onValueChange = { input -> onValueChange(input.filter { it.isDigit() }.take(PIN_LENGTH)) },
        label = { Text(label) },
        singleLine = true,
        visualTransformation = PasswordVisualTransformation(),
        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
        modifier = Modifier.fillMaxWidth()
    )
}

@Composable
fun ExportDialog(onDismiss: () -> Unit, onExport: (YearMonth, Boolean) -> Unit) {
    var month by remember { mutableStateOf(YearMonth.now()) }
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Aylık özeti dışa aktar") },
        text = {
            Column {
                Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
                    IconButton(onClick = { month = month.minusMonths(1) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Önceki ay")
                    }
                    Text(month.displayName(), modifier = Modifier.weight(1f), textAlign = TextAlign.Center, fontWeight = FontWeight.SemiBold)
                    IconButton(onClick = { month = month.plusMonths(1) }, enabled = month < YearMonth.now()) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Sonraki ay")
                    }
                }
                Spacer(Modifier.height(12.dp))
                Button(onClick = { onExport(month, true) }, modifier = Modifier.fillMaxWidth()) { Text("PDF olarak paylaş") }
                Spacer(Modifier.height(8.dp))
                OutlinedButton(onClick = { onExport(month, false) }, modifier = Modifier.fillMaxWidth()) { Text("Excel (CSV) olarak paylaş") }
            }
        },
        confirmButton = {},
        dismissButton = { TextButton(onClick = onDismiss) { Text("Kapat") } }
    )
}
