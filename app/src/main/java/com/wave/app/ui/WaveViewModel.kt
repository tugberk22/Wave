package com.wave.app.ui

import android.app.Application
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.setValue
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.wave.app.WaveApp
import com.wave.app.data.AppCurrency
import com.wave.app.data.Category
import com.wave.app.data.Expense
import com.wave.app.data.Goal
import com.wave.app.data.Income
import com.wave.app.data.RecurringItem
import com.wave.app.data.ThemeMode
import com.wave.app.export.ReportExporter
import com.wave.app.util.MoneySettings
import com.wave.app.util.date
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

class WaveViewModel(application: Application) : AndroidViewModel(application) {
    private val waveApp = application as WaveApp
    private val repository = waveApp.repository
    private val settingsStore = waveApp.settings

    val settings = settingsStore.state
    val expenses = repository.expenses.asState(emptyList())
    val incomes = repository.incomes.asState(emptyList())
    val recurringItems = repository.recurringItems.asState(emptyList())
    val goals = repository.goals.asState(emptyList())
    val budgets = repository.budgets
        .map { list -> list.associate { Category.fromName(it.category) to it.limitAmount } }
        .asState(emptyMap())

    var isUnlocked by mutableStateOf(false)
        private set

    var welcomeShown by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch { repository.applyRecurringItems() }
    }

    private fun <T> Flow<T>.asState(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.Eagerly, initial)

    fun finishWelcome() {
        welcomeShown = true
    }

    fun saveNickname(nickname: String) = settingsStore.setNickname(nickname.trim())

    fun unlock() {
        isUnlocked = true
    }

    fun finishOnboarding(salary: Double?, salaryDay: Int) = viewModelScope.launch {
        if (salary != null) {
            repository.saveRecurringItem(
                RecurringItem(
                    title = "Maaş",
                    amount = salary,
                    category = Category.OTHER.name,
                    isIncome = true,
                    dayOfMonth = salaryDay
                )
            )
        }
        settingsStore.setOnboardingDone()
    }

    fun saveExpense(expense: Expense) = viewModelScope.launch { repository.saveExpense(expense) }

    fun deleteExpense(expense: Expense) = viewModelScope.launch { repository.deleteExpense(expense) }

    fun addIncome(title: String, amount: Double, date: LocalDate) = viewModelScope.launch {
        repository.saveIncome(Income(title = title, amount = amount, dateEpochDay = date.toEpochDay()))
    }

    fun updateIncome(income: Income) = viewModelScope.launch {
        val recurringId = income.recurringId
        val recurring = recurringId?.let { repository.recurringItem(it) }
        if (recurring != null) {
            repository.saveRecurringItem(
                recurring.copy(title = income.title, amount = income.amount, dayOfMonth = income.date.dayOfMonth)
            )
        } else {
            repository.saveIncome(income.copy(recurringId = null))
        }
    }

    fun deleteIncome(income: Income) = viewModelScope.launch { repository.deleteIncome(income) }

    fun resetAll() = viewModelScope.launch {
        repository.clearAll()
        settingsStore.reset()
        MoneySettings.currency = AppCurrency.TRY
        isUnlocked = false
        welcomeShown = false
    }

    fun saveRecurringItem(item: RecurringItem) = viewModelScope.launch { repository.saveRecurringItem(item) }

    fun deleteRecurringItem(item: RecurringItem) = viewModelScope.launch { repository.deleteRecurringItem(item) }

    fun saveGoal(goal: Goal) = viewModelScope.launch { repository.saveGoal(goal) }

    fun deleteGoal(goal: Goal) = viewModelScope.launch { repository.deleteGoal(goal) }

    fun makeMainGoal(goal: Goal) = viewModelScope.launch { repository.makeMainGoal(goal) }

    fun addMoneyToGoal(goal: Goal, amount: Double) = viewModelScope.launch {
        repository.saveGoal(goal.copy(savedAmount = (goal.savedAmount + amount).coerceAtLeast(0.0)))
    }

    fun setBudget(category: Category, limit: Double) = viewModelScope.launch { repository.setBudget(category, limit) }

    fun setThemeMode(mode: ThemeMode) = settingsStore.setThemeMode(mode)

    fun setCurrency(currency: AppCurrency) = settingsStore.setCurrency(currency)

    fun setReminderEnabled(enabled: Boolean) = settingsStore.setReminderEnabled(enabled)

    fun setPin(pin: String?) {
        settingsStore.setPin(pin)
        isUnlocked = true
    }

    fun exportMonth(month: YearMonth, asPdf: Boolean) {
        val exporter = ReportExporter(getApplication())
        val file = if (asPdf) {
            exporter.exportPdf(month, expenses.value, incomes.value)
        } else {
            exporter.exportCsv(month, expenses.value, incomes.value)
        }
        exporter.share(file)
    }
}
