package com.apuri.moneytracker.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apuri.moneytracker.data.CategoryBudgetEntity
import com.apuri.moneytracker.data.MoneyRepository
import com.apuri.moneytracker.data.RecurringExpenseEntity
import com.apuri.moneytracker.data.TransactionEntity
import com.apuri.moneytracker.data.TransactionType
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

data class CategorySpend(
    val category: String,
    val spent: Double,
    val budgetLimit: Double?
) {
    val isOverBudget: Boolean
        get() = budgetLimit != null && budgetLimit > 0 && spent > budgetLimit
}

data class MonthlyTrendItem(
    val yearMonth: YearMonth,
    val totalIncome: Double,
    val totalExpenses: Double
) {
    val netProfit: Double get() = totalIncome - totalExpenses
    val profitPercent: Double get() = if (totalIncome > 0) (netProfit / totalIncome) * 100.0 else 0.0
}

data class MoneyUiState(
    val selectedMonth: YearMonth = YearMonth.now(),
    val fixedIncome: Double = 0.0,
    val fixedIncomeLabel: String = "Salary / Allowance",
    val extraIncome: Double = 0.0,
    val totalIncome: Double = 0.0,
    val totalExpenses: Double = 0.0,
    val netProfit: Double = 0.0,
    val profitPercent: Double = 0.0,
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val categorySpends: List<CategorySpend> = emptyList(),
    val overBudgetCategories: List<CategorySpend> = emptyList(),
    val recurringExpenses: List<RecurringExpenseEntity> = emptyList(),
    val monthlyTrends: List<MonthlyTrendItem> = emptyList()
)

class MoneyViewModel(private val repository: MoneyRepository) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())

    init {
        viewModelScope.launch {
            repository.applyDueRecurringExpenses()
        }
    }

    val uiState: StateFlow<MoneyUiState> = combine(
        selectedMonth,
        repository.transactions,
        repository.budgets,
        repository.recurringExpenses,
        repository.incomeConfig
    ) { month, transactions, budgets, recurring, incomeConfig ->
        val zone = ZoneId.systemDefault()
        val fixedIncome = incomeConfig?.fixedMonthlyIncome ?: 0.0
        val fixedLabel = incomeConfig?.label ?: "Salary / Allowance"

        val monthTx = transactions.filter { tx ->
            val txMonth = YearMonth.from(Instant.ofEpochMilli(tx.timestamp).atZone(zone))
            txMonth == month
        }

        val extraIncome = monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalIncome = fixedIncome + extraIncome
        val totalExpenses = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val netProfit = totalIncome - totalExpenses
        val profitPercent = if (totalIncome > 0.0) (netProfit / totalIncome) * 100.0 else 0.0

        val budgetMap = budgets.associateBy { it.category }
        val spentByCategory = monthTx
            .filter { it.type == TransactionType.EXPENSE }
            .groupBy { it.category }
            .mapValues { (_, list) -> list.sumOf { it.amount } }

        val allCategories = (spentByCategory.keys + budgetMap.keys).sorted()
        val categorySpends = allCategories.map { cat ->
            CategorySpend(
                category = cat,
                spent = spentByCategory[cat] ?: 0.0,
                budgetLimit = budgetMap[cat]?.monthlyLimit
            )
        }.sortedByDescending { it.spent }

        val overBudget = categorySpends.filter { it.isOverBudget }

        val trends = (0L..5L).map { offset ->
            val ym = month.minusMonths(offset)
            val ymTx = transactions.filter { tx ->
                YearMonth.from(Instant.ofEpochMilli(tx.timestamp).atZone(zone)) == ym
            }
            val ymExtra = ymTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
            val ymExp = ymTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
            MonthlyTrendItem(
                yearMonth = ym,
                totalIncome = fixedIncome + ymExtra,
                totalExpenses = ymExp
            )
        }.reversed()

        MoneyUiState(
            selectedMonth = month,
            fixedIncome = fixedIncome,
            fixedIncomeLabel = fixedLabel,
            extraIncome = extraIncome,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            netProfit = netProfit,
            profitPercent = profitPercent,
            monthTransactions = monthTx,
            categorySpends = categorySpends,
            overBudgetCategories = overBudget,
            recurringExpenses = recurring,
            monthlyTrends = trends
        )
    }.stateIn(
        scope = viewModelScope,
        started = SharingStarted.WhileSubscribed(5000),
        initialValue = MoneyUiState()
    )

    fun previousMonth() {
        selectedMonth.value = selectedMonth.value.minusMonths(1)
    }

    fun nextMonth() {
        selectedMonth.value = selectedMonth.value.plusMonths(1)
    }

    fun addTransaction(
        title: String,
        amount: Double,
        type: TransactionType,
        category: String,
        note: String,
        receiptUri: String?
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    note = note,
                    receiptUri = receiptUri
                )
            )
        }
    }

    fun deleteTransaction(tx: TransactionEntity) {
        viewModelScope.launch { repository.deleteTransaction(tx) }
    }

    fun setFixedIncome(amount: Double, label: String) {
        viewModelScope.launch { repository.setFixedMonthlyIncome(amount, label) }
    }

    fun setBudget(category: String, limit: Double) {
        viewModelScope.launch { repository.setBudget(category, limit) }
    }

    fun deleteBudget(category: String, limit: Double) {
        viewModelScope.launch {
            repository.deleteBudget(CategoryBudgetEntity(category = category, monthlyLimit = limit))
        }
    }

    fun addRecurringExpense(title: String, amount: Double, category: String, dayOfMonth: Int) {
        viewModelScope.launch {
            repository.addRecurringExpense(
                RecurringExpenseEntity(
                    title = title,
                    amount = amount,
                    category = category,
                    dayOfMonth = dayOfMonth.coerceIn(1, 28)
                )
            )
            repository.applyDueRecurringExpenses()
        }
    }

    fun deleteRecurringExpense(item: RecurringExpenseEntity) {
        viewModelScope.launch { repository.deleteRecurringExpense(item) }
    }

    companion object {
        val DEFAULT_CATEGORIES = listOf(
            "Food",
            "Bills",
            "Transport",
            "Shopping",
            "Entertainment",
            "Health",
            "Other"
        )
    }
}

class MoneyViewModelFactory(private val repository: MoneyRepository) : ViewModelProvider.Factory {
    override fun <T : ViewModel> create(modelClass: Class<T>): T {
        if (modelClass.isAssignableFrom(MoneyViewModel::class.java)) {
            @Suppress("UNCHECKED_CAST")
            return MoneyViewModel(repository) as T
        }
        throw IllegalArgumentException("Unknown ViewModel class")
    }
}
