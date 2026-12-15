package com.wave.app.ui.summary

import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.rounded.AccountBalanceWallet
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalBottomSheet
import androidx.compose.material3.SegmentedButton
import androidx.compose.material3.SegmentedButtonDefaults
import androidx.compose.material3.SingleChoiceSegmentedButtonRow
import androidx.compose.material3.Text
import androidx.compose.material3.rememberModalBottomSheetState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableLongStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.saveable.rememberSaveable
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.wave.app.data.Expense
import com.wave.app.data.Income
import com.wave.app.ui.WaveViewModel
import com.wave.app.ui.components.BarChart
import com.wave.app.ui.components.EmptyHint
import com.wave.app.ui.components.ListRow
import com.wave.app.ui.components.ProgressBar
import com.wave.app.ui.components.SectionTitle
import com.wave.app.ui.components.WaveCard
import com.wave.app.ui.components.color
import com.wave.app.ui.components.icon
import com.wave.app.ui.components.netColor
import com.wave.app.ui.theme.PositiveGreen
import com.wave.app.util.MonthStatement
import com.wave.app.util.between
import com.wave.app.util.buildYearStatements
import com.wave.app.util.categoryType
import com.wave.app.util.date
import com.wave.app.util.displayName
import com.wave.app.util.formatMoney
import com.wave.app.util.formatSignedMoney
import com.wave.app.util.inMonth
import com.wave.app.util.inYear
import com.wave.app.util.incomesInMonth
import com.wave.app.util.monthName
import com.wave.app.util.shortMonthName
import com.wave.app.util.shortName
import com.wave.app.util.startOfWeek
import com.wave.app.util.total
import com.wave.app.util.totalsByCategory
import java.time.LocalDate
import java.time.YearMonth

private enum class SummaryPeriod(val label: String) {
    WEEK("Haftalık"),
    MONTH("Aylık"),
    YEAR("Yıllık")
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun SummaryScreen(viewModel: WaveViewModel, modifier: Modifier = Modifier) {
    val expenses by viewModel.expenses.collectAsStateWithLifecycle()
    val incomes by viewModel.incomes.collectAsStateWithLifecycle()
    var period by rememberSaveable { mutableStateOf(SummaryPeriod.MONTH) }

    Column(modifier = modifier.fillMaxSize()) {
        Text(
            "Özet",
            style = MaterialTheme.typography.headlineSmall,
            fontWeight = FontWeight.Bold,
            modifier = Modifier.padding(start = 20.dp, top = 16.dp)
        )
        SingleChoiceSegmentedButtonRow(modifier = Modifier.fillMaxWidth().padding(horizontal = 20.dp, vertical = 12.dp)) {
            SummaryPeriod.entries.forEachIndexed { index, option ->
                SegmentedButton(
                    selected = period == option,
                    onClick = { period = option },
                    shape = SegmentedButtonDefaults.itemShape(index, SummaryPeriod.entries.size)
                ) { Text(option.label) }
            }
        }
        when (period) {
            SummaryPeriod.WEEK -> WeeklyView(expenses)
            SummaryPeriod.MONTH -> MonthlyStatementView(expenses, incomes)
            SummaryPeriod.YEAR -> YearlyView(expenses)
        }
    }
}

@Composable
private fun PeriodSwitcher(title: String, onPrevious: () -> Unit, onNext: () -> Unit, canGoNext: Boolean) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        IconButton(onClick = onPrevious) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Önceki") }
        Text(title, modifier = Modifier.weight(1f), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold, textAlign = androidx.compose.ui.text.style.TextAlign.Center)
        IconButton(onClick = onNext, enabled = canGoNext) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Sonraki") }
    }
}

