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
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Download
import androidx.compose.material.icons.rounded.Lock
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Payments
import androidx.compose.material.icons.rounded.People
import androidx.compose.material.icons.rounded.PieChart
import androidx.compose.material.icons.rounded.Repeat
import androidx.compose.material.icons.rounded.RestartAlt
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wave.app.BuildConfig
import com.wave.app.data.AppCurrency
import com.wave.app.data.AppSettings
import com.wave.app.data.Category
import com.wave.app.data.RecurringItem
import com.wave.app.data.ThemeMode
import com.wave.app.ui.WaveViewModel
import com.wave.app.ui.components.EmptyHint
import com.wave.app.ui.components.IconBubble
import com.wave.app.ui.components.ListRow
import com.wave.app.ui.components.SegmentedChoice
import com.wave.app.ui.components.WaveCard
import com.wave.app.ui.components.color
import com.wave.app.ui.components.icon
import com.wave.app.ui.theme.NegativeRed
import com.wave.app.ui.theme.PositiveGreen
import com.wave.app.util.formatMoney

private enum class SettingsPage { MAIN, INCOMES, FIXED_EXPENSES, BUDGETS }

@Composable
fun SettingsScreen(
    viewModel: WaveViewModel,
    settings: AppSettings,
    onOpenProfiles: () -> Unit,
    modifier: Modifier = Modifier
) {
    var page by rememberSaveable { mutableStateOf(SettingsPage.MAIN) }
    BackHandler(enabled = page != SettingsPage.MAIN) { page = SettingsPage.MAIN }

    when (page) {
        SettingsPage.MAIN -> MainSettings(viewModel, settings, onOpenProfiles, modifier, onOpen = { page = it })
        SettingsPage.INCOMES -> RecurringListPage(viewModel, isIncome = true, modifier, onBack = { page = SettingsPage.MAIN })
        SettingsPage.FIXED_EXPENSES -> RecurringListPage(viewModel, isIncome = false, modifier, onBack = { page = SettingsPage.MAIN })
        SettingsPage.BUDGETS -> BudgetsPage(viewModel, modifier, onBack = { page = SettingsPage.MAIN })
    }
}

@Composable
private fun MainSettings(
    viewModel: WaveViewModel,
    settings: AppSettings,
    onOpenProfiles: () -> Unit,
    modifier: Modifier,
    onOpen: (SettingsPage) -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var showExportDialog by remember { mutableStateOf(false) }
    var showResetDialog by remember { mutableStateOf(false) }
    var showDeleteDialog by remember { mutableStateOf(false) }
    val profiles by viewModel.profiles.collectAsStateWithLifecycle()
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
            SettingsRow(Icons.Rounded.People, "Profiller", "Şu an: ${settings.nickname.orEmpty()}", onClick = onOpenProfiles)
        }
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
            SettingsChoiceCard(
                icon = Icons.Rounded.DarkMode,
                title = "Görünüm",
                options = ThemeMode.entries,
                selected = settings.themeMode,
                label = { it.label },
                onSelect = viewModel::setThemeMode
            )
        }
        item {
            SettingsChoiceCard(
                icon = Icons.Rounded.Payments,
                title = "Para birimi",
                options = AppCurrency.entries,
                selected = settings.currency,
                label = { "${it.symbol} ${it.label}" },
                onSelect = viewModel::setCurrency
            )
        }
        item {
            SettingsRow(Icons.Rounded.Download, "Aylık özeti dışa aktar", "PDF veya Excel (CSV) olarak paylaş") { showExportDialog = true }
        }
        item {
            SettingsRow(Icons.Rounded.RestartAlt, "Bu profili sıfırla", "Bu profilin tüm kayıtları ve ayarları silinir", isDanger = true) {
                showResetDialog = true
            }
        }
        if (profiles.size > 1) {
            item {
                SettingsRow(Icons.Rounded.Delete, "Bu profili sil", "Profil, tüm kayıtlarıyla birlikte kaldırılır", isDanger = true) {
                    showDeleteDialog = true
                }
            }
        }
        item {
            Text(
                "Wave ${BuildConfig.VERSION_NAME}",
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
        ConfirmDialog(
            icon = Icons.Rounded.RestartAlt,
            title = "${settings.nickname.orEmpty()} sıfırlansın mı?",
            text = "Bu profildeki tüm harcamalar, gelirler, hedefler, bütçeler ve ayarlar silinecek. Diğer profiller etkilenmez. Bu işlem geri alınamaz.",
            confirmLabel = "Sıfırla",
            onDismiss = { showResetDialog = false },
            onConfirm = viewModel::resetActiveProfile
        )
    }

    if (showDeleteDialog) {
        ConfirmDialog(
            icon = Icons.Rounded.Delete,
            title = "${settings.nickname.orEmpty()} silinsin mi?",
            text = "Bu profil ve içindeki tüm kayıtlar silinecek. Diğer profiller etkilenmez. Bu işlem geri alınamaz.",
            confirmLabel = "Sil",
            onDismiss = { showDeleteDialog = false },
            onConfirm = viewModel::deleteActiveProfile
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
private fun SettingsLabel(
    icon: ImageVector,
    title: String,
    subtitle: String? = null,
    isDanger: Boolean = false,
    trailing: @Composable () -> Unit = {}
) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        IconBubble(icon, if (isDanger) NegativeRed else MaterialTheme.colorScheme.primary)
        Spacer(Modifier.width(12.dp))
        Column(modifier = Modifier.weight(1f)) {
            Text(title, style = MaterialTheme.typography.bodyLarge, color = if (isDanger) NegativeRed else Color.Unspecified)
            if (subtitle != null) {
                Text(subtitle, style = MaterialTheme.typography.bodySmall, color = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        trailing()
    }
}

@Composable
private fun SettingsRow(icon: ImageVector, title: String, subtitle: String, isDanger: Boolean = false, onClick: () -> Unit) {
    WaveCard(onClick = onClick) {
        SettingsLabel(icon, title, subtitle, isDanger) {
            if (!isDanger) {
                Icon(
                    Icons.AutoMirrored.Rounded.KeyboardArrowRight,
                    contentDescription = null,
                    tint = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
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
        SettingsLabel(icon, title, subtitle) { Switch(checked = checked, onCheckedChange = onCheckedChange) }
    }
}

@Composable
private fun <T> SettingsChoiceCard(
    icon: ImageVector,
    title: String,
    options: List<T>,
    selected: T,
    label: (T) -> String,
    onSelect: (T) -> Unit
) {
    WaveCard {
        SettingsLabel(icon, title)
        SegmentedChoice(options, selected, label, onSelect, modifier = Modifier.padding(top = 12.dp))
    }
}

@Composable
private fun ConfirmDialog(
    icon: ImageVector,
    title: String,
    text: String,
    confirmLabel: String,
    onDismiss: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onDismiss,
        icon = { Icon(icon, contentDescription = null, tint = NegativeRed) },
        title = { Text(title) },
        text = { Text(text) },
        confirmButton = {
            TextButton(onClick = {
                onDismiss()
                onConfirm()
            }) { Text(confirmLabel, color = NegativeRed) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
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
