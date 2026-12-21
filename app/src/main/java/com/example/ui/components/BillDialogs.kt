package com.example.ui.components

import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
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
import androidx.compose.material.icons.outlined.WarningAmber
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
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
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
import com.example.ui.UiStrings
import com.example.ui.theme.IceContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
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
        icon = {
            Icon(
                imageVector = Icons.Outlined.WarningAmber,
                contentDescription = null,
                tint = WarningRose,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = strings.duplicateTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = NavyDeep
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.duplicateMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = WarningContainer
                ) {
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
            ) {
                Text(strings.continueBtn, color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.testTag("duplicate_cancel_button")
            ) {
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
        icon = {
            Icon(
                imageVector = Icons.Outlined.DeleteOutline,
                contentDescription = null,
                tint = WarningRose,
                modifier = Modifier.size(32.dp)
            )
        },
        title = {
            Text(
                text = strings.deleteTitle,
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = NavyDeep
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                Text(
                    text = strings.deleteMessage,
                    style = MaterialTheme.typography.bodyLarge,
                    color = TextPrimary
                )
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = IceContainer
                ) {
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
            ) {
                Text(strings.confirmDelete, color = Color.White, fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            OutlinedButton(
                onClick = onCancel,
                modifier = Modifier.testTag("cancel_delete_button")
            ) {
                Text(strings.cancel, color = NavyDeep)
            }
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
    onSave: (digits: String, name: String, address: String, amount: Int, date: String) -> Unit
) {
    var digits by remember { mutableStateOf(FormatUtils.extractDigitsFromCustomerId(bill.customerId)) }
    var name by remember { mutableStateOf(bill.customerName) }
    var address by remember { mutableStateOf(bill.address) }
    var addressExpanded by remember { mutableStateOf(false) }

    val isPreset = AppConstants.PRESET_AMOUNTS.contains(bill.amount)
    var useCustomAmount by remember { mutableStateOf(!isPreset) }
    var amountExpanded by remember { mutableStateOf(false) }
    var selectedPresetAmount by remember { mutableStateOf(if (isPreset) bill.amount else 500) }
    var customAmountText by remember { mutableStateOf(if (!isPreset) bill.amount.toString() else "") }

    var dateIso by remember { mutableStateOf(bill.collectionDate) }
    var showDatePicker by remember { mutableStateOf(false) }
    var errorMsg by remember { mutableStateOf<String?>(null) }

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = dateIso,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = { dateIso = it },
            onDismiss = { showDatePicker = false }
        )
    }

    Dialog(
        onDismissRequest = onDismiss,
        properties = DialogProperties(usePlatformDefaultWidth = false)
    ) {
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 18.dp),
            shape = RoundedCornerShape(22.dp),
            color = SurfaceWhite
        ) {
            Column(
                modifier = Modifier
                    .verticalScroll(rememberScrollState())
                    .padding(20.dp),
                verticalArrangement = Arrangement.spacedBy(12.dp)
            ) {
                Text(
                    text = "${strings.edit} — ${bill.customerId}",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )

                // Customer ID with locked DI- prefix
                OutlinedTextField(
                    value = digits,
                    onValueChange = { digits = FormatUtils.sanitizeCustomerIdDigits(it) },
                    label = { Text(strings.customerId) },
                    leadingIcon = {
                        Box(
                            modifier = Modifier
                                .padding(start = 6.dp)
                                .background(NavyDeep, RoundedCornerShape(6.dp))
                                .padding(horizontal = 8.dp, vertical = 4.dp)
                        ) {
                            Text(
                                text = AppConstants.CUSTOMER_ID_PREFIX,
                                color = Color.White,
                                fontWeight = FontWeight.Bold,
                                style = MaterialTheme.typography.labelLarge
                            )
                        }
                    },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )

                OutlinedTextField(
                    value = name,
                    onValueChange = { name = it },
                    label = { Text(strings.customerName) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )

                ExposedDropdownMenuBox(
                    expanded = addressExpanded,
                    onExpandedChange = { addressExpanded = !addressExpanded }
                ) {
                    OutlinedTextField(
                        value = address,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.address) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = addressExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = addressExpanded,
                        onDismissRequest = { addressExpanded = false }
                    ) {
                        AppConstants.PREDEFINED_ADDRESSES.forEach { addr ->
                            DropdownMenuItem(
                                text = { Text(addr) },
                                onClick = {
                                    address = addr
                                    addressExpanded = false
                                }
                            )
                        }
                    }
                }

                ExposedDropdownMenuBox(
                    expanded = amountExpanded,
                    onExpandedChange = { amountExpanded = !amountExpanded }
                ) {
                    val displayAmount = if (useCustomAmount) {
                        strings.formCustomAmountOption
                    } else {
                        FormatUtils.formatTakaWord(selectedPresetAmount, strings.lang)
                    }
                    OutlinedTextField(
                        value = displayAmount,
                        onValueChange = {},
                        readOnly = true,
                        label = { Text(strings.amount) },
                        trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(expanded = amountExpanded) },
                        modifier = Modifier
                            .fillMaxWidth()
                            .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                    )
                    ExposedDropdownMenu(
                        expanded = amountExpanded,
                        onDismissRequest = { amountExpanded = false }
                    ) {
                        AppConstants.PRESET_AMOUNTS.forEach { amt ->
                            DropdownMenuItem(
                                text = { Text(FormatUtils.formatTakaWord(amt, strings.lang)) },
                                onClick = {
                                    useCustomAmount = false
                                    selectedPresetAmount = amt
                                    amountExpanded = false
                                }
                            )
                        }
                        DropdownMenuItem(
                            text = { Text(strings.formCustomAmountOption, fontWeight = FontWeight.SemiBold, color = SkyBlue) },
                            onClick = {
                                useCustomAmount = true
                                amountExpanded = false
                            }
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

                OutlinedButton(
                    onClick = { showDatePicker = true },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text("${strings.formCollectionDate}: ${FormatUtils.formatDateReadable(dateIso, strings.lang)}")
                }

                errorMsg?.let {
                    Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.End
                ) {
                    TextButton(onClick = onDismiss) {
                        Text(strings.cancel, color = TextSecondary)
                    }
                    Spacer(modifier = Modifier.width(8.dp))
                    Button(
                        onClick = {
                            val finalAmount = if (useCustomAmount) customAmountText.toIntOrNull() ?: 0 else selectedPresetAmount
                            when {
                                digits.isBlank() -> errorMsg = strings.validationIdRequired
                                name.isBlank() -> errorMsg = strings.validationNameRequired
                                address.isBlank() -> errorMsg = strings.validationAddressRequired
                                finalAmount <= 0 -> errorMsg = strings.validationAmountInvalid
                                else -> onSave(digits, name, address, finalAmount, dateIso)
                            }
                        },
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                    ) {
                        Text(strings.save, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }
    }
}
