package com.example.expensetracker.data

import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.room.Entity
import androidx.room.PrimaryKey

enum class TransactionType { INCOME, EXPENSE }

enum class Category(val label: String, val icon: ImageVector) {
    FOOD("Food & Drinks", Icons.Default.Restaurant),
    TRANSPORT("Transport", Icons.Default.DirectionsCar),
    SHOPPING("Shopping", Icons.Default.ShoppingBag),
    ENTERTAINMENT("Entertainment", Icons.Default.SportsEsports),
    HEALTH("Health", Icons.Default.LocalPharmacy),
    OTHERS("Others", Icons.Default.MoreHoriz),
    SALARY("Salary", Icons.Default.Payments),
    FREELANCE("Freelance", Icons.Default.Work);

    companion object {
        val expense = listOf(FOOD, TRANSPORT, SHOPPING, ENTERTAINMENT, HEALTH, OTHERS)
        val income = listOf(SALARY, FREELANCE, OTHERS)
        fun forType(t: TransactionType) = if (t == TransactionType.INCOME) income else expense
    }
}

@Entity(tableName = "transactions")
data class Transaction(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val amount: Double,
    val type: TransactionType,
    val category: Category,
    val date: Long,          // epoch millis
    val note: String = ""
)

fun Transaction.title() = note.ifBlank { category.label }
