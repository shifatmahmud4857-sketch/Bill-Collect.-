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
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.FilterAltOff
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.DropdownMenuItem
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.ExposedDropdownMenuBox
import androidx.compose.material3.ExposedDropdownMenuDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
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
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.components.BillRecordCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SurfaceWhite
import com.example.util.FormatUtils

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun YearlyHistoryScreen(
    allBills: List<BillEntity>,
    strings: UiStrings,
    onToggleHandover: (BillEntity) -> Unit,
    onCustomerClick: (String) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    val lang = strings.lang
    var searchQuery by remember { mutableStateOf("") }
    var selectedYear by remember { mutableStateOf<Int?>(FormatUtils.currentYear()) }
    var selectedMonth by remember { mutableStateOf<Int?>(null) }
    var selectedAddress by remember { mutableStateOf<String?>(null) }
    var selectedDate by remember { mutableStateOf<String?>(null) }

    var yearExpanded by remember { mutableStateOf(false) }
    var monthExpanded by remember { mutableStateOf(false) }
    var addressExpanded by remember { mutableStateOf(false) }
    var showDatePicker by remember { mutableStateOf(false) }

    val availableYears = remember(allBills) {
        val current = FormatUtils.currentYear()
        (allBills.map { it.collectionYear } + listOf(current, current - 1)).distinct().sortedDescending()
    }

    val filtered = remember(allBills, searchQuery, selectedYear, selectedMonth, selectedAddress, selectedDate) {
        val q = searchQuery.trim()
        allBills.filter { bill ->
            val matchQuery = q.isEmpty() ||
                bill.customerId.contains(q, ignoreCase = true) ||
                bill.customerName.contains(q, ignoreCase = true)
            val matchYear = selectedYear == null || bill.collectionYear == selectedYear
            val matchMonth = selectedMonth == null || bill.collectionMonth == selectedMonth
            val matchAddress = selectedAddress == null || bill.address == selectedAddress
            val matchDate = selectedDate == null || bill.collectionDate == selectedDate
            matchQuery && matchYear && matchMonth && matchAddress && matchDate
        }
    }

    val totalAmount = remember(filtered) { filtered.sumOf { it.amount } }
    val hasAnyFilter = searchQuery.isNotBlank() || selectedMonth != null || selectedAddress != null || selectedDate != null || selectedYear != null

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = selectedDate ?: FormatUtils.todayIso(),
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = { selectedDate = it },
            onDismiss = { showDatePicker = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("yearly_history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = strings.menuYearlyHistory,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
                if (hasAnyFilter) {
                    TextButton(
                        onClick = {
                            searchQuery = ""
                            selectedYear = null
                            selectedMonth = null
                            selectedAddress = null
                            selectedDate = null
                        }
                    ) {
                        Icon(Icons.Outlined.FilterAltOff, contentDescription = null, modifier = Modifier.size(16.dp), tint = SkyBlue)
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.clearFilters, color = SkyBlue)
                    }
                }
            }
        }

        // Multi-Filter Search Panel
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(14.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    OutlinedTextField(
                        value = searchQuery,
                        onValueChange = { searchQuery = it },
                        placeholder = { Text(strings.searchHint) },
                        leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = SkyBlue) },
                        trailingIcon = {
                            if (searchQuery.isNotEmpty()) {
                                IconButton(onClick = { searchQuery = "" }) {
                                    Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                                }
                            }
                        },
                        singleLine = true,
                        shape = RoundedCornerShape(12.dp),
                        colors = OutlinedTextFieldDefaults.colors(
                            focusedBorderColor = NavyDeep,
                            unfocusedBorderColor = CardBorder
                        ),
                        modifier = Modifier
                            .fillMaxWidth()
                            .testTag("yearly_search_input")
                    )

                    // Year & Month Dropdown Row
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        ExposedDropdownMenuBox(
                            expanded = yearExpanded,
                            onExpandedChange = { yearExpanded = !yearExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedYear?.let { FormatUtils.toLocalizedDigits(it.toString(), lang) } ?: strings.filterAllYears,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(strings.year) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(yearExpanded) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = yearExpanded,
                                onDismissRequest = { yearExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.filterAllYears) },
                                    onClick = {
                                        selectedYear = null
                                        yearExpanded = false
                                    }
                                )
                                availableYears.forEach { yr ->
                                    DropdownMenuItem(
                                        text = { Text(FormatUtils.toLocalizedDigits(yr.toString(), lang)) },
                                        onClick = {
                                            selectedYear = yr
                                            yearExpanded = false
                                        }
                                    )
                                }
                            }
                        }

                        ExposedDropdownMenuBox(
                            expanded = monthExpanded,
                            onExpandedChange = { monthExpanded = !monthExpanded },
                            modifier = Modifier.weight(1f)
                        ) {
                            OutlinedTextField(
                                value = selectedMonth?.let { FormatUtils.monthName(it, lang) } ?: strings.filterAllMonths,
                                onValueChange = {},
                                readOnly = true,
                                label = { Text(strings.month) },
                                trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(monthExpanded) },
                                singleLine = true,
                                shape = RoundedCornerShape(12.dp),
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                            )
                            ExposedDropdownMenu(
                                expanded = monthExpanded,
                                onDismissRequest = { monthExpanded = false }
                            ) {
                                DropdownMenuItem(
                                    text = { Text(strings.filterAllMonths) },
                                    onClick = {
                                        selectedMonth = null
                                        monthExpanded = false
                                    }
                                )
                                (1..12).forEach { m ->
                                    DropdownMenuItem(
                                        text = { Text(FormatUtils.monthName(m, lang)) },
                                        onClick = {
                                            selectedMonth = m
                                            monthExpanded = false
                                        }
                                    )
                                }
                            }
                        }
                    }

                    // Address Dropdown
                    ExposedDropdownMenuBox(
                        expanded = addressExpanded,
                        onExpandedChange = { addressExpanded = !addressExpanded }
                    ) {
                        OutlinedTextField(
                            value = selectedAddress ?: strings.filterAllAddresses,
                            onValueChange = {},
                            readOnly = true,
                            label = { Text(strings.address) },
                            trailingIcon = { ExposedDropdownMenuDefaults.TrailingIcon(addressExpanded) },
                            singleLine = true,
                            shape = RoundedCornerShape(12.dp),
                            modifier = Modifier
                                .fillMaxWidth()
                                .menuAnchor(MenuAnchorType.PrimaryNotEditable)
                        )
                        ExposedDropdownMenu(
                            expanded = addressExpanded,
                            onDismissRequest = { addressExpanded = false }
                        ) {
                            DropdownMenuItem(
                                text = { Text(strings.filterAllAddresses) },
                                onClick = {
                                    selectedAddress = null
                                    addressExpanded = false
                                }
                            )
                            AppConstants.PREDEFINED_ADDRESSES.forEach { addr ->
                                DropdownMenuItem(
                                    text = { Text(addr) },
                                    onClick = {
                                        selectedAddress = addr
                                        addressExpanded = false
                                    }
                                )
                            }
                        }
                    }

                    // Specific Date Picker Filter
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        OutlinedButton(
                            onClick = { showDatePicker = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Icon(Icons.Outlined.CalendarToday, contentDescription = null, modifier = Modifier.size(16.dp), tint = SkyBlue)
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = selectedDate?.let { FormatUtils.formatDateReadable(it, lang) } ?: strings.formPickDate,
                                color = NavyDeep
                            )
                        }
                        if (selectedDate != null) {
                            IconButton(onClick = { selectedDate = null }) {
                                Icon(Icons.Rounded.Close, contentDescription = strings.cancel, tint = NavyDeep)
                            }
                        }
                    }
                }
            }
        }

        // Result Summary Strip
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = NavyDeep
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 16.dp, vertical = 12.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${FormatUtils.formatCount(filtered.size, lang)} ${strings.billsUnit} • ${FormatUtils.formatCount(filtered.map { it.customerId.uppercase() }.distinct().size, lang)} ${strings.customersUnit}",
                        style = MaterialTheme.typography.labelLarge,
                        color = Color(0xFFBAE6FD)
                    )
                    Text(
                        text = FormatUtils.formatTakaWord(totalAmount, lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(message = strings.noRecords) }
        } else {
            items(filtered, key = { it.id }) { bill ->
                BillRecordCard(
                    bill = bill,
                    strings = strings,
                    onToggleHandover = { onToggleHandover(bill) },
                    onCustomerClick = { onCustomerClick(bill.customerId) },
                    onEditClick = { onEditBill(bill) },
                    onDeleteClick = { onDeleteBill(bill) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
