package com.wave.app.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.Query
import androidx.room.Upsert
import kotlinx.coroutines.flow.Flow

@Dao
interface ExpenseDao {
    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, id DESC")
    fun observeAll(): Flow<List<Expense>>

    @Query("SELECT * FROM expenses ORDER BY dateEpochDay DESC, id DESC")
    suspend fun getAll(): List<Expense>

    @Upsert
    suspend fun upsert(expense: Expense)

    @Delete
    suspend fun delete(expense: Expense)

    @Query("DELETE FROM expenses WHERE recurringId = :recurringId AND dateEpochDay BETWEEN :startDay AND :endDay")
    suspend fun deleteRecurringBetween(recurringId: Long, startDay: Long, endDay: Long)
}

@Dao
interface IncomeDao {
    @Query("SELECT * FROM incomes ORDER BY dateEpochDay DESC, id DESC")
    fun observeAll(): Flow<List<Income>>

    @Query("SELECT * FROM incomes ORDER BY dateEpochDay DESC, id DESC")
    suspend fun getAll(): List<Income>

    @Upsert
    suspend fun upsert(income: Income)

    @Delete
    suspend fun delete(income: Income)

    @Query("DELETE FROM incomes WHERE recurringId = :recurringId AND dateEpochDay BETWEEN :startDay AND :endDay")
    suspend fun deleteRecurringBetween(recurringId: Long, startDay: Long, endDay: Long)
}

@Dao
interface RecurringDao {
    @Query("SELECT * FROM recurring_items ORDER BY isIncome DESC, dayOfMonth ASC")
    fun observeAll(): Flow<List<RecurringItem>>

    @Query("SELECT * FROM recurring_items")
    suspend fun getAll(): List<RecurringItem>

    @Insert
    suspend fun insert(item: RecurringItem): Long

    @Upsert
    suspend fun upsert(item: RecurringItem)

    @Delete
    suspend fun delete(item: RecurringItem)
}

@Dao
interface GoalDao {
    @Query("SELECT * FROM goals ORDER BY isMain DESC, id ASC")
    fun observeAll(): Flow<List<Goal>>

    @Query("SELECT * FROM goals ORDER BY id ASC")
    suspend fun getAll(): List<Goal>

    @Insert
    suspend fun insert(goal: Goal): Long

    @Upsert
    suspend fun upsert(goal: Goal)

    @Delete
    suspend fun delete(goal: Goal)

    @Query("UPDATE goals SET isMain = (id = :goalId)")
    suspend fun makeMain(goalId: Long)
}

@Dao
interface BudgetDao {
    @Query("SELECT * FROM category_budgets")
    fun observeAll(): Flow<List<CategoryBudget>>

    @Upsert
    suspend fun upsert(budget: CategoryBudget)

    @Query("DELETE FROM category_budgets WHERE category = :category")
    suspend fun deleteByCategory(category: String)
}
