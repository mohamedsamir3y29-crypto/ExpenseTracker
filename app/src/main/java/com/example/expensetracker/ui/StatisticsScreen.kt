package com.example.expensetracker.ui

import androidx.compose.foundation.Canvas
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.expensetracker.data.*
import java.util.Locale

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun StatisticsScreen(list: List<Transaction>) {
    var period by remember { mutableStateOf(Period.MONTH) }
    val stats = remember(list, period) { computeStats(list, period) }

    LazyColumn(Modifier.fillMaxSize().statusBarsPadding(), contentPadding = PaddingValues(20.dp)) {
        item {
            Text("Statistics", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
            Spacer(Modifier.height(12.dp))
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                Period.entries.forEachIndexed { i, p ->
                    SegmentedButton(
                        selected = period == p, onClick = { period = p },
                        shape = SegmentedButtonDefaults.itemShape(i, Period.entries.size)
                    ) { Text(p.label) }
                }
            }
            Spacer(Modifier.height(20.dp))
            Text("Expenses Over Time", fontWeight = FontWeight.SemiBold)
            Spacer(Modifier.height(8.dp))
            LineChart(stats.points)
            Spacer(Modifier.height(20.dp))
            Text("Expense by Category", fontWeight = FontWeight.SemiBold)
            if (stats.byCategory.isEmpty()) Text("No expenses in this period", Modifier.padding(top = 12.dp))
        }
        items(stats.byCategory) { (cat, total) ->
            Row(Modifier.fillMaxWidth().padding(vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                Icon(cat.icon, null)
                Spacer(Modifier.width(12.dp))
                Text(cat.label, Modifier.weight(1f))
                Text(total.egp())
            }
            HorizontalDivider()
        }
    }
}

@Composable
private fun LineChart(points: List<ChartPoint>) {
    val max = (points.maxOfOrNull { it.value } ?: 0.0).let { if (it <= 0) 1.0 else it * 1.15 }
    val gridColor = MaterialTheme.colorScheme.outlineVariant
    val lineColor = Green
    Text(String.format(Locale.US, "%,.0f", max), fontSize = 11.sp)
    Canvas(Modifier.fillMaxWidth().height(180.dp).padding(horizontal = 8.dp, vertical = 8.dp)) {
        for (i in 0..4) {
            val y = size.height * i / 4
            drawLine(gridColor, Offset(0f, y), Offset(size.width, y))
        }
        if (points.size < 2) return@Canvas
        val stepX = size.width / (points.size - 1)
        fun pos(i: Int) = Offset(i * stepX, (size.height * (1 - points[i].value / max)).toFloat())
        val path = Path().apply {
            moveTo(pos(0).x, pos(0).y)
            for (i in 1 until points.size) lineTo(pos(i).x, pos(i).y)
        }
        drawPath(path, lineColor, style = Stroke(width = 5f, cap = StrokeCap.Round))
        points.indices.forEach { drawCircle(lineColor, 8f, pos(it)) }
    }
    Row(Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        points.forEach { Text(it.label, fontSize = 10.sp) }
    }
}
