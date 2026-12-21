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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.apuri.moneytracker.ui.MoneyUiState
import com.apuri.moneytracker.ui.formatCurrency
import com.apuri.moneytracker.ui.formatPercent
import com.apuri.moneytracker.ui.formatShortMonth
import com.apuri.moneytracker.ui.theme.ExpenseRed
import com.apuri.moneytracker.ui.theme.ExpenseRedDark
import com.apuri.moneytracker.ui.theme.ProfitGreen
import com.apuri.moneytracker.ui.theme.ProfitGreenDark

@Composable
fun TrendsScreen(
    state: MoneyUiState,
    modifier: Modifier = Modifier
) {
    val isDark = isSystemInDarkTheme()
    val profitColor = if (isDark) ProfitGreenDark else ProfitGreen
    val expenseColor = if (isDark) ExpenseRedDark else ExpenseRed

    LazyColumn(
        modifier = modifier.fillMaxSize(),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "6-Month Profit & Spending",
                style = MaterialTheme.typography.titleMedium,
                fontWeight = FontWeight.SemiBold
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = "Compare how much of your income you kept each month.",
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }

        items(state.monthlyTrends, key = { it.yearMonth.toString() }) { item ->
            val netColor = if (item.netProfit >= 0) profitColor else expenseColor
            Surface(
                shape = MaterialTheme.shapes.medium,
                color = MaterialTheme.colorScheme.surface,
                modifier = Modifier.fillMaxWidth()
            ) {
                Row(
                    modifier = Modifier.padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(
                            text = formatShortMonth(item.yearMonth),
                            style = MaterialTheme.typography.titleSmall,
                            fontWeight = FontWeight.SemiBold
                        )
                        Spacer(modifier = Modifier.height(4.dp))
                        Text(
                            text = "In: ${formatCurrency(item.totalIncome)} · Out: ${formatCurrency(item.totalExpenses)}",
                            style = MaterialTheme.typography.bodySmall.merge(
                                TextStyle(fontFeatureSettings = "tnum")
                            ),
                            color = MaterialTheme.colorScheme.onSurfaceVariant
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = formatCurrency(item.netProfit),
                            style = MaterialTheme.typography.titleMedium.merge(
                                TextStyle(fontFeatureSettings = "tnum")
                            ),
                            fontWeight = FontWeight.Bold,
                            color = netColor
                        )
                        Text(
                            text = "${formatPercent(item.profitPercent)} kept",
                            style = MaterialTheme.typography.labelSmall.merge(
                                TextStyle(fontFeatureSettings = "tnum")
                            ),
                            color = netColor
                        )
                    }
                }
            }
        }
    }
}
