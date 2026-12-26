package com.apuri.moneytracker.ui

import android.content.ContentResolver
import android.net.Uri
import androidx.lifecycle.ViewModel
import androidx.lifecycle.ViewModelProvider
import androidx.lifecycle.viewModelScope
import com.apuri.moneytracker.data.CategoryBudgetEntity
import com.apuri.moneytracker.data.MoneyRepository
import com.apuri.moneytracker.data.OtherExpenseEntity
import com.apuri.moneytracker.data.RecurringExpenseEntity
import com.apuri.moneytracker.data.SalaryHistoryEntity
import com.apuri.moneytracker.data.SpreadsheetImporter
import com.apuri.moneytracker.data.TransactionEntity
import com.apuri.moneytracker.data.TransactionType
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.combine
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import java.time.Instant
import java.time.LocalDate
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

data class DailyGroup(
    val date: LocalDate,
    val items: List<TransactionEntity>,
    val dailyExpenseTotal: Double,
    val dailyEarningsTotal: Double
)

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
    val firstHalfExpenses: Double = 0.0,
    val firstHalfEarnings: Double = 0.0,
    val firstHalfSavings: Double = 0.0,
    val secondHalfExpenses: Double = 0.0,
    val secondHalfEarnings: Double = 0.0,
    val secondHalfSavings: Double = 0.0,
    val otherExpenses: List<OtherExpenseEntity> = emptyList(),
    val paidOtherExpensesTotal: Double = 0.0,
    val netProfit: Double = 0.0,
    val profitPercent: Double = 0.0,
    val monthTransactions: List<TransactionEntity> = emptyList(),
    val dailyGroups: List<DailyGroup> = emptyList(),
    val categorySpends: List<CategorySpend> = emptyList(),
    val overBudgetCategories: List<CategorySpend> = emptyList(),
    val recurringExpenses: List<RecurringExpenseEntity> = emptyList(),
    val salaryHistory: List<SalaryHistoryEntity> = emptyList(),
    val importStatus: String? = null,
    val monthlyTrends: List<MonthlyTrendItem> = emptyList()
)

class MoneyViewModel(private val repository: MoneyRepository) : ViewModel() {

