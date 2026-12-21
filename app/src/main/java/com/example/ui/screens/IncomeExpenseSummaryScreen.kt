package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

private enum class SummaryPeriod { DAILY, MONTHLY, YEARLY }

@Composable
fun IncomeExpenseSummaryScreen(
    allBills: List<BillEntity>,
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings
) {
    val lang = strings.lang
    var period by remember { mutableStateOf(SummaryPeriod.MONTHLY) }
    var dateIso by remember { mutableStateOf(FormatUtils.todayIso()) }
    var monthYear by remember { mutableStateOf(Pair(FormatUtils.currentYear(), FormatUtils.currentMonth())) }
    var year by remember { mutableIntStateOf(FormatUtils.currentYear()) }

    val filteredBills = remember(allBills, period, dateIso, monthYear, year) {
        when (period) {
            SummaryPeriod.DAILY -> allBills.filter { it.collectionDate == dateIso }
            SummaryPeriod.MONTHLY -> allBills.filter { it.collectionYear == monthYear.first && it.collectionMonth == monthYear.second }
            SummaryPeriod.YEARLY -> allBills.filter { it.collectionYear == year }
        }
    }
    val filteredExpenses = remember(allExpenses, period, dateIso, monthYear, year) {
        when (period) {
            SummaryPeriod.DAILY -> allExpenses.filter { it.expenseDate == dateIso }
            SummaryPeriod.MONTHLY -> allExpenses.filter { it.expenseYear == monthYear.first && it.expenseMonth == monthYear.second }
            SummaryPeriod.YEARLY -> allExpenses.filter { it.expenseYear == year }
        }
    }

    val totalIncome = filteredBills.sumOf { it.amount }
    val totalExpense = filteredExpenses.sumOf { it.amount }
    val netRemaining = totalIncome - totalExpense
    val handedOver = filteredBills.filter { it.isHandedOver }.sumOf { it.amount }
    val pendingHandover = totalIncome - handedOver

    val periodLabel = when (period) {
        SummaryPeriod.DAILY -> FormatUtils.formatDateReadable(dateIso, lang)
        SummaryPeriod.MONTHLY -> FormatUtils.formatMonthYear(monthYear.first, monthYear.second, lang)
        SummaryPeriod.YEARLY -> FormatUtils.toLocalizedDigits(year.toString(), lang)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("income_expense_summary_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                listOf(
                    SummaryPeriod.DAILY to strings.menuDailyReport,
                    SummaryPeriod.MONTHLY to strings.menuMonthlyReport,
                    SummaryPeriod.YEARLY to strings.year
                ).forEach { (p, lbl) ->
                    FilterChip(
                        selected = period == p,
                        onClick = { period = p },
                        label = { Text(lbl, fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyDeep, selectedLabelColor = Color.White, containerColor = SurfaceWhite)
                    )
                }
            }
        }

        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = {
                        when (period) {
                            SummaryPeriod.DAILY -> dateIso = FormatUtils.shiftDateByDays(dateIso, -1)
                            SummaryPeriod.MONTHLY -> monthYear = FormatUtils.shiftMonth(monthYear.first, monthYear.second, -1)
                            SummaryPeriod.YEARLY -> year -= 1
                        }
                    }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev", tint = NavyDeep) }
                    Text(periodLabel, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    IconButton(onClick = {
                        when (period) {
                            SummaryPeriod.DAILY -> dateIso = FormatUtils.shiftDateByDays(dateIso, 1)
                            SummaryPeriod.MONTHLY -> monthYear = FormatUtils.shiftMonth(monthYear.first, monthYear.second, 1)
                            SummaryPeriod.YEARLY -> year += 1
                        }
                    }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = NavyDeep) }
                }
            }
        }

        // Main Net Balance Hero Card
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(20.dp), color = Color.Transparent) {
                Column(modifier = Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(NavyDeep, NavyMid))).padding(18.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text(strings.dashNetBalance, style = MaterialTheme.typography.labelLarge, color = Color(0xFFBAE6FD))
                    Text(
                        FormatUtils.formatTakaWord(netRemaining, lang),
                        style = MaterialTheme.typography.displaySmall.copy(fontWeight = FontWeight.Bold),
                        color = if (netRemaining >= 0) Color(0xFF6EE7B7) else Color(0xFFFDA4AF)
                    )
                    Text(
                        "${strings.dashTotalIncome} − ${strings.dashTotalExpense}",
                        style = MaterialTheme.typography.bodySmall,
                        color = Color(0xFFE2E8F0)
                    )
                }
            }
        }

        // Income vs Expense Breakdown Card
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(12.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f).background(IceSoft, RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Text(strings.dashTotalIncome, style = MaterialTheme.typography.labelSmall, color = NavyDeep)
                            Text(FormatUtils.formatTakaWord(totalIncome, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                            Text("${FormatUtils.formatCount(filteredBills.size, lang)} ${strings.billsUnit}", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                        Column(modifier = Modifier.weight(1f).background(WarningContainer, RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Text(strings.dashTotalExpense, style = MaterialTheme.typography.labelSmall, color = WarningRose)
                            Text(FormatUtils.formatTakaWord(totalExpense, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WarningRose)
                            Text("${FormatUtils.formatCount(filteredExpenses.size, lang)} entries", style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                        }
                    }

                    // Visual Bar Comparison
                    val maxVal = maxOf(totalIncome, totalExpense, 1).toFloat()
                    Canvas(modifier = Modifier.fillMaxWidth().height(90.dp)) {
                        val bw = size.width * 0.28f
                        val hInc = (totalIncome / maxVal) * (size.height - 8.dp.toPx())
                        val hExp = (totalExpense / maxVal) * (size.height - 8.dp.toPx())
                        val x1 = size.width * 0.14f
                        val x2 = size.width * 0.58f
                        drawRoundRect(NavyDeep, Offset(x1, size.height - hInc), Size(bw, hInc), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
                        drawRoundRect(WarningRose, Offset(x2, size.height - hExp), Size(bw, hExp), CornerRadius(10.dp.toPx(), 10.dp.toPx()))
                    }

                    HorizontalDivider(color = CardBorder)

                    // Handover tracked SEPARATELY so never double-counted
                    Text(strings.menuOfficeHandover, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                        Column(modifier = Modifier.weight(1f).background(SuccessContainer, RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Text(strings.dailyHandedAmount, style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                            Text(FormatUtils.formatTakaWord(handedOver, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = SuccessGreen)
                        }
                        Column(modifier = Modifier.weight(1f).background(PendingContainer, RoundedCornerShape(12.dp)).padding(12.dp)) {
                            Text(strings.dailyPendingAmount, style = MaterialTheme.typography.labelSmall, color = PendingAmber)
                            Text(FormatUtils.formatTakaWord(pendingHandover, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = PendingAmber)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
