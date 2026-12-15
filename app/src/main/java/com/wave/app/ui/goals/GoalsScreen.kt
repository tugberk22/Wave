package com.wave.app.ui.goals

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.ExperimentalLayoutApi
import androidx.compose.foundation.layout.FlowRow
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.imePadding
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Delete
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material.icons.rounded.StarBorder
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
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
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wave.app.data.Goal
import com.wave.app.data.GoalIcon
import com.wave.app.ui.WaveViewModel
import com.wave.app.ui.components.AmountField
import com.wave.app.ui.components.EmptyHint
import com.wave.app.ui.components.IconBubble
import com.wave.app.ui.components.ProgressBar
import com.wave.app.ui.components.WaveCard
import com.wave.app.ui.components.icon
import com.wave.app.ui.theme.NegativeRed
import com.wave.app.ui.theme.SoftTurquoise
import com.wave.app.util.formatMoney
import com.wave.app.util.parseAmount
import com.wave.app.util.toInputText

@Composable
fun GoalsScreen(viewModel: WaveViewModel, modifier: Modifier = Modifier) {
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    var showGoalSheet by remember { mutableStateOf(false) }
    var editingGoal by remember { mutableStateOf<Goal?>(null) }
    var moneyGoal by remember { mutableStateOf<Goal?>(null) }
    var deletingGoal by remember { mutableStateOf<Goal?>(null) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 32.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                Column(modifier = Modifier.weight(1f)) {
                    Text("Hedefler", style = MaterialTheme.typography.headlineSmall, fontWeight = FontWeight.Bold)
                    Text(
                        "Yıldızlı hedefin ana sayfada görünür.",
                        style = MaterialTheme.typography.bodySmall,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                FilledTonalButton(onClick = {
                    editingGoal = null
                    showGoalSheet = true
                }) {
                    Icon(Icons.Rounded.Add, contentDescription = null)
                    Spacer(Modifier.width(4.dp))
                    Text("Yeni hedef")
                }
            }
        }
        if (goals.isEmpty()) {
            item { EmptyHint("Henüz hedef yok. Araba, ev ya da telefon için bir hedef ekle.") }
        }
        items(goals, key = { it.id }) { goal ->
            GoalCard(
                goal = goal,
                onStar = { viewModel.makeMainGoal(goal) },
                onAddMoney = { moneyGoal = goal },
                onEdit = {
                    editingGoal = goal
                    showGoalSheet = true
                },
                onDelete = { deletingGoal = goal }
            )
        }
    }

    if (showGoalSheet) {
        GoalSheet(
            existing = editingGoal,
            onDismiss = { showGoalSheet = false },
            onSave = {
                viewModel.saveGoal(it)
                showGoalSheet = false
            }
        )
    }

    moneyGoal?.let { goal ->
        AddMoneyDialog(
            goal = goal,
            onDismiss = { moneyGoal = null },
            onConfirm = { amount ->
                viewModel.addMoneyToGoal(goal, amount)
                moneyGoal = null
            }
        )
    }

    deletingGoal?.let { goal ->
        AlertDialog(
            onDismissRequest = { deletingGoal = null },
            title = { Text("Hedef silinsin mi?") },
            text = { Text("\"${goal.title}\" hedefi silinecek.") },
            confirmButton = {
                TextButton(onClick = {
                    viewModel.deleteGoal(goal)
                    deletingGoal = null
                }) { Text("Sil", color = NegativeRed) }
            },
            dismissButton = { TextButton(onClick = { deletingGoal = null }) { Text("Vazgeç") } }
        )
    }
}

