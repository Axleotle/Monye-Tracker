package com.apuri.moneytracker.ui.screens

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.filled.KeyboardArrowRight
import androidx.compose.material.icons.filled.Add
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.Warning
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.Card
import androidx.compose.material3.CardDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.unit.dp
import com.apuri.moneytracker.data.OtherExpenseEntity
import com.apuri.moneytracker.ui.CategorySpend
import com.apuri.moneytracker.ui.MoneyUiState
import com.apuri.moneytracker.ui.formatCurrency
import com.apuri.moneytracker.ui.formatMonth
import com.apuri.moneytracker.ui.formatPercent
import com.apuri.moneytracker.ui.theme.ExpenseRed
import com.apuri.moneytracker.ui.theme.ExpenseRedDark
import com.apuri.moneytracker.ui.theme.ProfitGreen
import com.apuri.moneytracker.ui.theme.ProfitGreenDark

@Composable
fun DashboardScreen(
    state: MoneyUiState,
    onPreviousMonth: () -> Unit,
    onNextMonth: () -> Unit,
    onToggleOtherExpense: (OtherExpenseEntity) -> Unit,
    onAddOtherExpense: (String, Double) -> Unit,
    onDeleteOtherExpense: (OtherExpenseEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val profitColor = if (isDark) ProfitGreenDark else ProfitGreen
    val expenseColor = if (isDark) ExpenseRedDark else ExpenseRed
    val netColor = if (state.netProfit >= 0) profitColor else expenseColor
    var showAddOtherDialog by remember { mutableStateOf(false) }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                IconButton(onClick = onPreviousMonth) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowLeft, contentDescription = "Previous month")
                }
                Text(
                    text = formatMonth(state.selectedMonth),
                    style = MaterialTheme.typography.titleMedium,
                    fontWeight = FontWeight.SemiBold
                )
                IconButton(onClick = onNextMonth) {
                    Icon(Icons.AutoMirrored.Filled.KeyboardArrowRight, contentDescription = "Next month")
                }
            }
        }

        item {
            Surface(
                shape = MaterialTheme.shapes.large,
                color = MaterialTheme.colorScheme.surface,
                tonalElevation = 1.dp,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(20.dp)) {
                    Text(
                        text = "Net Savings",
                        style = MaterialTheme.typography.labelLarge,
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                    Spacer(modifier = Modifier.height(6.dp))
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween,
                        verticalAlignment = Alignment.Bottom
                    ) {
                        Text(
                            text = formatCurrency(state.netProfit),
                            style = MaterialTheme.typography.headlineLarge.merge(
                                TextStyle(fontFeatureSettings = "tnum")
                            ),
                            fontWeight = FontWeight.Bold,
                            color = netColor
                        )
                        Text(
                            text = "${formatPercent(state.profitPercent)} of income",
                            style = MaterialTheme.typography.labelLarge.merge(
                                TextStyle(fontFeatureSettings = "tnum")
                            ),
                            color = netColor,
                            fontWeight = FontWeight.Medium
                        )
                    }

                    Spacer(modifier = Modifier.height(16.dp))
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.4f))
                    Spacer(modifier = Modifier.height(16.dp))

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(
                                text = "Total Earnings",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatCurrency(state.totalIncome),
                                style = MaterialTheme.typography.titleMedium.merge(
                                    TextStyle(fontFeatureSettings = "tnum")
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = profitColor
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = "Daily + Paid Other",
                                style = MaterialTheme.typography.labelMedium,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                            Spacer(modifier = Modifier.height(2.dp))
                            Text(
                                text = formatCurrency(state.totalExpenses + state.paidOtherExpensesTotal),
                                style = MaterialTheme.typography.titleMedium.merge(
                                    TextStyle(fontFeatureSettings = "tnum")
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = expenseColor
                            )
                        }
                    }
                }
            }
        }

        // 1st Half vs 2nd Half Summary
        item {
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth()) {
                        Text(
                            text = "Half-Month Summary",
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold,
                            modifier = Modifier.weight(1.3f)
                        )
                        Text(
                            text = "1st Half",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = "2nd Half",
                            style = MaterialTheme.typography.labelMedium,
                            color = MaterialTheme.colorScheme.onSurfaceVariant,
                            textAlign = TextAlign.End,
                            modifier = Modifier.weight(1f)
                        )
                    }
                    HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                    HalfSummaryRow("Expenses", state.firstHalfExpenses, state.secondHalfExpenses, expenseColor)
                    HalfSummaryRow("Earnings", state.firstHalfEarnings, state.secondHalfEarnings, profitColor)
                    HalfSummaryRow(
                        "Savings",
                        state.firstHalfSavings,
                        state.secondHalfSavings,
                        MaterialTheme.colorScheme.onSurface,
                        bold = true
                    )
                }
            }
        }

        // Other Expenses Checklist (Paid? True/False)
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Column {
                    Text(
                        text = "Other Expenses",
                        style = MaterialTheme.typography.titleMedium,
                        fontWeight = FontWeight.SemiBold
                    )
                    Text(
                        text = "Paid Total: ${formatCurrency(state.paidOtherExpensesTotal)}",
                        style = MaterialTheme.typography.bodySmall.merge(
                            TextStyle(fontFeatureSettings = "tnum")
                        ),
                        color = MaterialTheme.colorScheme.onSurfaceVariant
                    )
                }
                IconButton(onClick = { showAddOtherDialog = true }) {
                    Icon(Icons.Default.Add, contentDescription = "Add other expense")
                }
            }
        }

        if (state.otherExpenses.isEmpty()) {
            item {
                Text(
                    text = "No other expenses for ${formatMonth(state.selectedMonth)} (e.g. Rent, YT Premium, Spaylater).",
                    style = MaterialTheme.typography.bodySmall,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.otherExpenses, key = { it.id }) { item ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 6.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Checkbox(
                            checked = item.isPaid,
                            onCheckedChange = { onToggleOtherExpense(item) }
                        )
                        Text(
                            text = item.title,
                            style = MaterialTheme.typography.bodyLarge,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = formatCurrency(item.amount),
                            style = MaterialTheme.typography.bodyLarge.merge(
                                TextStyle(fontFeatureSettings = "tnum")
                            ),
                            fontWeight = FontWeight.SemiBold,
                            color = if (item.isPaid) expenseColor else MaterialTheme.colorScheme.onSurfaceVariant
                        )
                        IconButton(onClick = { onDeleteOtherExpense(item) }) {
                            Icon(
                                Icons.Default.DeleteOutline,
                                contentDescription = "Delete",
                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                    }
                }
            }
        }

        if (state.overBudgetCategories.isNotEmpty()) {
            item {
                Card(
                    colors = CardDefaults.cardColors(
                        containerColor = MaterialTheme.colorScheme.errorContainer
                    ),
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(12.dp)
                    ) {
                        Icon(
                            Icons.Default.Warning,
                            contentDescription = null,
                            tint = MaterialTheme.colorScheme.onErrorContainer
                        )
                        Column {
                            Text(
                                text = "Over Budget",
                                style = MaterialTheme.typography.labelLarge,
                                fontWeight = FontWeight.SemiBold,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                            Text(
                                text = state.overBudgetCategories.joinToString(", ") { it.category },
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onErrorContainer
                            )
                        }
                    }
                }
            }
        }

        item {
            Text(
                text = "Spending by Category",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (state.categorySpends.isEmpty()) {
            item {
                Text(
                    text = "No daily expenses recorded for ${formatMonth(state.selectedMonth)}.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        } else {
            items(state.categorySpends, key = { it.category }) { item ->
                CategorySpendRow(
                    item = item,
                    totalExpenses = state.totalExpenses,
                    expenseColor = expenseColor
                )
            }
        }
    }

    if (showAddOtherDialog) {
        AddOtherExpenseDialog(
            onDismiss = { showAddOtherDialog = false },
            onSave = { title, amt ->
                onAddOtherExpense(title, amt)
                showAddOtherDialog = false
            }
        )
    }
}

@Composable
private fun HalfSummaryRow(
    label: String,
    first: Double,
    second: Double,
    valueColor: androidx.compose.ui.graphics.Color,
    bold: Boolean = false
) {
    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
        Text(
            text = label,
            style = MaterialTheme.typography.bodyMedium,
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            modifier = Modifier.weight(1.3f)
        )
        Text(
            text = formatCurrency(first),
            style = MaterialTheme.typography.bodyMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
        Text(
            text = formatCurrency(second),
            style = MaterialTheme.typography.bodyMedium.merge(TextStyle(fontFeatureSettings = "tnum")),
            fontWeight = if (bold) FontWeight.SemiBold else FontWeight.Normal,
            color = valueColor,
            textAlign = TextAlign.End,
            modifier = Modifier.weight(1f)
        )
    }
}

@Composable
private fun AddOtherExpenseDialog(
    onDismiss: () -> Unit,
    onSave: (String, Double) -> Unit
) {
    var title by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text("Add Other Expense") },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                OutlinedTextField(
                    value = title,
                    onValueChange = { title = it },
                    label = { Text("What (e.g. Rent, YT Premium)") },
                    singleLine = true
                )
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it },
                    label = { Text("How much") },
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                    singleLine = true
                )
            }
        },
        confirmButton = {
            Button(onClick = {
                val amt = amountText.toDoubleOrNull() ?: 0.0
                if (title.isNotBlank()) onSave(title.trim(), amt)
            }) { Text("Add") }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text("Cancel") }
        }
    )
}

