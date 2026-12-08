package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Close
import androidx.compose.material.icons.filled.Search
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.Transaction
import com.example.expensetracker.data.TransactionType
import com.example.expensetracker.data.title
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val monthFmt = DateTimeFormatter.ofPattern("MMMM yyyy", Locale.ENGLISH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun TransactionsScreen(list: List<Transaction>, onOpen: (Long) -> Unit) {
    var filter by remember { mutableStateOf<TransactionType?>(null) }
    var searching by remember { mutableStateOf(false) }
    var query by remember { mutableStateOf("") }

    val shown = list
        .filter { filter == null || it.type == filter }
        .filter { query.isBlank() || it.title().contains(query, true) || it.category.label.contains(query, true) }
    val grouped = shown.groupBy {
        Instant.ofEpochMilli(it.date).atZone(ZoneId.systemDefault()).format(monthFmt)
    }

    Column(Modifier.fillMaxSize().statusBarsPadding().padding(horizontal = 20.dp)) {
        Row(Modifier.fillMaxWidth().padding(vertical = 12.dp), verticalAlignment = androidx.compose.ui.Alignment.CenterVertically) {
            if (searching) {
                OutlinedTextField(
                    value = query, onValueChange = { query = it }, singleLine = true,
                    placeholder = { Text("Search...") }, modifier = Modifier.weight(1f)
                )
                IconButton(onClick = { searching = false; query = "" }) { Icon(Icons.Default.Close, null) }
            } else {
                Text("Transactions", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold,
                    modifier = Modifier.weight(1f))
                IconButton(onClick = { searching = true }) { Icon(Icons.Default.Search, null) }
            }
        }
        val options = listOf<TransactionType?>(null, TransactionType.INCOME, TransactionType.EXPENSE)
        val names = listOf("All", "Income", "Expense")
        SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
            options.forEachIndexed { i, opt ->
                SegmentedButton(
                    selected = filter == opt, onClick = { filter = opt },
                    shape = SegmentedButtonDefaults.itemShape(i, options.size)
                ) { Text(names[i]) }
            }
        }
        if (shown.isEmpty()) Text("No transactions found", Modifier.padding(top = 24.dp))
        LazyColumn(contentPadding = PaddingValues(bottom = 16.dp)) {
            grouped.forEach { (month, items) ->
                item(key = month) {
                    Text(month, fontWeight = FontWeight.SemiBold, modifier = Modifier.padding(top = 16.dp, bottom = 4.dp))
                }
                items(items, key = { it.id }) { TransactionRow(it) { onOpen(it.id) } }
            }
        }
    }
}