@Composable
private fun GoalCard(goal: Goal, onStar: () -> Unit, onAddMoney: () -> Unit, onEdit: () -> Unit, onDelete: () -> Unit) {
    val progress = if (goal.targetAmount > 0) goal.savedAmount / goal.targetAmount else 0.0
    val remaining = (goal.targetAmount - goal.savedAmount).coerceAtLeast(0.0)
    WaveCard(onClick = onEdit) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(GoalIcon.fromName(goal.icon).icon, SoftTurquoise)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Text(goal.title, style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "${formatMoney(goal.savedAmount)} / ${formatMoney(goal.targetAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onStar) {
                Icon(
                    if (goal.isMain) Icons.Rounded.Star else Icons.Rounded.StarBorder,
                    contentDescription = "Ana hedef yap",
                    tint = if (goal.isMain) Color(0xFFF2B640) else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            IconButton(onClick = onDelete) {
                Icon(Icons.Rounded.Delete, contentDescription = "Sil", tint = MaterialTheme.colorScheme.onSurfaceVariant)
            }
        }
        ProgressBar(progress.toFloat(), SoftTurquoise)
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text(
                if (remaining == 0.0) "Hedefe ulaştın!" else "Kalan: ${formatMoney(remaining)}",
                style = MaterialTheme.typography.bodySmall,
                modifier = Modifier.weight(1f)
            )
            TextButton(onClick = onAddMoney) { Text("Birikim ekle") }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class, ExperimentalLayoutApi::class)
@Composable
private fun GoalSheet(existing: Goal?, onDismiss: () -> Unit, onSave: (Goal) -> Unit) {
    var title by rememberSaveable { mutableStateOf(existing?.title ?: "") }
    var icon by rememberSaveable { mutableStateOf(existing?.let { GoalIcon.fromName(it.icon) } ?: GoalIcon.CAR) }
    var targetText by rememberSaveable { mutableStateOf(existing?.targetAmount?.toInputText() ?: "") }
    var savedText by rememberSaveable { mutableStateOf(existing?.savedAmount?.takeIf { it > 0 }?.toInputText() ?: "") }
    val target = parseAmount(targetText)

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
                .imePadding()
        ) {
            Text(if (existing == null) "Yeni hedef" else "Hedefi düzenle", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            Text("Ne için biriktiriyorsun?", style = MaterialTheme.typography.labelLarge)
            Spacer(Modifier.height(8.dp))
            FlowRow(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                GoalIcon.entries.forEach { option ->
                    FilterChip(
                        selected = icon == option,
                        onClick = {
                            if (title.isBlank() || GoalIcon.entries.any { it.label == title }) title = option.label
                            icon = option
                        },
                        label = { Text(option.label) },
                        leadingIcon = { Icon(option.icon, contentDescription = null) }
                    )
                }
            }
            Spacer(Modifier.height(12.dp))
            OutlinedTextField(
                value = title,
                onValueChange = { title = it },
                label = { Text("Hedef adı") },
                singleLine = true,
                modifier = Modifier.fillMaxWidth(),
                shape = MaterialTheme.shapes.medium
            )
            Spacer(Modifier.height(12.dp))
            AmountField(value = targetText, onValueChange = { targetText = it }, label = "Hedef tutar")
            Spacer(Modifier.height(12.dp))
            AmountField(value = savedText, onValueChange = { savedText = it }, label = "Şu ana kadar biriken (isteğe bağlı)")
            Spacer(Modifier.height(20.dp))
            Button(
                onClick = {
                    if (target != null) {
                        onSave(
                            Goal(
                                id = existing?.id ?: 0,
                                title = title.ifBlank { icon.label },
                                icon = icon.name,
                                targetAmount = target,
                                savedAmount = parseAmount(savedText) ?: 0.0,
                                isMain = existing?.isMain ?: false
                            )
                        )
                    }
                },
                enabled = target != null,
                modifier = Modifier.fillMaxWidth().height(52.dp),
                shape = MaterialTheme.shapes.medium
            ) { Text("Kaydet") }
            Spacer(Modifier.height(24.dp))
        }
    }
}

@Composable
private fun AddMoneyDialog(goal: Goal, onDismiss: () -> Unit, onConfirm: (Double) -> Unit) {
    var amountText by remember { mutableStateOf("") }
    val amount = parseAmount(amountText)
    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("${goal.title} için birikim ekle") },
        text = { AmountField(value = amountText, onValueChange = { amountText = it }, label = "Tutar") },
        confirmButton = {
            TextButton(onClick = { amount?.let(onConfirm) }, enabled = amount != null) { Text("Ekle") }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text("Vazgeç") } }
    )
}
