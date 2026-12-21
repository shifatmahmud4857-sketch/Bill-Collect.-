package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.MenuAnchorType
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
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
import androidx.compose.ui.window.Dialog
import androidx.compose.ui.window.DialogProperties
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.theme.IceContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

@Composable
fun DuplicateBillAlertDialog(
    strings: UiStrings,
    customerId: String,
    monthLabel: String,
    onCancel: () -> Unit,
    onContinue: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        icon = { Icon(Icons.Outlined.WarningAmber, contentDescription = null, tint = WarningRose, modifier = Modifier.size(32.dp)) },
        title = { Text(strings.duplicateTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.duplicateMessage, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Surface(shape = RoundedCornerShape(10.dp), color = WarningContainer) {
                    Text(
                        text = "$customerId  •  $monthLabel",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = WarningRose,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 6.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onContinue,
                colors = ButtonDefaults.buttonColors(containerColor = WarningRose),
                modifier = Modifier.testTag("duplicate_continue_button")
            ) { Text(strings.continueBtn, color = Color.White, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancel, modifier = Modifier.testTag("duplicate_cancel_button")) {
                Text(strings.cancel, color = NavyDeep)
            }
        },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(22.dp)
    )
}

@Composable
fun DeleteConfirmDialog(
    strings: UiStrings,
    bill: BillEntity,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        icon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = WarningRose, modifier = Modifier.size(32.dp)) },
        title = { Text(strings.deleteTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.deleteMessage, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Surface(shape = RoundedCornerShape(10.dp), color = IceContainer) {
                    Text(
                        text = "${bill.customerId} • ${bill.customerName} • ${FormatUtils.formatTaka(bill.amount, strings.lang)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = NavyDeep,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = WarningRose),
                modifier = Modifier.testTag("confirm_delete_button")
            ) { Text(strings.confirmDelete, color = Color.White, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancel, modifier = Modifier.testTag("cancel_delete_button")) {
                Text(strings.cancel, color = NavyDeep)
            }
        },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(22.dp)
    )
}

@Composable
fun DeleteExpenseConfirmDialog(
    strings: UiStrings,
    expense: ExpenseEntity,
    onCancel: () -> Unit,
    onConfirm: () -> Unit
) {
    AlertDialog(
        onDismissRequest = onCancel,
        icon = { Icon(Icons.Outlined.DeleteOutline, contentDescription = null, tint = WarningRose, modifier = Modifier.size(32.dp)) },
        title = { Text(strings.deleteExpenseTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(strings.deleteExpenseMessage, style = MaterialTheme.typography.bodyLarge, color = TextPrimary)
                Surface(shape = RoundedCornerShape(10.dp), color = WarningContainer) {
                    Text(
                        text = "${expense.category} • ${FormatUtils.formatTaka(expense.amount, strings.lang)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                        color = WarningRose,
                        modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)
                    )
                }
            }
        },
        confirmButton = {
            Button(
                onClick = onConfirm,
                colors = ButtonDefaults.buttonColors(containerColor = WarningRose)
            ) { Text(strings.confirmDelete, color = Color.White, fontWeight = FontWeight.Bold) }
        },
        dismissButton = {
            OutlinedButton(onClick = onCancel) { Text(strings.cancel, color = NavyDeep) }
        },
        containerColor = SurfaceWhite,
        shape = RoundedCornerShape(22.dp)
    )
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditBillDialog(
    bill: BillEntity,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onSave: (
        digits: String,
        name: String,
        address: String,
        prevBillAmount: Int,
        amount: Int,
        prevPaidStatus: Boolean,
        dateIso: String,
        timeMillis: Long,
        handedOver: Boolean
    ) -> Unit
) {
    var digits by remember { mutableStateOf(FormatUtils.extractDigitsFromCustomerId(bill.customerId)) }
    var name by remember { mutableStateOf(bill.customerName) }
    var address by remember { mutableStateOf(bill.address) }
    var addressExpanded by remember { mutableStateOf(false) }

    var prevBillText by remember { mutableStateOf(if (bill.previousBillAmount > 0) bill.previousBillAmount.toString() else "") }
    var prevPaidStatus by remember { mutableStateOf(bill.previousPaymentStatus) }

    val isPreset = AppConstants.PRESET_AMOUNTS.contains(bill.amount)
    var useCustomAmount by remember { mutableStateOf(!isPreset) }
    var amountExpanded by remember { mutableStateOf(false) }
    var selectedPresetAmount by remember { mutableIntStateOf(if (isPreset) bill.amount else 500) }
    var customAmountText by remember { mutableStateOf(if (!isPreset) bill.amount.toString() else "") }

    var dateIso by remember { mutableStateOf(bill.collectionDate) }
    val (initH, initM) = remember { FormatUtils.hourMinuteFromMillis(bill.collectionTimeMillis) }
    var hour24 by remember { mutableIntStateOf(initH) }
    var minute by remember { mutableIntStateOf(initM) }
    var handedOver by remember { mutableStateOf(bill.isHandedOver) }

    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val openTimePicker = rememberShowTimePicker(hour24, minute) { h, m ->
        hour24 = h
        minute = m
    }

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = dateIso,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = { dateIso = it },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceWhite
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${strings.edit} — ${bill.customerId}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)

                OutlinedTextField(
                    value = digits,
                    onValueChange = { digits = FormatUtils.sanitizeCustomerIdDigits(it) },
                    label = { Text(strings.customerId) },
                    leadingIcon = {
                        Box(modifier = Modifier.padding(start = 6.dp).background(NavyDeep, RoundedCornerShape(6.dp)).padding(horizontal = 8.dp, vertical = 4.dp)) {
                            Text(AppConstants.CUSTOMER_ID_PREFIX, color = Color.White, fontWeight = FontWeight.Bold)
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(value = name, onValueChange = { name = it }, label = { Text(strings.customerName) }, singleLine = true, modifier = Modifier.fillMaxWidth())

                ExposedDropdownMenuBox(expanded = addressExpanded, onExpandedChange = { addressExpanded = !addressExpanded }) {
                    OutlinedTextField(
                        value = address, onValueChange = {}, readOnly = true, label = { Text(strings.address) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(addressExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = addressExpanded, onDismissRequest = { addressExpanded = false }) {
                        AppConstants.PREDEFINED_ADDRESSES.forEach { addr ->
                            DropdownMenuItem(text = { Text(addr) }, onClick = { address = addr; addressExpanded = false })
                        }
                    }
                }

                OutlinedTextField(
                    value = prevBillText,
                    onValueChange = { prevBillText = it.filter { ch -> ch.isDigit() } },
                    label = { Text(strings.formPreviousBill) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(expanded = amountExpanded, onExpandedChange = { amountExpanded = !amountExpanded }) {
                    OutlinedTextField(
                        value = if (useCustomAmount) strings.formCustomAmountOption else FormatUtils.formatTakaWord(selectedPresetAmount, strings.lang),
                        onValueChange = {}, readOnly = true, label = { Text(strings.formCurrentBill) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(amountExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = amountExpanded, onDismissRequest = { amountExpanded = false }) {
                        AppConstants.PRESET_AMOUNTS.forEach { amt ->
                            DropdownMenuItem(
                                text = { Text(FormatUtils.formatTakaWord(amt, strings.lang)) },
                                onClick = { useCustomAmount = false; selectedPresetAmount = amt; amountExpanded = false }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(strings.formCustomAmountOption, fontWeight = FontWeight.Bold, color = SkyBlue) },
                            onClick = { useCustomAmount = true; amountExpanded = false }
                        )
                    }
                }

                if (useCustomAmount) {
                    OutlinedTextField(
                        value = customAmountText,
                        onValueChange = { customAmountText = it.filter { ch -> ch.isDigit() } },
                        label = { Text(strings.formCustomAmountLabel) },
                        singleLine = true,
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                        modifier = Modifier.fillMaxWidth()
                    )
                }

                Text(strings.formPrevPayStatus, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                Row(horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(
                        selected = prevPaidStatus,
                        onClick = { prevPaidStatus = true },
                        label = { Text(strings.yesLabel, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SuccessGreen, selectedLabelColor = Color.White)
                    )
                    FilterChip(
                        selected = !prevPaidStatus,
                        onClick = { prevPaidStatus = false },
                        label = { Text(strings.noLabel, fontWeight = FontWeight.Bold) },
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PendingAmber, selectedLabelColor = Color.White)
                    )
                }

                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(FormatUtils.formatDateSlash(dateIso, strings.lang))
                    }
                    OutlinedButton(onClick = openTimePicker, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(FormatUtils.formatHourMinute(hour24, minute))
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Checkbox(
                        checked = handedOver,
                        onCheckedChange = { handedOver = it },
                        colors = CheckboxDefaults.colors(checkedColor = SuccessGreen, uncheckedColor = PendingAmber)
                    )
                    Text(if (handedOver) strings.handedOver else strings.pendingHandover, style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                }

                errorMsg?.let { Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall) }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalAmt = if (useCustomAmount) customAmountText.toIntOrNull() ?: 0 else selectedPresetAmount
                            when {
                                digits.isBlank() -> errorMsg = strings.validationIdRequired
                                name.isBlank() -> errorMsg = strings.validationNameRequired
                                address.isBlank() -> errorMsg = strings.validationAddressRequired
                                finalAmt <= 0 -> errorMsg = strings.validationAmountInvalid
                                else -> onSave(
                                    digits, name, address,
                                    prevBillText.toIntOrNull() ?: 0,
                                    finalAmt,
                                    prevPaidStatus,
                                    dateIso,
                                    FormatUtils.combineDateAndTimeMillis(dateIso, hour24, minute),
                                    handedOver
                                )
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                    ) { Text(strings.save, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun EditExpenseDialog(
    expense: ExpenseEntity,
    categories: List<String>,
    strings: UiStrings,
    onDismiss: () -> Unit,
    onSave: (category: String, description: String, amount: Int, dateIso: String, timeMillis: Long, note: String) -> Unit
) {
    var category by remember { mutableStateOf(expense.category) }
    var catExpanded by remember { mutableStateOf(false) }
    var description by remember { mutableStateOf(expense.description) }
    var amountText by remember { mutableStateOf(expense.amount.toString()) }
    var note by remember { mutableStateOf(expense.note) }
    var dateIso by remember { mutableStateOf(expense.expenseDate) }
    val (initH, initM) = remember { FormatUtils.hourMinuteFromMillis(expense.expenseTimeMillis) }
    var hour24 by remember { mutableIntStateOf(initH) }
    var minute by remember { mutableIntStateOf(initM) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    val openTimePicker = rememberShowTimePicker(hour24, minute) { h, m -> hour24 = h; minute = m }

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = dateIso,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = { dateIso = it },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(onDismissRequest = onDismiss, properties = DialogProperties(usePlatformDefaultWidth = false)) {
        Surface(
            modifier = Modifier.fillMaxWidth().padding(horizontal = 16.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceWhite
        ) {
            Column(
                modifier = Modifier.verticalScroll(rememberScrollState()).padding(18.dp),
                verticalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Text("${strings.edit} — ${strings.menuExpenses}", style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)

                ExposedDropdownMenuBox(expanded = catExpanded, onExpandedChange = { catExpanded = !catExpanded }) {
                    OutlinedTextField(
                        value = category, onValueChange = {}, readOnly = true, label = { Text(strings.expCategory) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(catExpanded) },
                        modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(expanded = catExpanded, onDismissRequest = { catExpanded = false }) {
                        categories.forEach { cat ->
                            DropdownMenuItem(text = { Text(cat) }, onClick = { category = cat; catExpanded = false })
                        }
                    }
                }

                OutlinedTextField(value = description, onValueChange = { description = it }, label = { Text(strings.expDescription) }, modifier = Modifier.fillMaxWidth())
                OutlinedTextField(
                    value = amountText,
                    onValueChange = { amountText = it.filter { c -> c.isDigit() } },
                    label = { Text(strings.expAmount) },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
                Row(horizontalArrangement = Arrangement.spacedBy(8.dp), modifier = Modifier.fillMaxWidth()) {
                    OutlinedButton(onClick = { showDatePicker = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(FormatUtils.formatDateSlash(dateIso, strings.lang))
                    }
                    OutlinedButton(onClick = openTimePicker, modifier = Modifier.weight(1f), shape = RoundedCornerShape(10.dp)) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(FormatUtils.formatHourMinute(hour24, minute))
                    }
                }
                OutlinedTextField(value = note, onValueChange = { note = it }, label = { Text(strings.expNote) }, modifier = Modifier.fillMaxWidth())

                errorMsg?.let { Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall) }

                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.End) {
                    TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val amt = amountText.toIntOrNull() ?: 0
                            if (amt <= 0) errorMsg = strings.validationAmountInvalid
                            else onSave(category, description, amt, dateIso, FormatUtils.combineDateAndTimeMillis(dateIso, hour24, minute), note)
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                    ) { Text(strings.save, color = Color.White, fontWeight = FontWeight.Bold) }
                }
            }
        }
    }
}
