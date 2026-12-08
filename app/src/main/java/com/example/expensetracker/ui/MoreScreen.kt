package com.example.expensetracker.ui

import android.net.Uri
import android.widget.Toast
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.*
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.expensetracker.MainViewModel
import com.example.expensetracker.data.Transaction
import java.time.Instant
import java.time.ZoneId
import java.time.format.DateTimeFormatter

@Composable
fun MoreScreen(vm: MainViewModel, dark: Boolean) {
    val ctx = LocalContext.current
    val budget by vm.budget.collectAsStateWithLifecycle()
    val list by vm.transactions.collectAsStateWithLifecycle()

    var showBudget by remember { mutableStateOf(false) }
    var showDelete by remember { mutableStateOf(false) }
    var showAbout by remember { mutableStateOf(false) }

    val exporter = rememberLauncherForActivityResult(
        ActivityResultContracts.CreateDocument("text/csv")
    ) { uri: Uri? ->
        if (uri != null) {
            val ok = try {
                ctx.contentResolver.openOutputStream(uri)?.use { os ->
                    os.write(byteArrayOf(0xEF.toByte(), 0xBB.toByte(), 0xBF.toByte())) // UTF-8 BOM for Excel
                    os.write(toCsv(list).toByteArray(Charsets.UTF_8))
                }
                true
            } catch (e: Exception) { false }
            Toast.makeText(
                ctx, if (ok) "Exported ${list.size} transactions" else "Export failed", Toast.LENGTH_SHORT
            ).show()
        }
    }

    Column(
        Modifier.fillMaxSize().statusBarsPadding().verticalScroll(rememberScrollState()).padding(20.dp)
    ) {
        Text("More", style = MaterialTheme.typography.titleLarge, fontWeight = FontWeight.Bold)
        Spacer(Modifier.height(12.dp))

        SettingRow(Icons.Default.DarkMode, "Dark mode", if (dark) "On" else "Off",
            onClick = { vm.setDark(!dark) }) {
            Switch(checked = dark, onCheckedChange = { vm.setDark(it) })
        }
        SettingRow(Icons.Default.AccountBalanceWallet, "Monthly budget",
            if (budget > 0) budget.egp() else "Not set", onClick = { showBudget = true })
        SettingRow(Icons.Default.FileDownload, "Export to CSV",
            "Save all transactions as a file", onClick = { exporter.launch("expense_tracker.csv") })
        SettingRow(Icons.Default.DeleteForever, "Delete all data",
            "Remove every transaction", tint = Red, onClick = { showDelete = true })
        SettingRow(Icons.Default.Info, "About", "Expense Tracker v1.0", onClick = { showAbout = true })
    }

    if (showBudget) {
        var text by remember { mutableStateOf(if (budget > 0) budget.toString().removeSuffix(".0") else "") }
        AlertDialog(
            onDismissRequest = { showBudget = false },
            title = { Text("Monthly budget") },
            text = {
                OutlinedTextField(
                    value = text,
                    onValueChange = { v -> if (v.matches(Regex("""\d*\.?\d{0,2}"""))) text = v },
                    label = { Text("Amount") }, suffix = { Text("EGP") }, singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal)
                )
            },
            confirmButton = {
                TextButton(onClick = { vm.setBudget(text.toDoubleOrNull() ?: 0.0); showBudget = false }) { Text("Save") }
            },
            dismissButton = {
                TextButton(onClick = { vm.setBudget(0.0); showBudget = false }) { Text("Remove budget") }
            }
        )
    }

    if (showDelete) {
        AlertDialog(
            onDismissRequest = { showDelete = false },
            title = { Text("Delete all data?") },
            text = { Text("All ${list.size} transactions will be permanently deleted. This cannot be undone.") },
            confirmButton = {
                TextButton(onClick = { vm.deleteAll(); showDelete = false }) { Text("Delete", color = Red) }
            },
            dismissButton = { TextButton(onClick = { showDelete = false }) { Text("Cancel") } }
        )
    }

    if (showAbout) {
        AlertDialog(
            onDismissRequest = { showAbout = false },
            title = { Text("Expense Tracker") },
            text = {
                Text("Personal expense management app built with Kotlin and Jetpack Compose. " +
                    "All data is stored locally on your device.")
            },
            confirmButton = { TextButton(onClick = { showAbout = false }) { Text("OK") } }
        )
    }
}

@Composable
private fun SettingRow(
    icon: ImageVector,
    title: String,
    subtitle: String,
    tint: androidx.compose.ui.graphics.Color = MaterialTheme.colorScheme.onSurface,
    onClick: () -> Unit,
    trailing: @Composable (() -> Unit)? = null
) {
    Row(
        Modifier.fillMaxWidth().clickable(onClick = onClick).padding(vertical = 14.dp),
        verticalAlignment = Alignment.CenterVertically
    ) {
        Icon(icon, null, tint = tint)
        Spacer(Modifier.width(16.dp))
        Column(Modifier.weight(1f)) {
            Text(title, color = tint, fontWeight = FontWeight.Medium)
            Text(subtitle, style = MaterialTheme.typography.bodySmall,
                color = MaterialTheme.colorScheme.onSurfaceVariant)
        }
        trailing?.invoke()
    }
    HorizontalDivider()
}

private val csvFmt = DateTimeFormatter.ofPattern("yyyy-MM-dd HH:mm")

private fun toCsv(list: List<Transaction>): String {
    fun esc(s: String) = "\"" + s.replace("\"", "\"\"") + "\""
    val sb = StringBuilder("Date,Type,Category,Amount,Note\n")
    list.forEach { t ->
        val date = Instant.ofEpochMilli(t.date).atZone(ZoneId.systemDefault()).format(csvFmt)
        sb.append(date).append(',').append(t.type.name).append(',')
            .append(esc(t.category.label)).append(',').append(t.amount).append(',')
            .append(esc(t.note)).append('\n')
    }
    return sb.toString()
}
