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
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apuri.moneytracker.data.TransactionEntity
import com.apuri.moneytracker.data.TransactionType
import com.apuri.moneytracker.ui.MoneyUiState
import com.apuri.moneytracker.ui.formatCurrency
import com.apuri.moneytracker.ui.formatMonth
import com.apuri.moneytracker.ui.theme.ExpenseRed
import com.apuri.moneytracker.ui.theme.ExpenseRedDark
import com.apuri.moneytracker.ui.theme.ProfitGreen
import com.apuri.moneytracker.ui.theme.ProfitGreenDark
import java.time.format.DateTimeFormatter

@Composable
fun TransactionsScreen(
    state: MoneyUiState,
    onDeleteTransaction: (TransactionEntity) -> Unit,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val profitColor = if (isDark) ProfitGreenDark else ProfitGreen
    val expenseColor = if (isDark) ExpenseRedDark else ExpenseRed
    val dateFormatter = DateTimeFormatter.ofPattern("yyyy-MM-dd (EEE)")

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "Daily Log · ${formatMonth(state.selectedMonth)}",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
        }

        if (state.dailyGroups.isEmpty()) {
            item {
                Text(
                    text = "No transactions logged this month.",
                    style = MaterialTheme.typography.bodyMedium,
                    color = MaterialTheme.colorScheme.onSurfaceVariant,
                    modifier = Modifier.padding(top = 8.dp)
                )
            }
        } else {
            items(state.dailyGroups, key = { it.date.toString() }) { group ->
                Surface(
                    shape = MaterialTheme.shapes.medium,
                    color = MaterialTheme.colorScheme.surface,
                    modifier = Modifier.fillMaxWidth()
                ) {
                    Column(modifier = Modifier.padding(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = group.date.format(dateFormatter),
                                style = MaterialTheme.typography.titleSmall,
                                fontWeight = FontWeight.SemiBold
                            )
                            Column(horizontalAlignment = Alignment.End) {
                                if (group.dailyExpenseTotal > 0) {
                                    Text(
                                        text = "Total: ${formatCurrency(group.dailyExpenseTotal)}",
                                        style = MaterialTheme.typography.labelLarge.merge(
                                            TextStyle(fontFeatureSettings = "tnum")
                                        ),
                                        fontWeight = FontWeight.Bold,
                                        color = expenseColor
                                    )
                                }
                                if (group.dailyEarningsTotal > 0) {
                                    Text(
                                        text = "+${formatCurrency(group.dailyEarningsTotal)}",
                                        style = MaterialTheme.typography.labelMedium.merge(
                                            TextStyle(fontFeatureSettings = "tnum")
                                        ),
                                        fontWeight = FontWeight.SemiBold,
                                        color = profitColor
                                    )
                                }
                            }
                        }

                        Spacer(modifier = Modifier.height(8.dp))
                        HorizontalDivider(color = MaterialTheme.colorScheme.outline.copy(alpha = 0.3f))
                        Spacer(modifier = Modifier.height(6.dp))

                        group.items.forEach { tx ->
                            Row(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .padding(vertical = 4.dp),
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
                                            style = MaterialTheme.typography.bodyMedium,
                                            fontWeight = FontWeight.Medium
                                        )
                                        if (tx.receiptUri != null) {
                                            Icon(
                                                Icons.Default.ReceiptLong,
                                                contentDescription = "Receipt attached",
                                                modifier = Modifier.size(14.dp),
                                                tint = MaterialTheme.colorScheme.onSurfaceVariant
                                            )
                                        }
                                    }
                                    Text(
                                        text = tx.category,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = MaterialTheme.colorScheme.onSurfaceVariant
                                    )
                                }
                                Row(verticalAlignment = Alignment.CenterVertically) {
                                    val prefix = if (tx.type == TransactionType.INCOME) "+" else ""
                                    val color = if (tx.type == TransactionType.INCOME) profitColor else MaterialTheme.colorScheme.onSurface
                                    Text(
                                        text = "$prefix${formatCurrency(tx.amount)}",
                                        style = MaterialTheme.typography.bodyMedium.merge(
                                            TextStyle(fontFeatureSettings = "tnum")
                                        ),
                                        fontWeight = FontWeight.Medium,
                                        color = color
                                    )
                                    IconButton(
                                        onClick = { onDeleteTransaction(tx) },
                                        modifier = Modifier.size(32.dp)
                                    ) {
                                        Icon(
                                            Icons.Default.DeleteOutline,
                                            contentDescription = "Delete",
                                            modifier = Modifier.size(18.dp),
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
    }
}
