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
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.components.ExpenseRecordCard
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
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

@Composable
fun MonthlyReportScreen(
    selectedMonthYear: Pair<Int, Int>,
    allBills: List<BillEntity>,
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings,
    buildMonthlyRows: (List<BillEntity>, List<ExpenseEntity>, Int, Int) -> List<DailySummaryRow>,
    onMonthYearChange: (Int, Int) -> Unit,
    onOpenDailyDate: (String) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val (year, month) = selectedMonthYear
    val lang = strings.lang
    var showMonthPicker by remember { mutableStateOf(false) }

    val dailyRows = remember(allBills, allExpenses, year, month) {
        buildMonthlyRows(allBills, allExpenses, year, month)
    }
    val monthExpenses = remember(allExpenses, year, month) {
        allExpenses.filter { it.expenseYear == year && it.expenseMonth == month }
    }
    val grandTotal = remember(dailyRows) { dailyRows.sumOf { it.totalAmount } }
    val totalBills = remember(dailyRows) { dailyRows.sumOf { it.billCount } }
    val handedTotal = remember(dailyRows) { dailyRows.sumOf { it.handedOverAmount } }
    val pendingTotal = grandTotal - handedTotal
    val totalExp = remember(monthExpenses) { monthExpenses.sumOf { it.amount } }
    val netBalance = grandTotal - totalExp

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("monthly_report_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(10.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 6.dp, vertical = 6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { val (ny, nm) = FormatUtils.shiftMonth(year, month, -1); onMonthYearChange(ny, nm) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.prevMonth, tint = NavyDeep)
                    }
                    Box {
                        TextButton(onClick = { showMonthPicker = true }) {
                            Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                            Spacer(modifier = Modifier.width(6.dp))
                            Text(FormatUtils.formatMonthYear(year, month, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        }
                        DropdownMenu(expanded = showMonthPicker, onDismissRequest = { showMonthPicker = false }) {
                            (1..12).forEach { m ->
                                DropdownMenuItem(
                                    text = { Text(FormatUtils.formatMonthYear(year, m, lang), fontWeight = if (m == month) FontWeight.Bold else FontWeight.Normal) },
                                    onClick = { onMonthYearChange(year, m); showMonthPicker = false }
                                )
                            }
                        }
                    }
                    IconButton(onClick = { val (ny, nm) = FormatUtils.shiftMonth(year, month, 1); onMonthYearChange(ny, nm) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextMonth, tint = NavyDeep)
                    }
                }
            }
        }

        // Top Summary Banner: Income, Expense, Net, Handover
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = NavyDeep) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Column {
                            Text(strings.monthlyGrandTotal, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                            Text(FormatUtils.formatTakaWord(grandTotal, lang), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                        }
                        Column(horizontalAlignment = Alignment.End) {
                            Text(strings.dashTotalExpense, style = MaterialTheme.typography.labelSmall, color = Color(0xFFFDA4AF))
                            Text(FormatUtils.formatTakaWord(totalExp, lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFFFDA4AF))
                        }
                    }
                    Row(modifier = Modifier.fillMaxWidth().background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(10.dp)).padding(horizontal = 10.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${strings.dashNetBalance}: ${FormatUtils.formatTaka(netBalance, lang)}", style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold), color = Color(0xFF6EE7B7))
                        Text("${FormatUtils.formatCount(totalBills, lang)} ${strings.billsUnit}", style = MaterialTheme.typography.labelMedium, color = Color(0xFF38BDF8))
                    }
                }
            }
        }

        // Day 1 .. Last Day Sequential List
        items(dailyRows, key = { it.dateStr }) { row ->
            val hasData = row.totalAmount > 0 || row.expenseAmount > 0
            Surface(
                modifier = Modifier.fillMaxWidth().clickable { onOpenDailyDate(row.dateStr) },
                shape = RoundedCornerShape(14.dp),
                color = if (hasData) SurfaceWhite else IceSoft.copy(alpha = 0.7f),
                border = BorderStroke(1.dp, if (hasData) CardBorder else CardBorder.copy(alpha = 0.5f))
            ) {
                Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 14.dp, vertical = 10.dp), verticalAlignment = Alignment.CenterVertically) {
                    Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(9.dp)).background(if (hasData) IceContainer else SurfaceWhite), contentAlignment = Alignment.Center) {
                        Text(FormatUtils.formatCount(row.dayOfMonth, lang), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = if (hasData) NavyDeep else TextMuted)
                    }
                    Spacer(modifier = Modifier.width(12.dp))
                    Column(modifier = Modifier.weight(1f)) {
                        Text("${FormatUtils.formatCount(row.dayOfMonth, lang)}. ${FormatUtils.formatDayMonth(row.dateStr, lang)}", style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold), color = if (hasData) NavyDeep else TextMuted)
                        Text(
                            if (row.totalAmount > 0) "${FormatUtils.formatCount(row.customerCount, lang)} ${strings.customersUnit} • ${FormatUtils.formatCount(row.billCount, lang)} ${strings.billsUnit}" else "0 ${strings.customersUnit}",
                            style = MaterialTheme.typography.labelSmall, color = TextSecondary
                        )
                    }
                    Column(horizontalAlignment = Alignment.End) {
                        Text(FormatUtils.formatTakaWord(row.totalAmount, lang), style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = if (row.totalAmount > 0) NavyDeep else TextMuted)
                        if (row.expenseAmount > 0) {
                            Text("${strings.navExpense}: ${FormatUtils.formatTaka(row.expenseAmount, lang)}", style = MaterialTheme.typography.labelSmall, color = WarningRose)
                        }
                    }
                }
            }
        }

        // Monthly Handover & Net Closing Summary Card
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = IceContainer, border = BorderStroke(1.2.dp, NavyDeep.copy(alpha = 0.25f))) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(5.dp)) {
                    SummaryRowLine(strings.monthlyGrandTotal, FormatUtils.formatTakaWord(grandTotal, lang), NavyDeep)
                    SummaryRowLine(strings.dailyHandedAmount, FormatUtils.formatTaka(handedTotal, lang), SuccessGreen)
                    SummaryRowLine(strings.dailyPendingAmount, FormatUtils.formatTaka(pendingTotal, lang), PendingAmber)
                    SummaryRowLine(strings.dashMonthExpense, FormatUtils.formatTaka(totalExp, lang), WarningRose)
                    SummaryRowLine(strings.dashNetBalance, FormatUtils.formatTakaWord(netBalance, lang), NavyDeep)
                }
            }
        }

        // Detailed Monthly Expenses List
        if (monthExpenses.isNotEmpty()) {
            item { Text("${strings.menuMonthlyExpense} (${FormatUtils.formatCount(monthExpenses.size, lang)})", style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WarningRose) }
            items(monthExpenses, key = { "me_${it.id}" }) { exp ->
                ExpenseRecordCard(exp, strings, { onEditExpense(exp) }, { onDeleteExpense(exp) })
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SummaryRowLine(label: String, value: String, color: Color) {
    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
        Text(label, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = color)
        Text(value, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Bold), color = color)
    }
}
