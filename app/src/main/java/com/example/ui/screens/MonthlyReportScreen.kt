package com.example.ui.screens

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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material3.DropdownMenu
import androidx.compose.material3.DropdownMenuItem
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.DailySummaryRow
import com.example.ui.UiStrings
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils

@Composable
fun MonthlyReportScreen(
    selectedMonthYear: Pair<Int, Int>,
    allBills: List<BillEntity>,
    strings: UiStrings,
    buildMonthlyRows: (List<BillEntity>, Int, Int) -> List<DailySummaryRow>,
    onMonthYearChange: (Int, Int) -> Unit,
    onOpenDailyDate: (String) -> Unit
) {
    val (year, month) = selectedMonthYear
    val lang = strings.lang
    var showMonthPicker by remember { mutableStateOf(false) }

    val dailyRows = remember(allBills, year, month) {
        buildMonthlyRows(allBills, year, month)
    }
    val grandTotal = remember(dailyRows) { dailyRows.sumOf { it.totalAmount } }
    val totalBills = remember(dailyRows) { dailyRows.sumOf { it.billCount } }
    val handedTotal = remember(dailyRows) { dailyRows.sumOf { it.handedOverAmount } }
    val pendingTotal = grandTotal - handedTotal

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("monthly_report_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        // Month Switcher Bar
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
                    IconButton(
                        onClick = {
                            val (ny, nm) = FormatUtils.shiftMonth(year, month, -1)
                            onMonthYearChange(ny, nm)
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.prevMonth, tint = NavyDeep)
                    }
                    Box {
                        TextButton(onClick = { showMonthPicker = true }) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(
                                text = FormatUtils.formatMonthYear(year, month, lang),
                                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep
                            )
                        }
                        DropdownMenu(
                            expanded = showMonthPicker,
                            onDismissRequest = { showMonthPicker = false }
                        ) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(
                                    text = {
                                        Text(
                                            text = FormatUtils.formatMonthYear(year, m, lang),
                                            fontWeight = if (m == month) FontWeight.Bold else FontWeight.Normal,
                                            color = if (m == month) NavyDeep else TextSecondary
                                        )
                                    },
                                    onClick = {
                                        onMonthYearChange(year, m)
                                        showMonthPicker = false
                                    }
                                )
                            }
                        }
                    }
                    IconButton(
                        onClick = {
                            val (ny, nm) = FormatUtils.shiftMonth(year, month, 1)
                            onMonthYearChange(ny, nm)
                        }
                    ) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextMonth, tint = NavyDeep)
                    }
                }
            }
        }

        // Top Summary Banner
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = NavyDeep
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(16.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Column {
                        Text(strings.monthlyGrandTotal, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                        Text(
                            text = FormatUtils.formatTakaWord(grandTotal, lang),
                            style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold),
                            color = Color.White
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = "${FormatUtils.formatCount(totalBills, lang)} ${strings.billsUnit}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = Color(0xFF38BDF8)
                        )
                        Text(
                            text = "${strings.handedOverShort}: ${FormatUtils.formatTaka(handedTotal, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = Color(0xFF6EE7B7)
                        )
                    }
                }
            }
        }

        // Sequential Day 1 .. Last Day of Month List
        items(dailyRows, key = { it.dateStr }) { row ->
            val hasData = row.totalAmount > 0
            Surface(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { onOpenDailyDate(row.dateStr) },
                shape = RoundedCornerShape(14.dp),
                color = if (hasData) SurfaceWhite else IceSoft.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, if (hasData) CardBorder else CardBorder.copy(alpha = 0.5f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 12.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Box(
                        modifier = Modifier
                            .size(34.dp)
                            .clip(RoundedCornerShape(9.dp))
                            .background(if (hasData) IceContainer else SurfaceWhite),
                        contentAlignment = Alignment.Center
                    ) {
                        Text(
                            text = FormatUtils.formatCount(row.dayOfMonth, lang),
                            style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                            color = if (hasData) NavyDeep else TextMuted
                        )
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text(
                            text = "${FormatUtils.formatCount(row.dayOfMonth, lang)}. ${FormatUtils.formatDayMonth(row.dateStr, lang)}",
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                            color = if (hasData) NavyDeep else TextMuted
                        )
                        Text(
                            text = if (hasData) {
                                "${FormatUtils.formatCount(row.customerCount, lang)} ${strings.customersUnit} • ${FormatUtils.formatCount(row.billCount, lang)} ${strings.billsUnit}"
                            } else {
                                "0 ${strings.customersUnit}"
                            },
                            style = MaterialTheme.typography.labelSmall,
                            color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(
                            text = FormatUtils.formatTakaWord(row.totalAmount, lang),
                            style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                            color = if (hasData) NavyDeep else TextMuted
                        )
                        if (hasData) {
                            Text(
                                text = if (row.pendingAmount == 0) strings.handedOverShort else "${strings.pendingHandover}: ${FormatUtils.formatTaka(row.pendingAmount, lang)}",
                                style = MaterialTheme.typography.labelSmall,
                                color = if (row.pendingAmount == 0) SuccessGreen else PendingAmber
                            )
                        }
                    }
                }
            }
        }

        // Bottom Grand Total Footer Card
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = IceContainer,
                border = BorderStroke(1.2.dp, NavyDeep.copy(alpha = 0.25f))
            ) {
                Column(
                    modifier = Modifier.padding(16.dp),
                    verticalArrangement = Arrangement.spacedBy(6.dp)
                ) {
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.monthlyGrandTotal, fontWeight = FontWeight.Bold, color = NavyDeep)
                        Text(
                            FormatUtils.formatTakaWord(grandTotal, lang),
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyDeep
                        )
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.dailyHandedAmount, style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                        Text(FormatUtils.formatTaka(handedTotal, lang), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = SuccessGreen)
                    }
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.SpaceBetween
                    ) {
                        Text(strings.dailyPendingAmount, style = MaterialTheme.typography.bodySmall, color = PendingAmber)
                        Text(FormatUtils.formatTaka(pendingTotal, lang), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = PendingAmber)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
