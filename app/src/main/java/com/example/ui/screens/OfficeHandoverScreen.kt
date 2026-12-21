package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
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
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.DoneAll
import androidx.compose.material.icons.outlined.RemoveDone
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.HandoverSummary
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils

@Composable
fun OfficeHandoverScreen(
    selectedDate: String,
    allBills: List<BillEntity>,
    strings: UiStrings,
    computeSummary: (List<BillEntity>) -> HandoverSummary,
    onDateChange: (String) -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onSetAllHandoverForDate: (String, Boolean) -> Unit,
    onCustomerClick: (String) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val dayBills = remember(allBills, selectedDate) {
        allBills.filter { it.collectionDate == selectedDate }
            .sortedBy { it.customerId }
    }
    val summary = remember(dayBills) { computeSummary(dayBills) }
    val lang = strings.lang

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = selectedDate,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = onDateChange,
            onDismiss = { showDatePicker = false }
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("office_handover_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date Selector
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 6.dp, vertical = 6.dp),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    IconButton(onClick = { onDateChange(FormatUtils.shiftDateByDays(selectedDate, -1)) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous Day", tint = NavyDeep)
                    }
                    TextButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(
                            text = FormatUtils.formatDateReadable(selectedDate, lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyDeep
                        )
                    }
                    IconButton(onClick = { onDateChange(FormatUtils.shiftDateByDays(selectedDate, 1)) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next Day", tint = NavyDeep)
                    }
                }
            }
        }

        // Office Handover Summary Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    Text(
                        text = strings.handoverSummary,
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        SummaryMiniBox(
                            label = strings.dailyTotalCollection,
                            count = "${FormatUtils.formatCount(summary.totalBills, lang)} ${strings.billsUnit}",
                            amount = FormatUtils.formatTaka(summary.totalAmount, lang),
                            bg = IceSoft,
                            fg = NavyDeep,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniBox(
                            label = strings.dailyHandedBills,
                            count = "${FormatUtils.formatCount(summary.handedOverBills, lang)} ${strings.billsUnit}",
                            amount = FormatUtils.formatTaka(summary.handedOverAmount, lang),
                            bg = SuccessContainer,
                            fg = SuccessGreen,
                            modifier = Modifier.weight(1f)
                        )
                        SummaryMiniBox(
                            label = strings.dailyPendingBills,
                            count = "${FormatUtils.formatCount(summary.pendingBills, lang)} ${strings.billsUnit}",
                            amount = FormatUtils.formatTaka(summary.pendingAmount, lang),
                            bg = PendingContainer,
                            fg = PendingAmber,
                            modifier = Modifier.weight(1f)
                        )
                    }

                    if (dayBills.isNotEmpty()) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.spacedBy(8.dp)
                        ) {
                            OutlinedButton(
                                onClick = { onSetAllHandoverForDate(selectedDate, true) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.DoneAll, contentDescription = null, modifier = Modifier.size(16.dp), tint = SuccessGreen)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.handoverMarkAll, color = SuccessGreen, style = MaterialTheme.typography.labelMedium)
                            }
                            OutlinedButton(
                                onClick = { onSetAllHandoverForDate(selectedDate, false) },
                                modifier = Modifier.weight(1f),
                                shape = RoundedCornerShape(12.dp)
                            ) {
                                Icon(Icons.Outlined.RemoveDone, contentDescription = null, modifier = Modifier.size(16.dp), tint = PendingAmber)
                                Spacer(modifier = Modifier.width(6.dp))
                                Text(strings.handoverClearAll, color = PendingAmber, style = MaterialTheme.typography.labelMedium)
                            }
                        }
                    }
                }
            }
        }

        if (dayBills.isEmpty()) {
            item {
                EmptyStateCard(
                    message = strings.noRecords,
                    hint = FormatUtils.formatDateReadable(selectedDate, lang)
                )
            }
        } else {
            // Table Header Row: Customer ID | Name | Bill | Office
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(topStart = 16.dp, topEnd = 16.dp),
                    color = NavyDeep
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Text(
                            text = strings.colCustomerId,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.width(68.dp)
                        )
                        Text(
                            text = strings.colName,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.weight(1f)
                        )
                        Text(
                            text = strings.colBill,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White,
                            modifier = Modifier.width(68.dp)
                        )
                        Text(
                            text = strings.colHandover,
                            style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                }
            }

            items(dayBills, key = { it.id }) { bill ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onToggleHandover(bill) }
                        .testTag("handover_row_${bill.customerId}"),
                    color = if (bill.isHandedOver) SuccessContainer.copy(alpha = 0.55f) else SurfaceWhite,
                    border = BorderStroke(0.6.dp, CardBorder)
                ) {
                    Column {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(start = 14.dp, end = 6.dp, top = 8.dp, bottom = 8.dp),
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Text(
                                text = bill.customerId,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep,
                                modifier = Modifier
                                    .width(68.dp)
                                    .clickable { onCustomerClick(bill.customerId) }
                            )
                            Column(
                                modifier = Modifier
                                    .weight(1f)
                                    .padding(end = 6.dp)
                            ) {
                                Text(
                                    text = bill.customerName,
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                                Text(
                                    text = if (bill.isHandedOver) strings.handedOver else strings.pendingHandover,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Medium),
                                    color = if (bill.isHandedOver) SuccessGreen else PendingAmber,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = FormatUtils.formatTaka(bill.amount, lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep,
                                modifier = Modifier.width(68.dp)
                            )
                            Checkbox(
                                checked = bill.isHandedOver,
                                onCheckedChange = { onToggleHandover(bill) },
                                colors = CheckboxDefaults.colors(
                                    checkedColor = SuccessGreen,
                                    uncheckedColor = PendingAmber
                                ),
                                modifier = Modifier.testTag("handover_checkbox_${bill.customerId}")
                            )
                        }
                        HorizontalDivider(color = CardBorder.copy(alpha = 0.6f))
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SummaryMiniBox(
    label: String,
    count: String,
    amount: String,
    bg: Color,
    fg: Color,
    modifier: Modifier = Modifier
) {
    Column(
        modifier = modifier
            .background(bg, RoundedCornerShape(12.dp))
            .padding(horizontal = 8.dp, vertical = 10.dp),
        horizontalAlignment = Alignment.CenterHorizontally
    ) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = fg,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Spacer(modifier = Modifier.height(2.dp))
        Text(
            text = amount,
            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
            color = fg,
            maxLines = 1
        )
        Text(
            text = count,
            style = MaterialTheme.typography.labelSmall,
            color = TextSecondary,
            maxLines = 1
        )
    }
}
