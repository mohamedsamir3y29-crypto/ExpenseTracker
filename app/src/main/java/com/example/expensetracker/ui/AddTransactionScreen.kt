package com.example.expensetracker.ui

import androidx.compose.foundation.layout.*
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.filled.ArrowBack
import androidx.compose.material.icons.filled.CalendarMonth
import androidx.compose.material.icons.filled.Delete
import androidx.compose.material3.*
import androidx.compose.runtime.*
import androidx.compose.ui.Modifier
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.expensetracker.MainViewModel
import com.example.expensetracker.data.Category
import com.example.expensetracker.data.Transaction
import com.example.expensetracker.data.TransactionType
import java.time.*
import java.time.format.DateTimeFormatter
import java.util.Locale

private val dateFmt = DateTimeFormatter.ofPattern("MMM d, yyyy", Locale.ENGLISH)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun AddTransactionScreen(
    vm: MainViewModel,
    id: Long,
    initialType: TransactionType,
    onDone: () -> Unit
) {
    val zone = ZoneId.systemDefault()
    var existing by remember { mutableStateOf<Transaction?>(null) }
    var type by remember { mutableStateOf(initialType) }
    var amount by remember { mutableStateOf("") }
    var category by remember { mutableStateOf<Category?>(null) }
    var dateMillis by remember { mutableLongStateOf(System.currentTimeMillis()) }
    var note by remember { mutableStateOf("") }
    var menuOpen by remember { mutableStateOf(false) }
    var showPicker by remember { mutableStateOf(false) }

    LaunchedEffect(id) {
        if (id != -1L) vm.get(id)?.let {
            existing = it; type = it.type; amount = it.amount.toString().removeSuffix(".0")
            category = it.category; dateMillis = it.date; note = it.note
        }
    }

    val parsed = amount.toDoubleOrNull()
    val canSave = parsed != null && parsed > 0 && category != null
    val date = Instant.ofEpochMilli(dateMillis).atZone(zone).toLocalDate()

    Scaffold(
        topBar = {
            TopAppBar(
                title = { Text(if (existing != null) "Edit Transaction" else "Add Transaction") },
                navigationIcon = { IconButton(onClick = onDone) { Icon(Icons.AutoMirrored.Filled.ArrowBack, null) } },
                actions = {
                    existing?.let { e ->
                        IconButton(onClick = { vm.delete(e); onDone() }) { Icon(Icons.Default.Delete, null, tint = Red) }
                    }
                }
            )
        }
    ) { pad ->
        Column(
            Modifier.padding(pad).padding(horizontal = 20.dp).verticalScroll(rememberScrollState()),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            val types = TransactionType.entries
            SingleChoiceSegmentedButtonRow(Modifier.fillMaxWidth()) {
                types.forEachIndexed { i, t ->
                    SegmentedButton(
                        selected = type == t,
                        onClick = {
                            type = t
                            if (category !in Category.forType(t)) category = null
                        },
                        shape = SegmentedButtonDefaults.itemShape(i, types.size)
                    ) { Text(if (t == TransactionType.EXPENSE) "Expense" else "Income") }
                }
            }

            OutlinedTextField(
                value = amount,
                onValueChange = { v -> if (v.matches(Regex("""\d*\.?\d{0,2}"""))) amount = v },
                label = { Text("Amount") },
                suffix = { Text("EGP") },
                singleLine = true,
                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Decimal),
                modifier = Modifier.fillMaxWidth()
            )

            ExposedDropdownMenuBox(expanded = menuOpen, onExpandedChange = { menuOpen = it }) {
                OutlinedTextField(
                    value = category?.label ?: "",
                    onValueChange = {}, readOnly = true,
                    label = { Text("Category") }, placeholder = { Text("Select category") },
                    trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(menuOpen) },
                    modifier = Modifier.menuAnchor().fillMaxWidth()
                )
                ExposedDropdownMenu(expanded = menuOpen, onDismissRequest = { menuOpen = false }) {
                    Category.forType(type).forEach { c ->
                        DropdownMenuItem(
                            text = { Text(c.label) },
                            leadingIcon = { Icon(c.icon, null) },
                            onClick = { category = c; menuOpen = false }
                        )
                    }
                }
            }

            OutlinedTextField(
                value = date.format(dateFmt), onValueChange = {}, readOnly = true,
                label = { Text("Date") },
                trailingIcon = { IconButton(onClick = { showPicker = true }) { Icon(Icons.Default.CalendarMonth, null) } },
                modifier = Modifier.fillMaxWidth()
            )

            OutlinedTextField(
                value = note, onValueChange = { note = it },
                label = { Text("Note (Optional)") }, placeholder = { Text("Add a note...") },
                minLines = 4, modifier = Modifier.fillMaxWidth()
            )

            Button(
                enabled = canSave,
                onClick = {
                    val time = LocalTime.now()
                    val millis = if (date == Instant.ofEpochMilli(dateMillis).atZone(zone).toLocalDate() && existing != null)
                        dateMillis else date.atTime(time).atZone(zone).toInstant().toEpochMilli()
                    vm.save(
                        Transaction(
                            id = existing?.id ?: 0, amount = parsed!!, type = type,
                            category = category!!, date = millis, note = note.trim()
                        )
                    )
                    onDone()
                },
                modifier = Modifier.fillMaxWidth().height(52.dp)
            ) { Text("Save Transaction") }
        }
    }

    if (showPicker) {
        val state = rememberDatePickerState(
            initialSelectedDateMillis = date.atStartOfDay(ZoneOffset.UTC).toInstant().toEpochMilli()
        )
        DatePickerDialog(
            onDismissRequest = { showPicker = false },
            confirmButton = {
                TextButton(onClick = {
                    state.selectedDateMillis?.let { utc ->
                        val picked = Instant.ofEpochMilli(utc).atZone(ZoneOffset.UTC).toLocalDate()
                        dateMillis = picked.atTime(LocalTime.now()).atZone(zone).toInstant().toEpochMilli()
                    }
                    showPicker = false
                }) { Text("OK") }
            },
            dismissButton = { TextButton(onClick = { showPicker = false }) { Text("Cancel") } }
        ) { DatePicker(state) }
    }
}
