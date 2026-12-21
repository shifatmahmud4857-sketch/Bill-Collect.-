package com.example.ui.screens

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Payments
import androidx.compose.material.icons.outlined.Person
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.rounded.Save
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.material3.Icon as M3Icon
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
import androidx.compose.ui.unit.sp
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.CustomerSummary
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.components.rememberShowTimePicker
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun NewBillScreen(
    strings: UiStrings,
    existingCustomers: List<CustomerSummary>,
    lookupCustomerByDigits: suspend (String) -> BillEntity?,
    onSubmitBill: (
        digits: String,
        name: String,
        address: String,
        prevBillAmount: Int,
        amount: Int,
        prevPaymentStatus: Boolean,
        dateIso: String,
        timeMillis: Long,
        onSavedReset: () -> Unit
    ) -> Unit
) {
    var idDigits by remember { mutableStateOf("") }
    var customerName by remember { mutableStateOf("") }
    var selectedAddress by remember { mutableStateOf(AppConstants.PREDEFINED_ADDRESSES.first()) }
    var addressExpanded by remember { mutableStateOf(false) }

    var prevBillText by remember { mutableStateOf("") }
    var prevPaymentStatus by remember { mutableStateOf(true) }

    var amountExpanded by remember { mutableStateOf(false) }
    var useCustomAmount by remember { mutableStateOf(false) }
    var selectedPresetAmount by remember { mutableIntStateOf(500) }
    var customAmountText by remember { mutableStateOf("") }

    var collectionDate by remember { mutableStateOf(FormatUtils.todayIso()) }
    val (nowH, nowM) = remember { FormatUtils.currentHourMinute() }
    var hour24 by remember { mutableIntStateOf(nowH) }
    var minute by remember { mutableIntStateOf(nowM) }
    var showDatePicker by remember { mutableStateOf(false) }

    var autoFilledFromHistory by remember { mutableStateOf(false) }
    var validationError by remember { mutableStateOf<String?>(null) }

    val openTimePicker = rememberShowTimePicker(hour24, minute) { h, m -> hour24 = h; minute = m }

    LaunchedEffect(idDigits) {
        if (idDigits.isNotBlank()) {
            val found = lookupCustomerByDigits(idDigits)
            if (found != null) {
                customerName = found.customerName
                selectedAddress = found.address
                prevBillText = found.amount.toString()
                autoFilledFromHistory = true
            } else {
                autoFilledFromHistory = false
            }
        } else {
            autoFilledFromHistory = false
        }
    }

    val matchingSuggestions = remember(idDigits, existingCustomers) {
        if (idDigits.isBlank()) emptyList()
        else existingCustomers.filter { it.customerId.contains(idDigits, ignoreCase = true) }.take(4)
    }

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = collectionDate,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = { collectionDate = it },
            onDismiss = { showDatePicker = false }
        )
    }

    val nextReminderPreview = remember(collectionDate) {
        val next = FormatUtils.computeNextCollectionDate(collectionDate)
        val rem = FormatUtils.computeReminderDate(next)
        Pair(next, rem)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("new_bill_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(20.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.fillMaxWidth().padding(18.dp),
                    verticalArrangement = Arrangement.spacedBy(14.dp)
                ) {
                    Column {
                        Text(strings.formTitle, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        Text(strings.formIdHelper, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }

                    // 1. Customer ID (fixed DI-)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("1. ${strings.customerId}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        OutlinedTextField(
                            value = idDigits,
                            onValueChange = { idDigits = FormatUtils.sanitizeCustomerIdDigits(it); validationError = null },
                            placeholder = { Text(strings.formIdPlaceholder, color = TextMuted) },
                            leadingIcon = {
                                Box(modifier = Modifier.padding(start = 8.dp).background(NavyDeep, RoundedCornerShape(8.dp)).padding(horizontal = 12.dp, vertical = 8.dp)) {
                                    Text(AppConstants.CUSTOMER_ID_PREFIX, color = Color.White, fontWeight = FontWeight.Bold, fontSize = 15.sp)
                                }
                            },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder, focusedContainerColor = IceSoft, unfocusedContainerColor = SurfaceWhite),
                            shape = RoundedCornerShape(14.dp),
                            modifier = Modifier.fillMaxWidth().testTag("input_customer_id")
                        )

                        AnimatedVisibility(visible = matchingSuggestions.isNotEmpty() && !autoFilledFromHistory) {
                            Column(modifier = Modifier.fillMaxWidth().background(IceSoft, RoundedCornerShape(12.dp)).padding(6.dp)) {
                                matchingSuggestions.forEach { customer ->
                                    Row(
                                        modifier = Modifier.fillMaxWidth().clickable {
                                            idDigits = FormatUtils.extractDigitsFromCustomerId(customer.customerId)
                                            customerName = customer.customerName
                                            selectedAddress = customer.latestAddress
                                            prevBillText = customer.latestBillAmount.toString()
                                            autoFilledFromHistory = true
                                        }.padding(horizontal = 10.dp, vertical = 8.dp),
                                        verticalAlignment = Alignment.CenterVertically
                                    ) {
                                        Text(customer.customerId, fontWeight = FontWeight.Bold, color = NavyDeep, style = MaterialTheme.typography.labelLarge)
                                        Spacer(modifier = Modifier.width(8.dp))
                                        Text("${customer.customerName} • ${customer.latestAddress}", style = MaterialTheme.typography.bodySmall, color = TextSecondary, maxLines = 1)
                                    }
                                }
                            }
                        }

                        AnimatedVisibility(visible = autoFilledFromHistory) {
                            Surface(shape = RoundedCornerShape(10.dp), color = SuccessContainer) {
                                Row(modifier = Modifier.padding(horizontal = 10.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                                    Icon(Icons.Outlined.CheckCircle, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                                    Text(strings.formAutoFilled, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium), color = SuccessGreen)
                                }
                            }
                        }
                    }

                    // 2. Customer Name
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("2. ${strings.customerName}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        OutlinedTextField(
                            value = customerName,
                            onValueChange = { customerName = it; validationError = null },
                            placeholder = { Text(strings.formNamePlaceholder, color = TextMuted) },
                            leadingIcon = { Icon(Icons.Outlined.Person, contentDescription = null, tint = SkyBlue) },
                            singleLine = true,
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                            modifier = Modifier.fillMaxWidth().testTag("input_customer_name")
                        )
                    }

                    // 3. Customer Address (9 exact predefined addresses)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("3. ${strings.formSelectAddress}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        ExposedDropdownMenuBox(expanded = addressExpanded, onExpandedChange = { addressExpanded = !addressExpanded }) {
                            OutlinedTextField(
                                value = selectedAddress, onValueChange = {}, readOnly = true,
                                leadingIcon = { Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = SkyBlue) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(addressExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable).testTag("dropdown_address")
                            )
                            ExposedDropdownMenu(expanded = addressExpanded, onDismissRequest = { addressExpanded = false }) {
                                AppConstants.PREDEFINED_ADDRESSES.forEachIndexed { idx, addr ->
                                    DropdownMenuItem(
                                        text = { Text("${FormatUtils.formatCount(idx + 1, strings.lang)}. $addr", color = TextPrimary) },
                                        onClick = { selectedAddress = addr; addressExpanded = false }
                                    )
                                }
                            }
                        }
                    }

                    // 4. Previous Bill Amount
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("4. ${strings.formPreviousBill}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        OutlinedTextField(
                            value = prevBillText,
                            onValueChange = { prevBillText = it.filter { c -> c.isDigit() } },
                            placeholder = { Text("0", color = TextMuted) },
                            leadingIcon = { Icon(Icons.Outlined.Payments, contentDescription = null, tint = NavyMid) },
                            singleLine = true,
                            keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                            shape = RoundedCornerShape(14.dp),
                            colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                            modifier = Modifier.fillMaxWidth().testTag("input_previous_bill")
                        )
                    }

                    // 5. Current Bill Amount Dropdown + Custom
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("5. ${strings.formCurrentBill}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        ExposedDropdownMenuBox(expanded = amountExpanded, onExpandedChange = { amountExpanded = !amountExpanded }) {
                            OutlinedTextField(
                                value = if (useCustomAmount) strings.formCustomAmountOption else FormatUtils.formatTakaWord(selectedPresetAmount, strings.lang),
                                onValueChange = {}, readOnly = true,
                                leadingIcon = { Icon(Icons.Outlined.Payments, contentDescription = null, tint = SkyBlue) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(amountExpanded) },
                                shape = RoundedCornerShape(14.dp),
                                colors = OutlinedTextFieldDefaults.colors(focusedBorderColor = NavyDeep, unfocusedBorderColor = CardBorder),
                                modifier = Modifier.fillMaxWidth().menuAnchor(MenuAnchorType.PrimaryNotEditable).testTag("dropdown_amount")
                            )
                            ExposedDropdownMenu(expanded = amountExpanded, onDismissRequest = { amountExpanded = false }) {
                                AppConstants.PRESET_AMOUNTS.forEach { amt ->
                                    DropdownMenuItem(
                                        text = { Text(FormatUtils.formatTakaWord(amt, strings.lang), fontWeight = FontWeight.Medium) },
                                        onClick = { useCustomAmount = false; selectedPresetAmount = amt; amountExpanded = false; validationError = null }
                                    )
                                }
                                DropdownMenuItem(
                                    text = { Text(strings.formCustomAmountOption, fontWeight = FontWeight.Bold, color = SkyBlue) },
                                    onClick = { useCustomAmount = true; amountExpanded = false }
                                )
                            }
                        }
                        AnimatedVisibility(visible = useCustomAmount) {
                            OutlinedTextField(
                                value = customAmountText,
                                onValueChange = { customAmountText = it.filter { c -> c.isDigit() }; validationError = null },
                                label = { Text(strings.formCustomAmountLabel) },
                                singleLine = true,
                                keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                                shape = RoundedCornerShape(14.dp),
                                modifier = Modifier.fillMaxWidth().padding(top = 6.dp).testTag("input_custom_amount")
                            )
                        }
                    }

                    // 6. Previous Payment Status (হ্যাঁ / না)
                    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                        Text("6. ${strings.formPrevPayStatus}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        Row(horizontalArrangement = Arrangement.spacedBy(12.dp), modifier = Modifier.fillMaxWidth()) {
                            FilterChip(
                                selected = prevPaymentStatus,
                                onClick = { prevPaymentStatus = true },
                                label = { Text("✓ ${strings.yesLabel}", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f).testTag("prev_status_yes"),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SuccessGreen, selectedLabelColor = Color.White, containerColor = IceSoft)
                            )
                            FilterChip(
                                selected = !prevPaymentStatus,
                                onClick = { prevPaymentStatus = false },
                                label = { Text("✗ ${strings.noLabel}", fontWeight = FontWeight.Bold) },
                                modifier = Modifier.weight(1f).testTag("prev_status_no"),
                                colors = FilterChipDefaults.filterChipColors(selectedContainerColor = PendingAmber, selectedLabelColor = Color.White, containerColor = IceSoft)
                            )
                        }
                    }

                    // 7. Date & 8. Time
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("7. ${strings.date}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                            OutlinedButton(
                                onClick = { showDatePicker = true },
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_date_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = IceSoft, contentColor = NavyDeep)
                            ) {
                                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(FormatUtils.formatDateSlash(collectionDate, strings.lang), style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                            }
                        }
                        Column(modifier = Modifier.weight(1f), verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Text("8. ${strings.time}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                            OutlinedButton(
                                onClick = openTimePicker,
                                modifier = Modifier.fillMaxWidth().height(50.dp).testTag("pick_time_button"),
                                shape = RoundedCornerShape(12.dp),
                                border = BorderStroke(1.dp, CardBorder),
                                colors = ButtonDefaults.outlinedButtonColors(containerColor = IceSoft, contentColor = NavyDeep)
                            ) {
                                M3Icon(Icons.Outlined.Schedule, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(FormatUtils.formatHourMinute(hour24, minute), style = MaterialTheme.typography.labelLarge, color = NavyDeep)
                            }
                        }
                    }

                    // Auto-Reminder Info Strip
                    Surface(shape = RoundedCornerShape(12.dp), color = IceContainer, modifier = Modifier.fillMaxWidth()) {
                        Column(modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp)) {
                            Text(
                                text = "🔔 ${strings.dashUpcomingReminders}: ${FormatUtils.formatDateReadable(nextReminderPreview.second, strings.lang)}",
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep
                            )
                            Text(
                                text = "Next Collection: ${FormatUtils.formatDateReadable(nextReminderPreview.first, strings.lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextSecondary
                            )
                        }
                    }

                    validationError?.let {
                        Surface(shape = RoundedCornerShape(10.dp), color = Color(0xFFFFF1F2), modifier = Modifier.fillMaxWidth()) {
                            Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), modifier = Modifier.padding(horizontal = 12.dp, vertical = 8.dp))
                        }
                    }

                    Button(
                        onClick = {
                            val amount = if (useCustomAmount) customAmountText.toIntOrNull() ?: 0 else selectedPresetAmount
                            when {
                                idDigits.isBlank() -> validationError = strings.validationIdRequired
                                customerName.isBlank() -> validationError = strings.validationNameRequired
                                selectedAddress.isBlank() -> validationError = strings.validationAddressRequired
                                amount <= 0 -> validationError = strings.validationAmountInvalid
                                else -> {
                                    val timeMillis = FormatUtils.combineDateAndTimeMillis(collectionDate, hour24, minute)
                                    onSubmitBill(
                                        idDigits,
                                        customerName,
                                        selectedAddress,
                                        prevBillText.toIntOrNull() ?: 0,
                                        amount,
                                        prevPaymentStatus,
                                        collectionDate,
                                        timeMillis
                                    ) {
                                        idDigits = ""
                                        customerName = ""
                                        prevBillText = ""
                                        customAmountText = ""
                                        useCustomAmount = false
                                        selectedPresetAmount = 500
                                        prevPaymentStatus = true
                                        autoFilledFromHistory = false
                                        validationError = null
                                        val (h, m) = FormatUtils.currentHourMinute()
                                        hour24 = h; minute = m
                                    }
                                }
                            }
                        },
                        modifier = Modifier.fillMaxWidth().height(54.dp).testTag("save_bill_button"),
                        shape = RoundedCornerShape(14.dp),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                    ) {
                        Icon(Icons.Rounded.Save, contentDescription = null)
                        Spacer(modifier = Modifier.width(8.dp))
                        Text(strings.saveBillButton, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