@Composable
private fun WeeklyView(expenses: List<Expense>) {
    var weekStartEpochDay by rememberSaveable { mutableLongStateOf(LocalDate.now().startOfWeek().toEpochDay()) }
    val weekStart = LocalDate.ofEpochDay(weekStartEpochDay)
    val weekEnd = weekStart.plusDays(6)
    val weekExpenses = expenses.between(weekStart, weekEnd)
    val days = (0L..6L).map { weekStart.plusDays(it) }
    val dailyTotals = days.map { day -> weekExpenses.filter { it.date == day }.total() }
    val todayIndex = days.indexOf(LocalDate.now())

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PeriodSwitcher(
                title = "${weekStart.dayOfMonth} ${shortMonthName(weekStart.monthValue)} - ${weekEnd.dayOfMonth} ${shortMonthName(weekEnd.monthValue)}",
                onPrevious = { weekStartEpochDay -= 7 },
                onNext = { weekStartEpochDay += 7 },
                canGoNext = weekEnd.isBefore(LocalDate.now())
            )
        }
        item {
            WaveCard {
                Text("Bu hafta harcanan", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatMoney(weekExpenses.total()), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                BarChart(values = dailyTotals, labels = days.map { it.dayOfWeek.shortName() }, highlightIndex = todayIndex)
            }
        }
        item { SectionTitle("Haftanın harcamaları") }
        if (weekExpenses.isEmpty()) item { EmptyHint("Bu hafta harcama yok.") }
        items(weekExpenses, key = { it.id }) { expense -> ExpenseRow(expense) }
    }
}

@Composable
private fun MonthlyStatementView(expenses: List<Expense>, incomes: List<Income>) {
    var year by rememberSaveable { mutableIntStateOf(LocalDate.now().year) }
    var selectedMonth by remember { mutableStateOf<YearMonth?>(null) }
    val statements = buildYearStatements(year, expenses, incomes)
    val yearlyNet = statements.sumOf { it.net }

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(8.dp)
    ) {
        item {
            PeriodSwitcher(
                title = year.toString(),
                onPrevious = { year-- },
                onNext = { year++ },
                canGoNext = year < LocalDate.now().year
            )
        }
        if (statements.isEmpty()) item { EmptyHint("Bu yıl için kayıt yok.") }
        items(statements, key = { it.month.toString() }) { statement ->
            StatementRow(statement, onClick = { selectedMonth = statement.month })
        }
        item {
            WaveCard(containerColor = MaterialTheme.colorScheme.primaryContainer, modifier = Modifier.padding(top = 8.dp)) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Column(modifier = Modifier.weight(1f)) {
                        Text("$year toplam birikim", fontWeight = FontWeight.SemiBold)
                        Text(
                            "Gelir ${formatMoney(statements.sumOf { it.income })} · Gider ${formatMoney(statements.sumOf { it.expense })}",
                            style = MaterialTheme.typography.bodySmall,
                            color = MaterialTheme.colorScheme.onPrimaryContainer
                        )
                    }
                    Text(formatSignedMoney(yearlyNet), color = netColor(yearlyNet), fontWeight = FontWeight.Bold, fontSize = 20.sp)
                }
            }
        }
    }

    selectedMonth?.let { month ->
        MonthDetailSheet(month, expenses, incomes, onDismiss = { selectedMonth = null })
    }
}

