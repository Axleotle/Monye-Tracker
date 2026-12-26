package com.apuri.moneytracker

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.setContent
import androidx.activity.enableEdgeToEdge
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.AccountBalanceWallet
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.List
import androidx.compose.material.icons.filled.ShowChart
import androidx.compose.material3.FloatingActionButton
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.collectAsState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.viewmodel.compose.viewModel
import com.apuri.moneytracker.ui.MoneyViewModel
import com.apuri.moneytracker.ui.MoneyViewModelFactory
import com.apuri.moneytracker.ui.screens.AddTransactionSheet
import com.apuri.moneytracker.ui.screens.BudgetsScreen
import com.apuri.moneytracker.ui.screens.DashboardScreen
import com.apuri.moneytracker.ui.screens.TransactionsScreen
import com.apuri.moneytracker.ui.screens.TrendsScreen
import com.apuri.moneytracker.ui.theme.MoneyTrackerTheme

private enum class NavTab(val label: String) {
    DASHBOARD("Overview"),
    TRANSACTIONS("History"),
    BUDGETS("Budgets"),
    TRENDS("Trends")
}

class MainActivity : ComponentActivity() {
    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        enableEdgeToEdge()
        val app = application as MoneyTrackerApp
        val openQuickAdd = intent?.action == "com.apuri.moneytracker.ACTION_QUICK_ADD"

        setContent {
            MoneyTrackerTheme {
                MoneyTrackerRoot(
                    factory = MoneyViewModelFactory(app.repository),
                    initialQuickAdd = openQuickAdd
                )
            }
        }
    }
}

@Composable
private fun MoneyTrackerRoot(
    factory: MoneyViewModelFactory,
    initialQuickAdd: Boolean
) {
    val viewModel: MoneyViewModel = viewModel(factory = factory)
    val state by viewModel.uiState.collectAsState()
    val context = androidx.compose.ui.platform.LocalContext.current
    var currentTab by remember { mutableStateOf(NavTab.DASHBOARD) }
    var showAddSheet by remember { mutableStateOf(initialQuickAdd) }

    Scaffold(
        floatingActionButton = {
            FloatingActionButton(onClick = { showAddSheet = true }) {
                Icon(Icons.Default.Add, contentDescription = "Add transaction")
            }
        },
        bottomBar = {
            NavigationBar {
                NavigationBarItem(
                    selected = currentTab == NavTab.DASHBOARD,
                    onClick = { currentTab = NavTab.DASHBOARD },
                    icon = { Icon(Icons.Default.Home, contentDescription = null) },
                    label = { Text(NavTab.DASHBOARD.label) }
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.TRANSACTIONS,
                    onClick = { currentTab = NavTab.TRANSACTIONS },
                    icon = { Icon(Icons.Default.List, contentDescription = null) },
                    label = { Text(NavTab.TRANSACTIONS.label) }
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.BUDGETS,
                    onClick = { currentTab = NavTab.BUDGETS },
                    icon = { Icon(Icons.Default.AccountBalanceWallet, contentDescription = null) },
                    label = { Text(NavTab.BUDGETS.label) }
                )
                NavigationBarItem(
                    selected = currentTab == NavTab.TRENDS,
                    onClick = { currentTab = NavTab.TRENDS },
                    icon = { Icon(Icons.Default.ShowChart, contentDescription = null) },
                    label = { Text(NavTab.TRENDS.label) }
                )
            }
        }
    ) { innerPadding ->
        val mod = Modifier.padding(innerPadding)
        when (currentTab) {
            NavTab.DASHBOARD -> DashboardScreen(
                state = state,
                onPreviousMonth = viewModel::previousMonth,
                onNextMonth = viewModel::nextMonth,
                onToggleOtherExpense = viewModel::toggleOtherExpensePaid,
                onAddOtherExpense = viewModel::addOtherExpense,
                onDeleteOtherExpense = viewModel::deleteOtherExpense,
                modifier = mod
            )
            NavTab.TRANSACTIONS -> TransactionsScreen(
                state = state,
                onDeleteTransaction = viewModel::deleteTransaction,
                modifier = mod
            )
            NavTab.BUDGETS -> BudgetsScreen(
                state = state,
                onSetFixedIncome = viewModel::setFixedIncome,
                onAddSalaryChange = viewModel::addSalaryChange,
                onDeleteSalaryChange = viewModel::deleteSalaryChange,
                onImportSpreadsheet = { uri ->
                    viewModel.importSpreadsheet(context.contentResolver, uri)
                },
                onSetBudget = viewModel::setBudget,
                onDeleteBudget = viewModel::deleteBudget,
                onAddRecurring = viewModel::addRecurringExpense,
                onDeleteRecurring = viewModel::deleteRecurringExpense,
                modifier = mod
            )
            NavTab.TRENDS -> TrendsScreen(
                state = state,
                modifier = mod
            )
        }
    }

    if (showAddSheet) {
        AddTransactionSheet(
            onDismiss = { showAddSheet = false },
            onSave = { title, amount, type, category, note, receiptUri, timestamp ->
                viewModel.addTransaction(title, amount, type, category, note, receiptUri, timestamp)
                showAddSheet = false
            }
        )
    }
}
