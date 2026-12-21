package com.wave.app.ui.home

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Add
import androidx.compose.material.icons.rounded.Star
import androidx.compose.material3.FilledTonalButton
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wave.app.data.Category
import com.wave.app.data.Expense
import com.wave.app.data.Goal
import com.wave.app.data.GoalIcon
import com.wave.app.ui.WaveViewModel
import com.wave.app.ui.components.BarChart
import com.wave.app.ui.components.ChartSlice
import com.wave.app.ui.components.DonutChart
import com.wave.app.ui.components.EmptyHint
import com.wave.app.ui.components.IconBubble
import com.wave.app.ui.components.ListRow
import com.wave.app.ui.components.ProgressBar
import com.wave.app.ui.components.SectionTitle
import com.wave.app.ui.components.WaveCard
import com.wave.app.ui.components.color
import com.wave.app.ui.components.icon
import com.wave.app.ui.components.netColor
import com.wave.app.ui.theme.NegativeRed
import com.wave.app.data.Income
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import com.wave.app.ui.theme.PositiveGreen
import com.wave.app.ui.theme.SoftTurquoise
import com.wave.app.ui.theme.WaveBlue
import com.wave.app.util.CategoryTotal
import com.wave.app.util.between
import com.wave.app.util.shortName
import com.wave.app.util.startOfWeek
import com.wave.app.util.categoryType
import com.wave.app.util.date
import com.wave.app.util.displayName
import com.wave.app.util.formatMoney
import com.wave.app.util.formatSignedMoney
import com.wave.app.util.inMonth
import com.wave.app.util.incomeTotal
import com.wave.app.util.incomesInMonth
import com.wave.app.util.total
import com.wave.app.util.totalsByCategory
import java.time.LocalDate
import java.time.YearMonth

@Composable
fun HomeScreen(viewModel: WaveViewModel, modifier: Modifier = Modifier) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val incomes by viewModel.incomes.collectAsStateWithLifecycle()
    val goals by viewModel.goals.collectAsStateWithLifecycle()
    val budgets by viewModel.budgets.collectAsStateWithLifecycle()

    val currentMonth = YearMonth.now()
    val monthExpenses = expenses.inMonth(currentMonth)
    val spent = monthExpenses.total()
    val earned = incomes.incomesInMonth(currentMonth).incomeTotal()
    val net = earned - spent
    val categoryTotals = monthExpenses.totalsByCategory()
    val mainGoal = goals.firstOrNull { it.isMain }

    var editingExpense by remember { mutableStateOf<Expense?>(null) }
    var showIncomeSheet by remember { mutableStateOf(false) }
    var editingIncome by remember { mutableStateOf<Income?>(null) }
    val monthIncomes = incomes.incomesInMonth(currentMonth)

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, top = 16.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item { HomeHeader(currentMonth) }
        item {
            MonthOverviewCard(
                spent = spent,
                earned = earned,
                net = net,
                onAddIncome = { showIncomeSheet = true }
            )
        }
        item { WeekCard(expenses) }
        item { CategoryCard(categoryTotals, spent, budgets) }
        item { MainGoalCard(mainGoal) }
        if (monthIncomes.isNotEmpty()) {
            item { SectionTitle("Bu ayın gelirleri") }
            items(monthIncomes, key = { "income-${it.id}" }) { income ->
                ListRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = PositiveGreen,
                    title = income.title,
                    subtitle = if (income.recurringId != null) "Her ay · ${income.date.displayName()}" else income.date.displayName(),
                    trailing = "+${formatMoney(income.amount)}",
                    trailingColor = PositiveGreen,
                    onClick = { editingIncome = income }
                )
            }
        }
        item { SectionTitle("Son harcamalar") }
        if (monthExpenses.isEmpty()) {
            item { EmptyHint("Bu ay henüz harcama yok. + ile ekleyebilirsin.") }
        }
        items(monthExpenses.take(8), key = { it.id }) { expense ->
            ListRow(
                icon = expense.categoryType.icon,
                iconTint = expense.categoryType.color,
                title = expense.note.ifBlank { expense.categoryType.label },
                subtitle = "${expense.categoryType.label} · ${expense.date.displayName()}",
                trailing = "-${formatMoney(expense.amount)}",
                onClick = { editingExpense = expense }
            )
        }
    }

    editingExpense?.let { expense ->
        ExpenseSheet(
            existing = expense,
            onDismiss = { editingExpense = null },
            onSave = {
                viewModel.saveExpense(it)
                editingExpense = null
            },
            onDelete = {
                viewModel.deleteExpense(expense)
                editingExpense = null
            }
        )
    }

    if (showIncomeSheet) {
        IncomeSheet(
            existing = null,
            onDismiss = { showIncomeSheet = false },
            onSave = {
                viewModel.addIncome(it.title, it.amount, it.date)
                showIncomeSheet = false
            },
            onDelete = null
        )
    }

    editingIncome?.let { income ->
        IncomeSheet(
            existing = income,
            onDismiss = { editingIncome = null },
            onSave = {
                viewModel.updateIncome(it)
                editingIncome = null
            },
            onDelete = {
                viewModel.deleteIncome(income)
                editingIncome = null
            }
        )
    }
}

