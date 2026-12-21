package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.PaddingValues
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Add
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Category
import androidx.compose.material.icons.outlined.Description
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.unit.dp
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseRecordCard
import com.example.ui.components.rememberShowTimePicker
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun ExpenseEntryScreen(
    categories: List<String>,
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings,
    onAddCustomCategory: (String) -> Unit,
    onSaveExpense: (category: String, description: String, amount: Int, dateIso: String, timeMillis: Long, note: String) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    var selectedCategory by remember(categories) { mutableStateOf(categories.firstOrNull() ?: "অন্যান্য খরচ") }
    var catExpanded by remember { mutableStateOf(false) }
    var showAddCatDialog by remember { mutableStateOf(false) }
    var newCategoryInput by remember { mutableStateOf("") }

    var description by remember { mutableStateOf("") }
    var amountText by remember { mutableStateOf("") }
    var note by remember { mutableStateOf("") }
    var expenseDate by remember { mutableStateOf(FormatUtils.todayIso()) }
    val (nowH, nowM) = remember { FormatUtils.currentHourMinute() }
    var hour24 by remember { mutableIntStateOf(nowH) }
    var minute by remember { mutableIntStateOf(nowM) }
    var showDatePicker by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val openTimePicker = rememberShowTimePicker(hour24, minute) { h, m -> hour24 = h; minute = m }

    if (showDatePicker) {
        BillDatePickerModal(expenseDate, strings.save, strings.cancel, { expenseDate = it }) { showDatePicker = false }
    }

    if (showAddCatDialog) {
        AlertDialog(
            onDismissRequest = { showAddCatDialog = false },
            title = { Text(strings.expCustomCategory, fontWeight = FontWeight.Bold, color = NavyDeep) },
            text = {
                OutlinedTextField(
                    value = newCategoryInput,
                    onValueChange = { newCategoryInput = it },
                    label = { Text(strings.expCustomCategoryHint) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        val trimmed = newCategoryInput.trim()
                        if (trimmed.isNotEmpty()) {
                            onAddCustomCategory(trimmed)
                            selectedCategory = trimmed
                            newCategoryInput = ""
                            showAddCatDialog = false
                        }
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                ) { Text(strings.save, color = Color.White) }
            },
            dismissButton = {
                TextButton(onClick = { showAddCatDialog = false }) { Text(strings.cancel, color = TextSecondary) }
            },
            containerColor = SurfaceWhite
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("expenses_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Column(modifier = Modifier.padding(18.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.MoneyOff, contentDescription = null, tint = WarningRose, modifier = Modifier.size(24.dp))
                        Text(strings.expFormTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    }

                    // 1. Category Dropdown + Custom Category button
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }, modifier = Modifier.weight(1f)) {
                            OutlinedTextField(
                                value = selectedCategory, onValueChange = {}, readOnly = true,
                                label = { Text("1. ${strings.expCategory}") },
                                leadingIcon = { Icon(Icons.Outlined.Category, contentDescription = null, tint = WarningRose) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                                categories.forEach { cat ->
                                    DropdownMenuItem(text = { Text(cat) }, onClick = { selectedCategory = cat; catExpanded = false })
                                }
                            }
                        }
                        OutlinedButton(
                            onClick = { showAddCatDialog = true },
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier.height(54.dp)
                        ) {
                            Icon(Icons.Outlined.Add, contentDescription = strings.expCustomCategory, tint = NavyDeep)
                        }
                    }

                    // 2. Description
                    OutlinedTextField(
                        value = description, onValueChange = { description = it },
                        label = { Text("2. ${strings.expDescription}") },
                        leadingIcon = { Icon(Icons.Outlined.Description, contentDescription = null, tint = SkyBlue) },
                        singleLine = true, shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                        modifier = Modifier.fillMaxWidth().testTag("expense_description_input")
                    )

                    // 3. Amount
                    OutlinedTextField(
                        value = amountText, onValueChange = { amountText = it.filter { c -> c.isDigit() }; validationError = null },
                        label = { Text("3. ${strings.expAmount}") },
                        singleLine = true, keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                        modifier = Modifier.fillMaxWidth().testTag("expense_amount_input")
                    )

                    // 4. Date & 5. Time
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = IceSoft, contentColor = NavyDeep)
                        ) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(FormatUtils.formatDateSlash(expenseDate, strings.lang))
                        }
                        OutlinedButton(
                            onClick = openTimePicker,
                            modifier = Modifier.weight(1f).height(50.dp),
                            shape = RoundedCornerShape(12.dp),
                            colors = ButtonDefaults.outlinedButtonColors(containerColor = IceSoft, contentColor = NavyDeep)
                        ) {
                            Icon(Icons.Outlined.Schedule, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(FormatUtils.formatHourMinute(hour24, minute))
                        }
                    }

                    // 6. Optional Note
                    OutlinedTextField(
                        value = note, onValueChange = { note = it },
                        label = { Text("6. ${strings.expNote}") },
                        leadingIcon = { Icon(Icons.Outlined.Notes, contentDescription = null, tint = SkyBlue) },
                        shape = RoundedCornerShape(14.dp),
                        colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                        modifier = Modifier.fillMaxWidth()
                    )

                    validationError?.let {
                        Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold))
                    }

                    Button(
                        onClick = {
                            val amt = amountText.toIntOrNull() ?: 0
                            if (amt <= 0) {
                                validationError = strings.validationAmountInvalid
                            } else {
                                onSaveExpense(
                                    selectedCategory,
                                    description,
                                    amt,
                                    expenseDate,
                                    FormatUtils.combineDateAndTimeMillis(expenseDate, hour24, minute),
                                    note
                                )
                                description = ""
                                amountText = ""
                                note = ""
                                validationError = null
                                val (h, m) = FormatUtils.currentHourMinute()
                                hour24 = h; minute = m
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(52.dp).testTag("save_expense_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = WarningRose)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.expSaveButton, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        item {
            Text("${strings.dashRecentExpenses} (${FormatUtils.formatCount(allExpenses.size, strings.lang)})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
        }
        if (allExpenses.isEmpty()) {
            item { EmptyStateCard(strings.noRecords, icon = Icons.Outlined.MoneyOff) }
        } else {
            items(allExpenses, key = { it.id }) { exp ->
                ExpenseRecordCard(exp, strings, { onEditExpense(exp) }, { onDeleteExpense(exp) })
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