    private val selectedMonth = MutableStateFlow(YearMonth.now())
    private val importStatus = MutableStateFlow<String?>(null)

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
        repository.incomeConfig,
        repository.otherExpenses,
        repository.salaryHistory,
        importStatus
    ) { values ->
        val month = values[0] as YearMonth
        @Suppress("UNCHECKED_CAST")
        val transactions = values[1] as List<TransactionEntity>
        @Suppress("UNCHECKED_CAST")
        val budgets = values[2] as List<CategoryBudgetEntity>
        @Suppress("UNCHECKED_CAST")
        val recurring = values[3] as List<RecurringExpenseEntity>
        val incomeConfig = values[4] as com.apuri.moneytracker.data.MonthlyIncomeConfigEntity?
        @Suppress("UNCHECKED_CAST")
        val allOtherExpenses = values[5] as List<OtherExpenseEntity>
        @Suppress("UNCHECKED_CAST")
        val salaryHistory = values[6] as List<SalaryHistoryEntity>
        val statusMsg = values[7] as String?

        val zone = ZoneId.systemDefault()
        val monthKey = month.toString()
        val effectiveSalary = salaryHistory
            .filter { it.effectiveYearMonth <= monthKey }
            .maxByOrNull { it.effectiveYearMonth }
        val fixedIncome = effectiveSalary?.amount ?: incomeConfig?.fixedMonthlyIncome ?: 0.0
        val fixedLabel = effectiveSalary?.label ?: incomeConfig?.label ?: "Salary / Allowance"

        val monthTx = transactions.filter { tx ->
            val txMonth = YearMonth.from(Instant.ofEpochMilli(tx.timestamp).atZone(zone))
            txMonth == month
        }

        val firstHalfTx = monthTx.filter {
            Instant.ofEpochMilli(it.timestamp).atZone(zone).dayOfMonth <= 15
        }
        val secondHalfTx = monthTx.filter {
            Instant.ofEpochMilli(it.timestamp).atZone(zone).dayOfMonth > 15
        }

        val firstHalfExp = firstHalfTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val firstHalfEarn = firstHalfTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val firstHalfSav = firstHalfEarn - firstHalfExp

        val secondHalfExp = secondHalfTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val secondHalfEarn = secondHalfTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val secondHalfSav = secondHalfEarn - secondHalfExp

        val monthOtherExpenses = allOtherExpenses.filter { it.yearMonth == monthKey }
        val paidOtherTotal = monthOtherExpenses.filter { it.isPaid }.sumOf { it.amount }

        val extraIncome = monthTx.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
        val totalIncome = fixedIncome + extraIncome
        val totalExpenses = monthTx.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
        val netProfit = totalIncome - totalExpenses - paidOtherTotal
        val profitPercent = if (totalIncome > 0.0) (netProfit / totalIncome) * 100.0 else 0.0

        val dailyGroups = monthTx
            .groupBy { Instant.ofEpochMilli(it.timestamp).atZone(zone).toLocalDate() }
            .entries
            .sortedByDescending { it.key }
            .map { (date, list) ->
                DailyGroup(
                    date = date,
                    items = list,
                    dailyExpenseTotal = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount },
                    dailyEarningsTotal = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
                )
            }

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
            val ymPaidOther = allOtherExpenses.filter { it.yearMonth == ym.toString() && it.isPaid }.sumOf { it.amount }
            MonthlyTrendItem(
                yearMonth = ym,
                totalIncome = fixedIncome + ymExtra,
                totalExpenses = ymExp + ymPaidOther
            )
        }.reversed()

        MoneyUiState(
            selectedMonth = month,
            fixedIncome = fixedIncome,
            fixedIncomeLabel = fixedLabel,
            extraIncome = extraIncome,
            totalIncome = totalIncome,
            totalExpenses = totalExpenses,
            firstHalfExpenses = firstHalfExp,
            firstHalfEarnings = firstHalfEarn,
            firstHalfSavings = firstHalfSav,
            secondHalfExpenses = secondHalfExp,
            secondHalfEarnings = secondHalfEarn,
            secondHalfSavings = secondHalfSav,
            otherExpenses = monthOtherExpenses,
            paidOtherExpensesTotal = paidOtherTotal,
            netProfit = netProfit,
            profitPercent = profitPercent,
            monthTransactions = monthTx,
            dailyGroups = dailyGroups,
            categorySpends = categorySpends,
            overBudgetCategories = overBudget,
            recurringExpenses = recurring,
            salaryHistory = salaryHistory,
            importStatus = statusMsg,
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
        receiptUri: String?,
        timestamp: Long = System.currentTimeMillis()
    ) {
        viewModelScope.launch {
            repository.addTransaction(
                TransactionEntity(
                    title = title,
                    amount = amount,
                    type = type,
                    category = category,
                    timestamp = timestamp,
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

    fun addOtherExpense(title: String, amount: Double) {
        viewModelScope.launch {
            repository.addOtherExpense(
                OtherExpenseEntity(
                    yearMonth = selectedMonth.value.toString(),
                    title = title,
                    amount = amount,
                    isPaid = false
                )
            )
        }
    }

    fun toggleOtherExpensePaid(item: OtherExpenseEntity) {
        viewModelScope.launch {
            repository.updateOtherExpense(item.copy(isPaid = !item.isPaid))
        }
    }

    fun deleteOtherExpense(item: OtherExpenseEntity) {
        viewModelScope.launch {
            repository.deleteOtherExpense(item)
        }
    }

    fun addSalaryChange(effectiveYearMonth: String, amount: Double, label: String) {
        viewModelScope.launch {
            repository.addSalaryChange(effectiveYearMonth, amount, label)
        }
    }

    fun deleteSalaryChange(item: SalaryHistoryEntity) {
        viewModelScope.launch {
            repository.deleteSalaryChange(item)
        }
    }

    fun importSpreadsheet(contentResolver: ContentResolver, uri: Uri) {
        viewModelScope.launch {
            importStatus.value = "Importing..."
            try {
                val (txs, others) = withContext(Dispatchers.IO) {
                    SpreadsheetImporter.importFromUri(contentResolver, uri)
                }
                txs.forEach { repository.addTransaction(it) }
                others.forEach { repository.addOtherExpense(it) }
                importStatus.value = "Imported ${txs.size} transactions and ${others.size} other expenses"
            } catch (e: Exception) {
                importStatus.value = "Import failed: ${e.message ?: "Invalid file"}"
            }
        }
    }

    companion object {
        val DEFAULT_CATEGORIES = listOf(
            "Food",
            "Fare",
            "Bills",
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
