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
import com.wave.app.data.Profile
import com.wave.app.data.RecurringItem
import com.wave.app.data.ThemeMode
import com.wave.app.data.WaveRepository
import com.wave.app.export.ReportExporter
import com.wave.app.util.date
import kotlinx.coroutines.ExperimentalCoroutinesApi
import kotlinx.coroutines.flow.Flow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.flatMapLatest
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.LocalDate
import java.time.YearMonth

@OptIn(ExperimentalCoroutinesApi::class)
class WaveViewModel(application: Application) : AndroidViewModel(application) {
    private val profileManager = (application as WaveApp).profiles
    private val repository get() = profileManager.active.value.repository
    private val settingsStore get() = profileManager.active.value.settings

    val settings = profileManager.active
        .flatMapLatest { it.settings.state }
        .asState(settingsStore.state.value)
    val profiles = profileManager.sessions
        .flatMapLatest { sessions ->
            combine(sessions.map { session -> session.settings.state.map { Profile(session.id, it.nickname.orEmpty()) } }) { it.toList() }
        }
        .asState(emptyList())
    val activeProfileId get() = profileManager.active.value.id
    val expenses = activeData { it.expenses }.asState(emptyList())
    val incomes = activeData { it.incomes }.asState(emptyList())
    val recurringItems = activeData { it.recurringItems }.asState(emptyList())
    val goals = activeData { it.goals }.asState(emptyList())
    val budgets = activeData { it.budgets }
        .map { list -> list.associate { Category.fromName(it.category) to it.limitAmount } }
        .asState(emptyMap())

    var isUnlocked by mutableStateOf(false)
        private set

    var welcomeShown by mutableStateOf(false)
        private set

    init {
        viewModelScope.launch {
            profileManager.active.collect { it.repository.applyRecurringItems() }
        }
    }

    private fun <T> activeData(select: (WaveRepository) -> Flow<T>): Flow<T> =
        profileManager.active.flatMapLatest { select(it.repository) }

    private fun <T> Flow<T>.asState(initial: T): StateFlow<T> =
        stateIn(viewModelScope, SharingStarted.Eagerly, initial)

    fun finishWelcome() {
        welcomeShown = true
    }

    fun saveNickname(nickname: String) = settingsStore.setNickname(nickname.trim())

    fun unlock() {
        isUnlocked = true
    }

    fun createProfile(name: String) {
        showWelcomeAgain()
        profileManager.create(name)
    }

    fun switchProfile(id: Int) {
        showWelcomeAgain()
        profileManager.switchTo(id)
    }

    fun deleteActiveProfile() {
        showWelcomeAgain()
        viewModelScope.launch { profileManager.deleteActive() }
    }

    private fun showWelcomeAgain() {
        isUnlocked = false
        welcomeShown = false
    }

    fun finishOnboarding(salary: Double?, salaryDay: Int) = viewModelScope.launch {
        val session = profileManager.active.value
        if (salary != null) {
            session.repository.saveRecurringItem(
                RecurringItem(
                    title = "Maaş",
                    amount = salary,
                    category = Category.OTHER.name,
                    isIncome = true,
                    dayOfMonth = salaryDay
                )
            )
        }
        session.settings.setOnboardingDone()
    }

    fun saveExpense(expense: Expense) = viewModelScope.launch { repository.saveExpense(expense) }

    fun deleteExpense(expense: Expense) = viewModelScope.launch { repository.deleteExpense(expense) }

    fun addIncome(title: String, amount: Double, date: LocalDate) = viewModelScope.launch {
        repository.saveIncome(Income(title = title, amount = amount, dateEpochDay = date.toEpochDay()))
    }

    fun updateIncome(income: Income) = viewModelScope.launch {
        val recurring = income.recurringId?.let { repository.recurringItem(it) }
        if (recurring != null) {
            repository.saveRecurringItem(
                recurring.copy(title = income.title, amount = income.amount, dayOfMonth = income.date.dayOfMonth)
            )
        } else {
            repository.saveIncome(income.copy(recurringId = null))
        }
    }

    fun deleteIncome(income: Income) = viewModelScope.launch { repository.deleteIncome(income) }

    fun resetActiveProfile() = viewModelScope.launch {
        val session = profileManager.active.value
        session.repository.clearAll()
        session.settings.reset()
        showWelcomeAgain()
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
