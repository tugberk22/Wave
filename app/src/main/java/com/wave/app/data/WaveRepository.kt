package com.wave.app.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.sync.Mutex
import kotlinx.coroutines.sync.withLock
import kotlinx.coroutines.withContext
import java.time.LocalDate
import java.time.YearMonth

class WaveRepository(private val database: WaveDatabase) {
    private val expenseDao = database.expenseDao()
    private val incomeDao = database.incomeDao()
    private val recurringDao = database.recurringDao()
    private val goalDao = database.goalDao()
    private val budgetDao = database.budgetDao()
    private val recurringLock = Mutex()

    val expenses = expenseDao.observeAll()
    val incomes = incomeDao.observeAll()
    val recurringItems = recurringDao.observeAll()
    val goals = goalDao.observeAll()
    val budgets = budgetDao.observeAll()

    suspend fun allRecurringItems() = recurringDao.getAll()

    suspend fun saveExpense(expense: Expense) = expenseDao.upsert(expense)

    suspend fun deleteExpense(expense: Expense) = expenseDao.delete(expense)

    suspend fun saveIncome(income: Income) = incomeDao.upsert(income)

    suspend fun deleteIncome(income: Income) = incomeDao.delete(income)

    suspend fun recurringItem(id: Long) = recurringDao.getAll().firstOrNull { it.id == id }

    suspend fun clearAll() = recurringLock.withLock {
        withContext(Dispatchers.IO) { database.clearAllTables() }
    }

    suspend fun saveRecurringItem(item: RecurringItem, today: LocalDate = LocalDate.now()) = recurringLock.withLock {
        if (item.id == 0L) {
            val newId = recurringDao.insert(item.copy(lastAddedMonth = ""))
            addEntryForMonth(item.copy(id = newId), YearMonth.from(today))
        } else {
            removeEntryForMonth(item.id, YearMonth.from(today))
            recurringDao.upsert(item)
            addEntryForMonth(item, YearMonth.from(today))
        }
    }

    suspend fun deleteRecurringItem(item: RecurringItem) = recurringDao.delete(item)

    suspend fun applyRecurringItems(today: LocalDate = LocalDate.now()) = recurringLock.withLock {
        val currentMonth = YearMonth.from(today)
        recurringDao.getAll()
            .filter { it.lastAddedMonth != currentMonth.toString() }
            .forEach { addEntryForMonth(it, currentMonth) }
    }

    private suspend fun addEntryForMonth(item: RecurringItem, month: YearMonth) {
        val day = item.dayOfMonth.coerceIn(1, month.lengthOfMonth())
        val epochDay = month.atDay(day).toEpochDay()
        if (item.isIncome) {
            incomeDao.upsert(
                Income(title = item.title, amount = item.amount, dateEpochDay = epochDay, recurringId = item.id)
            )
        } else {
            expenseDao.upsert(
                Expense(
                    amount = item.amount,
                    category = item.category,
                    dateEpochDay = epochDay,
                    note = item.title,
                    recurringId = item.id
                )
            )
        }
        recurringDao.upsert(item.copy(lastAddedMonth = month.toString()))
    }

    private suspend fun removeEntryForMonth(recurringId: Long, month: YearMonth) {
        val start = month.atDay(1).toEpochDay()
        val end = month.atEndOfMonth().toEpochDay()
        expenseDao.deleteRecurringBetween(recurringId, start, end)
        incomeDao.deleteRecurringBetween(recurringId, start, end)
    }

    suspend fun saveGoal(goal: Goal) {
        if (goal.id == 0L) {
            val isFirstGoal = goalDao.getAll().isEmpty()
            val newId = goalDao.insert(goal.copy(isMain = false))
            if (isFirstGoal) goalDao.makeMain(newId)
        } else {
            goalDao.upsert(goal)
        }
    }

    suspend fun deleteGoal(goal: Goal) {
        goalDao.delete(goal)
        val remaining = goalDao.getAll()
        if (goal.isMain && remaining.isNotEmpty()) goalDao.makeMain(remaining.first().id)
    }

    suspend fun makeMainGoal(goal: Goal) = goalDao.makeMain(goal.id)

    suspend fun setBudget(category: Category, limit: Double) {
        if (limit <= 0) budgetDao.deleteByCategory(category.name)
        else budgetDao.upsert(CategoryBudget(category.name, limit))
    }
}
