package com.wave.app.ui.settings

import android.Manifest
import android.os.Build
import androidx.activity.compose.BackHandler
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.DarkMode
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Switch
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wave.app.data.AppCurrency
import com.wave.app.data.AppSettings
import com.wave.app.data.Category
import com.wave.app.data.RecurringItem
import com.wave.app.data.ThemeMode
import com.wave.app.ui.WaveViewModel
import com.wave.app.ui.components.EmptyHint
import com.wave.app.ui.components.IconBubble
import com.wave.app.ui.components.ListRow
import com.wave.app.ui.components.WaveCard
import com.wave.app.ui.components.color
import com.wave.app.ui.components.icon
import com.wave.app.ui.theme.NegativeRed
import com.wave.app.ui.theme.PositiveGreen
import com.wave.app.util.formatMoney

private enum class SettingsPage { MAIN, INCOMES, FIXED_EXPENSES, BUDGETS }

@Composable
fun SettingsScreen(viewModel: WaveViewModel, settings: AppSettings, modifier: Modifier = Modifier) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.MAIN) }
    BackHandler(enabled = page != SettingsPage.MAIN) { page = SettingsPage.MAIN }

    when (page) {
        SettingsPage.MAIN -> MainSettings(viewModel, settings, modifier, onOpen = { page = it })
        SettingsPage.INCOMES -> RecurringListPage(viewModel, isIncome = true, modifier, onBack = { page = SettingsPage.MAIN })
        SettingsPage.FIXED_EXPENSES -> RecurringListPage(viewModel, isIncome = false, modifier, onBack = { page = SettingsPage.MAIN })
        SettingsPage.BUDGETS -> BudgetsPage(viewModel, modifier, onBack = { page = SettingsPage.MAIN })
    }
}

@Composable
private fun MainSettings(
    viewModel: WaveViewModel,
    settings: AppSettings,
    modifier: Modifier,
    onOpen: (SettingsPage) -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    val notificationPermission = rememberLauncherForActivityResult(ActivityResultContracts.RequestPermission()) { granted ->
        viewModel.setReminderEnabled(granted)
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item { Text("Ayarlar", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold) }
        item {
            SettingsRow(Icons.Rounded.AccountBalanceWallet, "Gelirlerim", "Maaş ve düzenli gelirler") { onOpen(SettingsPage.INCOMES) }
        }
        item {
            SettingsRow(Icons.Rounded.Repeat, "Sabit giderler", "Kira ve abonelikler her ay otomatik eklenir") { onOpen(SettingsPage.FIXED_EXPENSES) }
        }
        item {
            SettingsRow(Icons.Rounded.PieChart, "Kategori bütçeleri", "Aylık limit belirle") { onOpen(SettingsPage.BUDGETS) }
        }
        item {
            SettingsSwitchRow(
                icon = Icons.Rounded.NotificationsActive,
                title = "Ödeme hatırlatıcısı",
                subtitle = "Kira ve aboneliklerden 1 gün önce bildirim",
                checked = settings.reminderEnabled,
                onCheckedChange = { enabled ->
                    if (enabled && Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                        notificationPermission.launch(Manifest.permission.POST_NOTIFICATIONS)
                    } else {
                        viewModel.setReminderEnabled(enabled)
                    }
                }
            )
        }
        item {
            SettingsSwitchRow(
                icon = Icons.Rounded.Lock,
                title = "PIN kilidi",
                subtitle = "Uygulama açılırken 4 haneli PIN sorulur",
                checked = settings.pin != null,
                onCheckedChange = { enabled -> if (enabled) showPinDialog = true else viewModel.setPin(null) }
            )
        }
        item {
            WaveCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(Icons.Rounded.DarkMode, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Görünüm", style = MaterialTheme.typography.bodyLarge)
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    ThemeMode.entries.forEachIndexed { index, mode ->
                        SegmentedButton(
                            selected = settings.themeMode == mode,
                            onClick = { viewModel.setThemeMode(mode) },
                            shape = SegmentedButtonDefaults.itemShape(index, ThemeMode.entries.size)
                        ) { Text(mode.label) }
                    }
                }
            }
        }
        item {
            WaveCard {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(Icons.Rounded.Payments, MaterialTheme.colorScheme.primary)
                    Spacer(Modifier.width(12.dp))
                    Text("Para birimi", style = MaterialTheme.typography.bodyLarge)
                }
                SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(top = 12.dp)) {
                    AppCurrency.entries.forEachIndexed { index, currency ->
                        SegmentedButton(
                            selected = settings.currency == currency,
                            onClick = { viewModel.setCurrency(currency) },
                            shape = SegmentedButtonDefaults.itemShape(index, AppCurrency.entries.size)
                        ) { Text("${currency.symbol} ${currency.label}") }
                    }
                }
            }
        }
        item {
            SettingsRow(Icons.Rounded.Download, "Aylık özeti dışa aktar", "PDF veya Excel (CSV) olarak paylaş") { showExportDialog = true }
        }
        item {
            WaveCard(onClick = { showResetDialog = true }) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    IconBubble(Icons.Rounded.RestartAlt, NegativeRed)
                    Spacer(Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("Uygulamayı sıfırla", style = MaterialTheme.typography.bodyLarge, color = NegativeRed)
                        Text(
                            "Tüm harcamalar, gelirler, hedefler ve ayarlar silinir",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                }
            }
        }
        item {
            Text(
                "Wave 1.0",
                modifier = Modifier.fillMaxWidth().padding(top = 12.dp),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
    }

    if (showPinDialog) {
        SetPinDialog(
            onDismiss = { showPinDialog = false },
            onConfirm = { pin ->
                viewModel.setPin(pin)
                showPinDialog = false
            }
        )
    }

    if (showResetDialog) {
        AlertDialog(
            onDismissRequest = { showResetDialog = false },
            icon = { Icon(Icons.Rounded.RestartAlt, contentDescription = null, tint = NegativeRed) },
            title = { Text("Her şey silinsin mi?") },
            text = { Text("Tüm harcamaların, gelirlerin, hedeflerin, bütçelerin ve ayarların silinecek. Uygulama ilk açıldığı haline döner. Bu işlem geri alınamaz.") },
            confirmButton = {
                TextButton(onClick = {
                    showResetDialog = false
                    viewModel.resetAll()
                }) { Text("Sıfırla", color = NegativeRed) }
            },
            dismissButton = { TextButton(onClick = { showResetDialog = false }) { Text("Vazgeç") } }
        )
    }

    if (showExportDialog) {
        ExportDialog(
            onDismiss = { showExportDialog = false },
            onExport = { month, asPdf ->
                viewModel.exportMonth(month, asPdf)
                showExportDialog = false
            }
        )
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, onClick: () -> Unit) {
    WaveCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = null, tint = MaterialTheme.colorScheme.onSurfaceVariant)
        }
    }
}

