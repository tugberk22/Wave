package com.wave.app.data

import android.content.Context
import androidx.room.Database
import androidx.room.Room
import androidx.room.RoomDatabase

@Database(
    entities = [Expense::class, Income::class, RecurringItem::class, Goal::class, CategoryBudget::class],
    version = 1,
    exportSchema = false
)
abstract class WaveDatabase : RoomDatabase() {
    abstract fun expenseDao(): ExpenseDao
    abstract fun incomeDao(): IncomeDao
    abstract fun recurringDao(): RecurringDao
    abstract fun goalDao(): GoalDao
    abstract fun budgetDao(): BudgetDao

    companion object {
        fun create(context: Context, name: String): WaveDatabase =
            Room.databaseBuilder(context, WaveDatabase::class.java, name).build()
    }
}
