package com.example.expensetracker.ui

import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.*
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.expensetracker.data.Transaction
import com.example.expensetracker.data.TransactionType
import com.example.expensetracker.data.title
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

private val rowFmt = DateTimeFormatter.ofPattern("MMM d, hh:mm a", Locale.ENGLISH)

@Composable
fun TransactionRow(t: Transaction, onClick: () -> Unit) {
    val isIncome = t.type == TransactionType.INCOME
    val color = if (isIncome) Green else Red
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 10.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Box(
            Modifier.size(40.dp).clip(RoundedCornerShape(10.dp)).background(color.copy(alpha = .12f)),
            contentAlignment = Alignment.Center
        ) { Icon(t.category.icon, null, tint = color) }
        Spacer(Modifier.width(12.dp))
        Column(Modifier.weight(1f)) {
            Text(t.title(), fontWeight = FontWeight.Medium)
            Text(
                Instant.ofEpochMilli(t.date).atZone(ZoneId.systemDefault()).format(rowFmt),
                style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant
            )
        }
        Text(
            (if (isIncome) "+" else "-") + t.amount.egp(),
            color = color, fontWeight = FontWeight.SemiBold
        )
    }
}
