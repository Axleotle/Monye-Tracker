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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.DeleteOutline
import androidx.compose.material.icons.filled.ReceiptLong
import androidx.compose.material3.FilterChip
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apuri.moneytracker.data.TransactionEntity
import com.apuri.moneytracker.data.TransactionType
import com.apuri.moneytracker.ui.MoneyUiState
import com.apuri.moneytracker.ui.formatCurrency
import com.apuri.moneytracker.ui.formatDate
import com.apuri.moneytracker.ui.formatMonth
import com.apuri.moneytracker.ui.theme.ExpenseRed
import com.apuri.moneytracker.ui.theme.ExpenseRedDark
import com.apuri.moneytracker.ui.theme.ProfitGreen
import com.apuri.moneytracker.ui.theme.ProfitGreenDark

private enum class TxFilter { ALL, EXPENSE, INCOME }

@Composable
fun TransactionsScreen(
    state: MoneyUiState,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    var filter by remember { mutableStateOf(TxFilter.ALL) }
    val isDark = isSystemInDarkTheme()
    val profitColor = if (isDark) ProfitGreenDark else ProfitGreen
    val expenseColor = if (isDark) ExpenseRedDark else ExpenseRed

    val filtered = remember(state.monthTransactions, filter) {
        when (filter) {
            TxFilter.ALL -> state.monthTransactions
            TxFilter.EXPENSE -> state.monthTransactions.filter { it.type == TransactionType.EXPENSE }
            TxFilter.INCOME -> state.monthTransactions.filter { it.type == TransactionType.INCOME }
        }
    }

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Text(
                text = "Transactions · ${formatMonth(state.selectedMonth)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(8.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = filter == TxFilter.ALL,
                    onClick = { filter = TxFilter.ALL },
                    label = { Text("All") }
                )
                FilterChip(
                    selected = filter == TxFilter.EXPENSE,
                    onClick = { filter = TxFilter.EXPENSE },
                    label = { Text("Expenses") }
                )
                FilterChip(
                    selected = filter == TxFilter.INCOME,
                    onClick = { filter = TxFilter.INCOME },
                    label = { Text("Extra Income") }
                )
            }
        }

        if (filtered.isEmpty()) {
            item {
                Text(
                    text = "No matching transactions this month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 12.dp)
                )
            }
        } else {
            items(filtered, key = { it.id }) { tx ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Row(
                        modifier = Modifier.padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column(modifier = Modifier.weight(1f)) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(6.dp)
                            ) {
                                Text(
                                    text = tx.title,
                                    style = MaterialTheme.typography.bodyLarge,
                                    fontWeight = FontWeight.Medium
                                )
                                if (tx.receiptUri != null) {
                                    Icon(
                                        Icons.Default.ReceiptLong,
                                        contentDescription = "Receipt attached",
                                        modifier = Modifier.size(16.dp),
                                        tint = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                            }
                            Text(
                                text = "${tx.category} · ${formatDate(tx.timestamp)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = MaterialTheme.colorScheme.onSurfaceVariant
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            val prefix = if (tx.type == TransactionType.INCOME) "+" else "-"
                            val color = if (tx.type == TransactionType.INCOME) profitColor else expenseColor
                            Text(
                                text = "$prefix${formatCurrency(tx.amount)}",
                                style = MaterialTheme.typography.bodyLarge.merge(
                                    TextStyle(fontFeatureSettings = "tnum")
                                ),
                                fontWeight = FontWeight.SemiBold,
                                color = color
                            )
                            IconButton(onClick = { onDeleteTransaction(tx) }) {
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
        }
    }
}
