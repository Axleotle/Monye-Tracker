package com.apuri.moneytracker.data

import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType {
    INCOME,
    EXPENSE
}

@Entity(tableName = "transactions")
data class TransactionEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val type: TransactionType,
    val category: String,
    val timestamp: Long = System.currentTimeMillis(),
    val note: String = "",
    val receiptUri: String? = null,
    val isRecurringInstance: Boolean = false
)

@Entity(tableName = "category_budgets")
data class CategoryBudgetEntity(
    @PrimaryKey val category: String,
    val monthlyLimit: Double
)

@Entity(tableName = "recurring_expenses")
data class RecurringExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val title: String,
    val amount: Double,
    val category: String,
    val dayOfMonth: Int,
    val lastAppliedYearMonth: String? = null
)

@Entity(tableName = "monthly_income_config")
data class MonthlyIncomeConfigEntity(
    @PrimaryKey val id: Int = 1,
    val fixedMonthlyIncome: Double = 0.0,
    val label: String = "Salary / Allowance"
)

@Entity(tableName = "other_expenses")
data class OtherExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val yearMonth: String,
    val title: String,
    val amount: Double,
    val isPaid: Boolean = false
)

@Entity(tableName = "salary_history")
data class SalaryHistoryEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val effectiveYearMonth: String,
    val amount: Double,
    val label: String = "Salary / Allowance"
)