@Composable
private fun MonthOverviewCard(spent: Double, earned: Double, net: Double, onAddIncome: () -> Unit) {
    WaveCard(brush = Brush.linearGradient(listOf(WaveBlue, SoftTurquoise))) {
        val onPrimary = Color.White
        Text("Bu ay harcanan", color = onPrimary.copy(alpha = 0.85f))
        Text(formatMoney(spent), color = onPrimary, fontSize = 38.sp, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text("Ay sonu durumu", color = onPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
                Text(
                    formatSignedMoney(net),
                    color = if (net >= 0) Color(0xFFB9F6CA) else Color(0xFFFFCDD2),
                    fontSize = 22.sp,
                    fontWeight = FontWeight.Bold
                )
                Text("Gelir: ${formatMoney(earned)}", color = onPrimary.copy(alpha = 0.85f), style = MaterialTheme.typography.bodySmall)
            }
            FilledTonalButton(onClick = onAddIncome) {
                Icon(Icons.Rounded.Add, contentDescription = null)
                Spacer(Modifier.width(4.dp))
                Text("Gelir")
            }
        }
    }
}

@Composable
private fun CategoryCard(totals: List<CategoryTotal>, spent: Double, budgets: Map<Category, Double>) {
    WaveCard {
        Text("Kategorilere göre", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
        Spacer(Modifier.height(12.dp))
        if (totals.isEmpty()) {
            EmptyHint("Harcama ekledikçe burada grafik oluşur.")
            return@WaveCard
        }
        Row(verticalAlignment = Alignment.CenterVertically) {
            DonutChart(
                slices = totals.map { ChartSlice(it.total, it.category.color) },
                centerTitle = "Toplam",
                centerValue = formatMoney(spent),
                size = 140.dp
            )
            Spacer(Modifier.width(16.dp))
            Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                totals.take(5).forEach { item ->
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Text("● ", color = item.category.color)
                        Text(item.category.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                        Text("%${(item.total / spent * 100).toInt()}", style = MaterialTheme.typography.bodySmall, fontWeight = FontWeight.SemiBold)
                    }
                }
            }
        }
        val limited = totals.filter { budgets.containsKey(it.category) }
        if (limited.isNotEmpty()) {
            Spacer(Modifier.height(12.dp))
            Text("Bütçe limitleri", style = MaterialTheme.typography.labelLarge)
            limited.forEach { item ->
                val limit = budgets.getValue(item.category)
                val reached = item.total >= limit
                Row(modifier = Modifier.fillMaxWidth().padding(top = 6.dp)) {
                    Text(item.category.label, style = MaterialTheme.typography.bodySmall, modifier = Modifier.weight(1f))
                    Text(
                        "${formatMoney(item.total)} / ${formatMoney(limit)}",
                        style = MaterialTheme.typography.bodySmall,
                        color = if (reached) NegativeRed else MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                ProgressBar((item.total / limit).toFloat(), if (reached) NegativeRed else item.category.color)
            }
        }
    }
}

@Composable
private fun MainGoalCard(goal: Goal?) {
    WaveCard(containerColor = MaterialTheme.colorScheme.secondaryContainer) {
        if (goal == null) {
            Text("Ana hedefin yok", fontWeight = FontWeight.SemiBold)
            Text(
                "Hedefler sekmesinden ne için biriktirdiğini ekle.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSecondaryContainer
            )
            return@WaveCard
        }
        val progress = if (goal.targetAmount > 0) goal.savedAmount / goal.targetAmount else 0.0
        Row(verticalAlignment = Alignment.CenterVertically) {
            IconBubble(GoalIcon.fromName(goal.icon).icon, SoftTurquoise)
            Spacer(Modifier.width(12.dp))
            Column(modifier = Modifier.weight(1f)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(goal.title, fontWeight = FontWeight.SemiBold)
                    Icon(Icons.Rounded.Star, contentDescription = null, tint = Color(0xFFF2B640), modifier = Modifier.padding(start = 4.dp))
                }
                Text(
                    "${formatMoney(goal.savedAmount)} / ${formatMoney(goal.targetAmount)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSecondaryContainer
                )
            }
            Text("%${(progress * 100).toInt().coerceAtMost(100)}", fontWeight = FontWeight.Bold, color = netColor(1.0))
        }
        ProgressBar(progress.toFloat(), SoftTurquoise)
        Text(
            if (progress >= 1) "Tebrikler, hedefine ulaştın!" else "Unutma, ${goal.title.lowercase()} için biriktiriyorsun.",
            style = MaterialTheme.typography.bodySmall,
            color = MaterialTheme.colorScheme.onSecondaryContainer
        )
    }
}

@Composable
private fun WeekCard(expenses: List<Expense>) {
    val today = LocalDate.now()
    val weekStart = today.startOfWeek()
    val days = (0L..6L).map { weekStart.plusDays(it) }
    val weekExpenses = expenses.between(weekStart, weekStart.plusDays(6))
    val dailyTotals = days.map { day -> weekExpenses.filter { it.date == day }.total() }
    WaveCard {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Text("Bu hafta", style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, modifier = Modifier.weight(1f))
            Text(formatMoney(weekExpenses.total()), fontWeight = FontWeight.Bold, color = MaterialTheme.colorScheme.primary)
        }
        Spacer(Modifier.height(12.dp))
        BarChart(
            values = dailyTotals,
            labels = days.map { it.dayOfWeek.shortName() },
            highlightIndex = days.indexOf(today),
            chartHeight = 90.dp
        )
    }
}
