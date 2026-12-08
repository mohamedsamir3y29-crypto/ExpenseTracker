package com.example.expensetracker.ui

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ReceiptLong
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.lifecycle.viewmodel.compose.viewModel
import androidx.navigation.NavType
import androidx.navigation.compose.*
import androidx.navigation.navArgument
import com.example.expensetracker.MainViewModel
import com.example.expensetracker.data.TransactionType

private const val ADD = "add?id={id}&type={type}"

@Composable
fun ExpenseApp(vm: MainViewModel = viewModel()) {
    val nav = rememberNavController()
    val list by vm.transactions.collectAsStateWithLifecycle()
    val budget by vm.budget.collectAsStateWithLifecycle()
    val savedDark by vm.darkMode.collectAsStateWithLifecycle()
    val dark = savedDark ?: isSystemInDarkTheme()

    val route = nav.currentBackStackEntryAsState().value?.destination?.route
    val showBar = route in listOf("home", "transactions", "stats", "more")

    fun go(r: String) = nav.navigate(r) {
        popUpTo("home") { saveState = true }
        launchSingleTop = true
        restoreState = true
    }
    fun add(type: TransactionType) = nav.navigate("add?id=-1&type=${type.name}")
    fun edit(id: Long) = nav.navigate("add?id=$id&type=EXPENSE")

    Scaffold(
        bottomBar = {
            if (showBar) BottomAppBar(
                actions = {
                    NavIcon("home", Icons.Default.Home, route) { go("home") }
                    NavIcon("transactions", Icons.AutoMirrored.Filled.ReceiptLong, route) { go("transactions") }
                    NavIcon("stats", Icons.Default.BarChart, route) { go("stats") }
                    NavIcon("more", Icons.Default.MoreHoriz, route) { go("more") }
                },
                floatingActionButton = {
                    FloatingActionButton(
                        onClick = { add(TransactionType.EXPENSE) },
                        containerColor = Green, contentColor = Color.White
                    ) { Icon(Icons.Default.Add, "Add") }
                }
            )
        }
    ) { pad ->
        NavHost(nav, startDestination = "home", modifier = Modifier.padding(pad)) {
            composable("home") {
                HomeScreen(list, budget, ::add, { go("transactions") }, ::edit)
            }
            composable("transactions") { TransactionsScreen(list, ::edit) }
            composable("stats") { StatisticsScreen(list) }
            composable("more") { MoreScreen(vm, dark) }
            composable(
                ADD,
                arguments = listOf(
                    navArgument("id") { type = NavType.LongType; defaultValue = -1L },
                    navArgument("type") { type = NavType.StringType; defaultValue = "EXPENSE" }
                )
            ) { entry ->
                AddTransactionScreen(
                    vm = vm,
                    id = entry.arguments?.getLong("id") ?: -1L,
                    initialType = TransactionType.valueOf(entry.arguments?.getString("type") ?: "EXPENSE"),
                    onDone = { nav.popBackStack() }
                )
            }
        }
    }
}

@Composable
private fun NavIcon(target: String, icon: ImageVector, current: String?, onClick: () -> Unit) {
    IconButton(onClick = onClick) {
        Icon(icon, target, tint = if (current == target) Green else MaterialTheme.colorScheme.onSurfaceVariant)
    }
}
