package com.example.expensetracker.data

import java.time.*
import java.time.format.TextStyle
import java.util.Locale

enum class Period(val label: String) { WEEK("Week"), MONTH("Month"), YEAR("Year") }

data class ChartPoint(val label: String, val value: Double)
data class StatsResult(val points: List<ChartPoint>, val byCategory: List<Pair<Category, Double>>)

fun computeStats(all: List<Transaction>, period: Period, today: LocalDate = LocalDate.now()): StatsResult {
    val zone = ZoneId.systemDefault()
    val expenses = all.filter { it.type == TransactionType.EXPENSE }
        .map { it to Instant.ofEpochMilli(it.date).atZone(zone).toLocalDate() }

    val inRange: List<Pair<Transaction, LocalDate>>
    val points: List<ChartPoint>

    when (period) {
        Period.WEEK -> {
            val start = today.minusDays(6)
            inRange = expenses.filter { it.second in start..today }
            points = (0..6).map { start.plusDays(it.toLong()) }.map { d ->
                ChartPoint(
                    d.dayOfWeek.getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    inRange.filter { it.second == d }.sumOf { it.first.amount }
                )
            }
        }
        Period.MONTH -> {
            val ym = YearMonth.from(today)
            inRange = expenses.filter { YearMonth.from(it.second) == ym }
            val len = ym.lengthOfMonth()
            val buckets = (len + 6) / 7
            points = (0 until buckets).map { b ->
                val from = b * 7 + 1
                val to = minOf(from + 6, len)
                ChartPoint(
                    "$from-$to",
                    inRange.filter { (it.second.dayOfMonth - 1) / 7 == b }.sumOf { it.first.amount }
                )
            }
        }
        Period.YEAR -> {
            inRange = expenses.filter { it.second.year == today.year }
            points = (1..12).map { m ->
                ChartPoint(
                    Month.of(m).getDisplayName(TextStyle.SHORT, Locale.ENGLISH),
                    inRange.filter { it.second.monthValue == m }.sumOf { it.first.amount }
                )
            }
        }
    }

    val byCat = inRange.groupBy { it.first.category }
        .map { (c, l) -> c to l.sumOf { it.first.amount } }
        .sortedByDescending { it.second }

    return StatsResult(points, byCat)
}
