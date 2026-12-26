package com.apuri.moneytracker.data

import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface MoneyDao {
    @Query("SELECT * FROM transactions ORDER BY timestamp DESC")
    fun observeAllTransactions(): Flow<List<TransactionEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTransaction(transaction: TransactionEntity): Long

    @Delete
    suspend fun deleteTransaction(transaction: TransactionEntity)

    @Query("SELECT * FROM category_budgets ORDER BY category ASC")
    fun observeBudgets(): Flow<List<CategoryBudgetEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertBudget(budget: CategoryBudgetEntity)

    @Delete
    suspend fun deleteBudget(budget: CategoryBudgetEntity)

    @Query("SELECT * FROM recurring_expenses ORDER BY dayOfMonth ASC")
    fun observeRecurringExpenses(): Flow<List<RecurringExpenseEntity>>

    @Query("SELECT * FROM recurring_expenses")
    suspend fun getRecurringExpensesOnce(): List<RecurringExpenseEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertRecurringExpense(item: RecurringExpenseEntity): Long

    @Update
    suspend fun updateRecurringExpense(item: RecurringExpenseEntity)

    @Delete
    suspend fun deleteRecurringExpense(item: RecurringExpenseEntity)

    @Query("SELECT * FROM monthly_income_config WHERE id = 1")
    fun observeIncomeConfig(): Flow<MonthlyIncomeConfigEntity?>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertIncomeConfig(config: MonthlyIncomeConfigEntity)

    @Query("SELECT * FROM other_expenses ORDER BY id ASC")
    fun observeOtherExpenses(): Flow<List<OtherExpenseEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertOtherExpense(item: OtherExpenseEntity): Long

    @Update
    suspend fun updateOtherExpense(item: OtherExpenseEntity)

    @Delete
    suspend fun deleteOtherExpense(item: OtherExpenseEntity)

    @Query("SELECT * FROM salary_history ORDER BY effectiveYearMonth DESC")
    fun observeSalaryHistory(): Flow<List<SalaryHistoryEntity>>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSalaryHistory(item: SalaryHistoryEntity): Long

    @Delete
    suspend fun deleteSalaryHistory(item: SalaryHistoryEntity)
}
