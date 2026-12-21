package com.wave.app.ui.home

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.border
import androidx.compose.foundation.clickable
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CalendarMonth
import androidx.compose.material3.Button
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.wave.app.data.Category
import com.wave.app.data.Expense
import com.wave.app.data.Income
import com.wave.app.ui.components.AmountField
import com.wave.app.ui.components.color
import com.wave.app.ui.components.icon
import com.wave.app.ui.theme.NegativeRed
import com.wave.app.util.categoryType
import com.wave.app.util.displayName
import com.wave.app.util.parseAmount
import com.wave.app.util.toInputText
import java.time.Instant
import java.time.LocalDate
import java.time.ZoneOffset

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseSheet(
    existing: Expense?,
    onDismiss: () -> Unit,
    onSave: (Expense) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by rememberSaveable { mutableStateOf(existing?.amount?.toInputText() ?: "") }
    var category by rememberSaveable { mutableStateOf(existing?.categoryType ?: Category.MARKET) }
    var dateEpochDay by rememberSaveable { mutableStateOf(existing?.dateEpochDay ?: LocalDate.now().toEpochDay()) }
    var note by rememberSaveable { mutableStateOf(existing?.note ?: "") }
    val amount = parseAmount(amountText)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Text(
                if (existing == null) "Harcama ekle" else "Harcamayı düzenle",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Spacer(Modifier.height(16.dp))
            AmountField(value = amountText, onValueChange = { amountText = it }, label = "Tutar")
            Spacer(Modifier.height(16.dp))
            Text("Kategori", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            CategoryPicker(selected = category, onSelect = { category = it })
            Spacer(Modifier.height(16.dp))
            DateField(epochDay = dateEpochDay, onChange = { dateEpochDay = it })
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = note,
                onValueChange = { note = it },
                label = { Text("Not (isteğe bağlı)") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (amount != null) {
                        onSave(
                            Expense(
                                id = existing?.id ?: 0,
                                amount = amount,
                                category = category.name,
                                dateEpochDay = dateEpochDay,
                                note = note.trim(),
                                recurringId = existing?.recurringId
                            )
                        )
                    }
                },
                enabled = amount != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) { Text("Kaydet") }
            if (onDelete != null) {
                TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Text("Harcamayı sil", color = NegativeRed)
                }
            }
            Spacer(Modifier.height(16.dp))
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun IncomeSheet(
    existing: Income?,
    onDismiss: () -> Unit,
    onSave: (Income) -> Unit,
    onDelete: (() -> Unit)?
) {
    val sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)
    var amountText by rememberSaveable { mutableStateOf(existing?.amount?.toInputText() ?: "") }
    var title by rememberSaveable { mutableStateOf(existing?.title ?: "Ek gelir") }
    var dateEpochDay by rememberSaveable { mutableStateOf(existing?.dateEpochDay ?: LocalDate.now().toEpochDay()) }
    val isRecurring = existing?.recurringId != null
    val amount = parseAmount(amountText)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = sheetState) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Text(
                if (existing == null) "Gelir ekle" else "Geliri düzenle",
                style = MaterialTheme.typography.titleLarge,
                fontWeight = FontWeight.Bold
            )
            Text(
                when {
                    isRecurring -> "Bu gelir her ay otomatik ekleniyor. Yaptığın değişiklik bu aydan itibaren geçerli olur."
                    existing != null -> "Tutarı, açıklamayı veya tarihi değiştirebilirsin."
                    else -> "Maaşın her ay otomatik eklenir. Buraya prim, harçlık gibi ek gelirleri yazabilirsin."
                },
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
            Spacer(Modifier.height(16.dp))
            AmountField(value = amountText, onValueChange = { amountText = it }, label = "Tutar")
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Açıklama") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            Spacer(Modifier.height(12.dp))
            DateField(epochDay = dateEpochDay, onChange = { dateEpochDay = it })
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (amount != null) {
                        onSave(
                            Income(
                                id = existing?.id ?: 0,
                                title = title.trim().ifBlank { "Ek gelir" },
                                amount = amount,
                                dateEpochDay = dateEpochDay,
                                recurringId = existing?.recurringId
                            )
                        )
                    }
                },
                enabled = amount != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) { Text("Kaydet") }
            if (onDelete != null) {
                TextButton(onClick = onDelete, modifier = Modifier.fillMaxWidth()) {
                    Text(if (isRecurring) "Bu ayki geliri sil" else "Geliri sil", color = NegativeRed)
                }
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@OptIn(ExperimentalLayoutApi::class)
@Composable
fun CategoryPicker(
    selected: Category,
    onSelect: (Category) -> Unit,
    options: List<Category> = Category.quickEntryOrder
) {
    FlowRow(
        horizontalArrangement = Arrangement.spacedBy(8.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        options.forEach { category ->
            val isSelected = category == selected
            Row(
                modifier = Modifier
                    .clip(MaterialTheme.shapes.small)
                    .background(if (isSelected) category.color.copy(alpha = 0.18f) else MaterialTheme.colorScheme.surfaceContainer)
                    .border(
                        BorderStroke(1.5.dp, if (isSelected) category.color else MaterialTheme.colorScheme.surfaceContainer),
                        MaterialTheme.shapes.small
                    )
                    .clickable { onSelect(category) }
                    .padding(horizontal = 12.dp, vertical = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(category.icon, contentDescription = null, tint = category.color, modifier = Modifier.padding(end = 6.dp))
                Text(category.label, style = MaterialTheme.typography.bodyMedium)
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun DateField(epochDay: Long, onChange: (Long) -> Unit) {
    var showPicker by remember { mutableStateOf(false) }
    OutlinedButton(
        onClick = { showPicker = true },
        modifier = Modifier.fillMaxWidth().height(52.dp),
        shape = MaterialTheme.shapes.medium
    ) {
        Icon(Icons.Rounded.CalendarMonth, contentDescription = null)
        Spacer(Modifier.width(8.dp))
        Text(LocalDate.ofEpochDay(epochDay).displayName())
    }
    if (showPicker) {
        val pickerState = rememberDatePickerState(
            initialSelectedDateMillis = LocalDate.ofEpochDay(epochDay).atStartOfDay().toInstant(ZoneOffset.UTC).toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    pickerState.selectedDateMillis?.let { millis ->
                        onChange(Instant.ofEpochMilli(millis).atZone(ZoneOffset.UTC).toLocalDate().toEpochDay())
                    }
                    showPicker = false
                }) { Text("Tamam") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Vazgeç") } }
        ) {
            DatePicker(state = pickerState)
        }
    }
}
