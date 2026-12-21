package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.material.icons.outlined.Summarize
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.HandoverSummary
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.components.BillRecordCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils

@Composable
fun DailyReportScreen(
    selectedDate: String,
    allBills: List<BillEntity>,
    strings: UiStrings,
    computeSummary: (List<BillEntity>) -> HandoverSummary,
    onDateChange: (String) -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onCustomerClick: (String) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }

    val dailyBills = remember(allBills, selectedDate) {
        allBills.filter { it.collectionDate == selectedDate }
    }
    val summary = remember(dailyBills) { computeSummary(dailyBills) }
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
            .testTag("daily_report_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Date Selector Header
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

        // Daily Closing Report Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = Color.Transparent
            ) {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(Brush.linearGradient(listOf(NavyDeep, NavyMid)))
                        .padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(12.dp)
                ) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(Icons.Outlined.Summarize, contentDescription = null, tint = Color(0xFF38BDF8), modifier = Modifier.size(20.dp))
                        Text(
                            text = strings.dailyClosingTitle,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Column {
                            Text(strings.dailyTotalCollection, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                            Text(
                                text = FormatUtils.formatTaka(summary.totalAmount, lang),
                                style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.dailyTotalCustomers, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                            Text(
                                text = "${FormatUtils.formatCount(summary.customerCount, lang)} ${strings.customersUnit}",
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = SuccessContainer
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${strings.dailyHandedBills}: ${FormatUtils.formatCount(summary.handedOverBills, lang)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = SuccessGreen
                                )
                                Text(
                                    text = FormatUtils.formatTaka(summary.handedOverAmount, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = SuccessGreen
                                )
                            }
                        }
                        Surface(
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp),
                            color = PendingContainer
                        ) {
                            Column(modifier = Modifier.padding(10.dp)) {
                                Text(
                                    text = "${strings.dailyPendingBills}: ${FormatUtils.formatCount(summary.pendingBills, lang)}",
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = PendingAmber
                                )
                                Text(
                                    text = FormatUtils.formatTaka(summary.pendingAmount, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = PendingAmber
                                )
                            }
                        }
                    }
                }
            }
        }

        // Daily Bills List
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "${FormatUtils.formatCount(dailyBills.size, lang)} ${strings.billsUnit}",
                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
                if (selectedDate != FormatUtils.todayIso()) {
                    TextButton(onClick = { onDateChange(FormatUtils.todayIso()) }) {
                        Text(strings.today, color = SkyBlue, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        if (dailyBills.isEmpty()) {
            item {
                EmptyStateCard(
                    message = strings.noRecords,
                    hint = FormatUtils.formatDateReadable(selectedDate, lang)
                )
            }
        } else {
            items(dailyBills, key = { it.id }) { bill ->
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
