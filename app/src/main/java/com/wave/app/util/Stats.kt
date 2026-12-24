package com.wave.app.util

import com.wave.app.data.Category
import com.wave.app.data.Expense
import com.wave.app.data.Income
import java.time.DayOfWeek
import java.time.LocalDate
import java.time.YearMonth
import java.time.temporal.TemporalAdjusters

val Expense.date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)
val Expense.categoryType: Category get() = Category.fromName(category)
val Income.date: LocalDate get() = LocalDate.ofEpochDay(dateEpochDay)

data class MonthStatement(val month: YearMonth, val income: Double, val expense: Double) {
    val net: Double get() = income - expense
}

data class CategoryTotal(val category: Category, val total: Double)

fun List<Expense>.inMonth(month: YearMonth) = filter { YearMonth.from(it.date) == month }

fun List<Income>.incomesInMonth(month: YearMonth) = filter { YearMonth.from(it.date) == month }

fun List<Expense>.inYear(year: Int) = filter { it.date.year == year }

fun List<Expense>.between(start: LocalDate, end: LocalDate) =
    filter { !it.date.isBefore(start) && !it.date.isAfter(end) }

fun List<Expense>.total() = sumOf { it.amount }

fun List<Income>.incomeTotal() = sumOf { it.amount }

fun List<Expense>.totalsByCategory(): List<CategoryTotal> =
    groupBy { it.categoryType }
        .map { (category, items) -> CategoryTotal(category, items.total()) }
        .sortedByDescending { it.total }

fun List<Expense>.dailyTotals(days: List<LocalDate>): List<Double> =
    days.map { day -> filter { it.date == day }.total() }

fun LocalDate.startOfWeek(): LocalDate = with(TemporalAdjusters.previousOrSame(DayOfWeek.MONDAY))

fun buildYearStatements(
    year: Int,
    expenses: List<Expense>,
    incomes: List<Income>
): List<MonthStatement> {
    val today = LocalDate.now()
    val lastMonth = when {
        year < today.year -> 12
        year == today.year -> today.monthValue
        else -> 0
    }
    return (1..lastMonth).map { monthNumber ->
        val month = YearMonth.of(year, monthNumber)
        MonthStatement(
            month = month,
            income = incomes.incomesInMonth(month).incomeTotal(),
            expense = expenses.inMonth(month).total()
        )
    }.filter { it.income > 0 || it.expense > 0 || it.month == YearMonth.from(today) }
        .reversed()
}
