package com.apuri.moneytracker.data

import kotlinx.coroutines.flow.Flow
import java.time.LocalDate
import java.time.YearMonth
import java.time.ZoneId

class MoneyRepository(private val dao: MoneyDao) {
    val transactions: Flow<List<TransactionEntity>> = dao.observeAllTransactions()
    val budgets: Flow<List<CategoryBudgetEntity>> = dao.observeBudgets()
    val recurringExpenses: Flow<List<RecurringExpenseEntity>> = dao.observeRecurringExpenses()
    val incomeConfig: Flow<MonthlyIncomeConfigEntity?> = dao.observeIncomeConfig()
    val otherExpenses: Flow<List<OtherExpenseEntity>> = dao.observeOtherExpenses()
    val salaryHistory: Flow<List<SalaryHistoryEntity>> = dao.observeSalaryHistory()

    suspend fun addTransaction(transaction: TransactionEntity) {
        dao.insertTransaction(transaction)
    }

    suspend fun deleteTransaction(transaction: TransactionEntity) {
        dao.deleteTransaction(transaction)
    }

    suspend fun setBudget(category: String, monthlyLimit: Double) {
        dao.upsertBudget(CategoryBudgetEntity(category = category, monthlyLimit = monthlyLimit))
    }

    suspend fun deleteBudget(budget: CategoryBudgetEntity) {
        dao.deleteBudget(budget)
    }

    suspend fun addRecurringExpense(item: RecurringExpenseEntity) {
        dao.insertRecurringExpense(item)
    }

    suspend fun deleteRecurringExpense(item: RecurringExpenseEntity) {
        dao.deleteRecurringExpense(item)
    }

    suspend fun setFixedMonthlyIncome(amount: Double, label: String) {
        dao.upsertIncomeConfig(MonthlyIncomeConfigEntity(id = 1, fixedMonthlyIncome = amount, label = label))
    }

    suspend fun addOtherExpense(item: OtherExpenseEntity) {
        dao.insertOtherExpense(item)
    }

    suspend fun updateOtherExpense(item: OtherExpenseEntity) {
        dao.updateOtherExpense(item)
    }

    suspend fun deleteOtherExpense(item: OtherExpenseEntity) {
        dao.deleteOtherExpense(item)
    }

    suspend fun addSalaryChange(effectiveYearMonth: String, amount: Double, label: String) {
        dao.insertSalaryHistory(
            SalaryHistoryEntity(
                effectiveYearMonth = effectiveYearMonth,
                amount = amount,
                label = label
            )
        )
    }

    suspend fun deleteSalaryChange(item: SalaryHistoryEntity) {
        dao.deleteSalaryHistory(item)
    }

    suspend fun applyDueRecurringExpenses(now: LocalDate = LocalDate.now()) {
        val currentYm = YearMonth.from(now).toString()
        val items = dao.getRecurringExpensesOnce()
        for (item in items) {
            if (item.lastAppliedYearMonth != currentYm && now.dayOfMonth >= item.dayOfMonth.coerceIn(1, 28)) {
                val timestamp = now.atStartOfDay(ZoneId.systemDefault()).toInstant().toEpochMilli()
                dao.insertTransaction(
                    TransactionEntity(
                        title = item.title,
                        amount = item.amount,
                        type = TransactionType.EXPENSE,
                        category = item.category,
                        timestamp = timestamp,
                        note = "Recurring monthly expense",
                        isRecurringInstance = true
                    )
                )
                dao.updateRecurringExpense(item.copy(lastAppliedYearMonth = currentYm))
            }
        }
    }
}