@Composable
private fun StatementRow(statement: MonthStatement, onClick: () -> Unit) {
    WaveCard(onClick = onClick) {
        Row(verticalAlignment = Alignment.CenterVertically) {
            Column(modifier = Modifier.weight(1f)) {
                Text(monthName(statement.month.monthValue), style = MaterialTheme.typography.titleMedium, fontWeight = FontWeight.SemiBold)
                Text(
                    "Gelir ${formatMoney(statement.income)} · Gider ${formatMoney(statement.expense)}",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
            Text(formatSignedMoney(statement.net), color = netColor(statement.net), fontWeight = FontWeight.Bold, fontSize = 18.sp)
        }
    }
}

@Composable
private fun YearlyView(expenses: List<Expense>) {
    var year by rememberSaveable { mutableIntStateOf(LocalDate.now().year) }
    val yearExpenses = expenses.inYear(year)
    val monthlyTotals = (1..12).map { month -> yearExpenses.inMonth(YearMonth.of(year, month)).total() }
    val yearTotal = yearExpenses.total()
    val highlight = if (year == LocalDate.now().year) LocalDate.now().monthValue - 1 else -1

    LazyColumn(
        contentPadding = PaddingValues(start = 20.dp, end = 20.dp, bottom = 96.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            PeriodSwitcher(
                title = year.toString(),
                onPrevious = { year-- },
                onNext = { year++ },
                canGoNext = year < LocalDate.now().year
            )
        }
        item {
            WaveCard {
                Text("$year yılında harcanan", color = MaterialTheme.colorScheme.onSurfaceVariant)
                Text(formatMoney(yearTotal), fontSize = 30.sp, fontWeight = FontWeight.Bold)
                Spacer(Modifier.height(16.dp))
                BarChart(
                    values = monthlyTotals,
                    labels = (1..12).map { shortMonthName(it).take(1) },
                    highlightIndex = highlight
                )
            }
        }
        item { SectionTitle("Kategoriler") }
        val totals = yearExpenses.totalsByCategory()
        if (totals.isEmpty()) item { EmptyHint("Bu yıl harcama yok.") }
        items(totals, key = { it.category.name }) { item ->
            Column {
                ListRow(
                    icon = item.category.icon,
                    iconTint = item.category.color,
                    title = item.category.label,
                    subtitle = "%${(item.total / yearTotal * 100).toInt()}",
                    trailing = formatMoney(item.total)
                )
                ProgressBar((item.total / yearTotal).toFloat(), item.category.color)
            }
        }
    }
}

@Composable
private fun ExpenseRow(expense: Expense) {
    ListRow(
        icon = expense.categoryType.icon,
        iconTint = expense.categoryType.color,
        title = expense.note.ifBlank { expense.categoryType.label },
        subtitle = "${expense.categoryType.label} · ${expense.date.displayName()}",
        trailing = "-${formatMoney(expense.amount)}"
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
private fun MonthDetailSheet(month: YearMonth, expenses: List<Expense>, incomes: List<Income>, onDismiss: () -> Unit) {
    val monthExpenses = expenses.inMonth(month)
    val monthIncomes = incomes.incomesInMonth(month)
    val incomeTotal = monthIncomes.sumOf { it.amount }
    val expenseTotal = monthExpenses.total()
    val net = incomeTotal - expenseTotal

    ModalBottomSheet(onDismissRequest = onDismiss, sheetState = rememberModalBottomSheetState(skipPartiallyExpanded = true)) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .verticalScroll(rememberScrollState())
                .padding(horizontal = 20.dp)
                .navigationBarsPadding()
        ) {
            Text(month.displayName(), style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Text(formatSignedMoney(net), color = netColor(net), fontSize = 28.sp, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            SectionTitle("Gelirler · ${formatMoney(incomeTotal)}")
            if (monthIncomes.isEmpty()) EmptyHint("Gelir yok.")
            monthIncomes.forEach { income ->
                ListRow(
                    icon = Icons.Rounded.AccountBalanceWallet,
                    iconTint = PositiveGreen,
                    title = income.title,
                    subtitle = income.date.displayName(),
                    trailing = "+${formatMoney(income.amount)}",
                    trailingColor = PositiveGreen
                )
            }
            HorizontalDivider(modifier = Modifier.padding(vertical = 8.dp))
            SectionTitle("Giderler · ${formatMoney(expenseTotal)}")
            if (monthExpenses.isEmpty()) EmptyHint("Harcama yok.")
            monthExpenses.totalsByCategory().forEach { item ->
                ListRow(
                    icon = item.category.icon,
                    iconTint = item.category.color,
                    title = item.category.label,
                    subtitle = null,
                    trailing = "-${formatMoney(item.total)}"
                )
            }
            Spacer(Modifier.height(24.dp))
        }
    }
}
