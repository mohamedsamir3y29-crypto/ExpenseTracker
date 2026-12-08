package com.example.expensetracker.ui

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.ArrowDownward
import androidx.compose.material.icons.filled.ArrowUpward
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.Transaction
import com.example.expensetracker.data.TransactionType
import java.time.Instant
import java.time.YearMonth
import java.time.ZoneId

@Composable
fun HomeScreen(
    list: List<Transaction>,
    budget: Double,
    onAdd: (TransactionType) -> Unit,
    onSeeAll: () -> Unit,
    onOpen: (Long) -> Unit
) {
    val income = list.filter { it.type == TransactionType.INCOME }.sumOf { it.amount }
    val expense = list.filter { it.type == TransactionType.EXPENSE }.sumOf { it.amount }
    val thisMonth = YearMonth.now()
    val spentThisMonth = list.filter {
        it.type == TransactionType.EXPENSE &&
            YearMonth.from(Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).toLocalDate()) == thisMonth
    }.sumOf { it.amount }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp)) {
        item {
            Text("Hello 👋", fontSize = 22.sp, fontWeight = FontWeight.Bold)
            Text("Welcome back!", style = MaterialTheme.typography.bodyMedium)
            Spacer(Modifier.height(16.dp))
            Card(
                colors = CardDefaults.cardColors(containerColor = MaterialTheme.colorScheme.primaryContainer),
                shape = RoundedCornerShape(16.dp),
                modifier = Modifier.fillMaxWidth()
            ) {
                Column(Modifier.padding(16.dp)) {
                    Text("Current Balance")
                    Text((income - expense).egp(), fontSize = 28.sp, fontWeight = FontWeight.Bold)
                    Spacer(Modifier.height(12.dp))
                    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text("Income", style = MaterialTheme.typography.bodySmall)
                            Text(income.egp(), color = Green, fontWeight = FontWeight.SemiBold)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text("Expense", style = MaterialTheme.typography.bodySmall)
                            Text(expense.egp(), color = Red, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
            }
            if (budget > 0) {
                Spacer(Modifier.height(12.dp))
                BudgetCard(spentThisMonth, budget)
            }
            Spacer(Modifier.height(20.dp))
            Text("Quick Actions", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(10.dp))
            Row(horizontalArrangement = Arrangement.spacedBy(12.dp)) {
                QuickAction("Add Income", Icons.Default.ArrowDownward, Green, Modifier.weight(1f)) {
                    onAdd(TransactionType.INCOME)
                }
                QuickAction("Add Expense", Icons.Default.ArrowUpward, Red, Modifier.weight(1f)) {
                    onAdd(TransactionType.EXPENSE)
                }
            }
            Spacer(Modifier.height(20.dp))
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Recent Transactions", fontWeight = FontWeight.SemiBold)
                Text("See All", color = Green, modifier = Modifier.clickableNoRipple(onSeeAll))
            }
        }
        if (list.isEmpty()) {
            item { Text("No transactions yet", Modifier.padding(top = 24.dp)) }
        }
        items(list.take(4), key = { it.id }) { TransactionRow(it) { onOpen(it.id) } }
    }
}

@Composable
private fun BudgetCard(spent: Double, budget: Double) {
    val over = spent > budget
    val color = if (over) Red else Green
    OutlinedCard(Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp)) {
        Column(Modifier.padding(16.dp)) {
            Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                Text("Monthly Budget", fontWeight = FontWeight.SemiBold)
                Text("${spent.egp()} / ${budget.egp()}", style = MaterialTheme.typography.bodySmall)
            }
            Spacer(Modifier.height(10.dp))
            LinearProgressIndicator(
                progress = { (spent / budget).coerceIn(0.0, 1.0).toFloat() },
                color = color,
                modifier = Modifier.fillMaxWidth().height(8.dp)
            )
            Spacer(Modifier.height(8.dp))
            Text(
                if (over) "You are over budget by ${(spent - budget).egp()}"
                else "${(budget - spent).egp()} left this month",
                color = color, style = MaterialTheme.typography.bodySmall
            )
        }
    }
}

@Composable
private fun QuickAction(
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    tint: androidx.compose.ui.graphics.Color,
    modifier: Modifier,
    onClick: () -> Unit
) {
    OutlinedCard(onClick = onClick, modifier = modifier, border = BorderStroke(1.dp, tint.copy(alpha = .3f))) {
        Column(Modifier.fillMaxWidth().padding(16.dp), horizontalAlignment = Alignment.CenterHorizontally) {
            Icon(icon, null, tint = tint)
            Spacer(Modifier.height(6.dp))
            Text(label, style = MaterialTheme.typography.bodyMedium)
        }
    }
}