@Composable
private fun SettingsSwitchRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    checked: Boolean,
    onCheckedChange: (Boolean) -> Unit
) {
    WaveCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(icon, MaterialTheme.colorScheme.primary)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(title, style = MaterialTheme.typography.bodyLarge)
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
            Switch(checked = checked, onCheckedChange = onCheckedChange)
        }
    }
}

@Composable
private fun SubPageHeader(title: String, onBack: () -> Unit, onAdd: (() -> Unit)? = null) {
    Row(verticalAlignment = Alignment.CenterVertically, modifier = Modifier.fillMaxWidth()) {
        IconButton(onClick = onBack) { Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Geri") }
        Text(title, style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold, modifier = Modifier.weight(1f))
        if (onAdd != null) {
            FilledTonalButton(onClick = onAdd) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Ekle")
            }
        }
    }
}

@Composable
private fun RecurringListPage(viewModel: WaveViewModel, isIncome: Boolean, modifier: Modifier, onBack: () -> Unit) {
    val allItems by viewModel.recurringItems.collectAsStateWithLifecycle()
    val items = allItems.filter { it.isIncome == isIncome }
    var editingItem by remember { mutableStateOf<RecurringItem?>(null) }
    var showSheet by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item {
            SubPageHeader(if (isIncome) "Gelirlerim" else "Sabit giderler", onBack, onAdd = {
                editingItem = null
                showSheet = true
            })
        }
        item {
            Text(
                if (isIncome) "Buradaki gelirler her ay seçtiğin günde otomatik eklenir."
                else "Kira ve abonelikler her ay seçtiğin günde otomatik harcama olarak eklenir. Faturaları ve marketi her ay kendin girersin.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )
        }
        if (items.isEmpty()) item { EmptyHint("Henüz kayıt yok.") }
        items(items, key = { it.id }) { item ->
            val category = Category.fromName(item.category)
            ListRow(
                icon = if (isIncome) Icons.Rounded.AccountBalanceWallet else category.icon,
                iconTint = if (isIncome) PositiveGreen else category.color,
                title = item.title,
                subtitle = "Her ayın ${item.dayOfMonth}. günü",
                trailing = formatMoney(item.amount),
                onClick = {
                    editingItem = item
                    showSheet = true
                }
            )
        }
    }

    if (showSheet) {
        RecurringItemSheet(
            isIncome = isIncome,
            existing = editingItem,
            onDismiss = { showSheet = false },
            onSave = {
                viewModel.saveRecurringItem(it)
                showSheet = false
            },
            onDelete = editingItem?.let { item ->
                {
                    viewModel.deleteRecurringItem(item)
                    showSheet = false
                }
            }
        )
    }
}

@Composable
private fun BudgetsPage(viewModel: WaveViewModel, modifier: Modifier, onBack: () -> Unit) {
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()
    var editingCategory by remember { mutableStateOf<Category?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 12.dp, end = 20.dp, top = 8.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(4.dp)
    ) {
        item { SubPageHeader("Kategori bütçeleri", onBack) }
        item {
            Text(
                "Bir kategoriye aylık limit koyarsan, limite ulaşınca ana sayfada rengi kırmızıya döner.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant,
                modifier = Modifier.padding(start = 8.dp, bottom = 8.dp)
            )
        }
        items(Category.quickEntryOrder, key = { it.name }) { category ->
            val limit = budgets[category]
            ListRow(
                icon = category.icon,
                iconTint = category.color,
                title = category.label,
                subtitle = null,
                trailing = limit?.let { formatMoney(it) } ?: "Limit yok",
                trailingColor = if (limit == null) MaterialTheme.colorScheme.onSurfaceVariant else MaterialTheme.colorScheme.onSurface,
                onClick = { editingCategory = category }
            )
        }
    }

    editingCategory?.let { category ->
        BudgetDialog(
            category = category,
            currentLimit = budgets[category],
            onDismiss = { editingCategory = null },
            onSave = { limit ->
                viewModel.setBudget(category, limit)
                editingCategory = null
            }
        )
    }
}