@Composable
private fun CategorySpendRow(
    item: CategorySpend,
    totalExpenses: Double,
    expenseColor: androidx.compose.ui.graphics.Color
) {
    val share = if (totalExpenses > 0) (item.spent / totalExpenses).toFloat().coerceIn(0f, 1f) else 0f
    val budgetRatio = if (item.budgetLimit != null && item.budgetLimit > 0) {
        (item.spent / item.budgetLimit).toFloat().coerceIn(0f, 1f)
    } else null

    Surface(
        shape = MaterialTheme.shapes.medium,
        color = MaterialTheme.colorScheme.surface,
        modifier = Modifier.fillMaxWidth()
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = item.category,
                    style = MaterialTheme.typography.bodyLarge,
                    fontWeight = FontWeight.Medium
                )
                Text(
                    text = formatCurrency(item.spent),
                    style = MaterialTheme.typography.bodyLarge.merge(
                        TextStyle(fontFeatureSettings = "tnum")
                    ),
                    fontWeight = FontWeight.SemiBold,
                    color = if (item.isOverBudget) expenseColor else MaterialTheme.colorScheme.onSurface
                )
            }
            Spacer(modifier = Modifier.height(8.dp))
            LinearProgressIndicator(
                progress = { budgetRatio ?: share },
                modifier = Modifier
                    .fillMaxWidth()
                    .height(6.dp),
                color = if (item.isOverBudget) expenseColor else MaterialTheme.colorScheme.primary,
                trackColor = MaterialTheme.colorScheme.surfaceVariant
            )
            if (item.budgetLimit != null) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(
                    text = "Budget: ${formatCurrency(item.budgetLimit)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = if (item.isOverBudget) expenseColor else MaterialTheme.colorScheme.onSurfaceVariant
                )
            }
        }
    }
}
