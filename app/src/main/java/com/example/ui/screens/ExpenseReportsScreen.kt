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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.MaterialTheme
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
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.CategoryExpenseSummary
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseRecordCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

@Composable
fun DailyExpenseScreen(
    selectedDate: String,
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings,
    onDateChange: (String) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    var showDatePicker by remember { mutableStateOf(false) }
    val dayExpenses = remember(allExpenses, selectedDate) { allExpenses.filter { it.expenseDate == selectedDate } }
    val total = remember(dayExpenses) { dayExpenses.sumOf { it.amount } }
    val lang = strings.lang

    if (showDatePicker) {
        BillDatePickerModal(selectedDate, strings.save, strings.cancel, onDateChange) { showDatePicker = false }
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("daily_expense_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { onDateChange(FormatUtils.shiftDateByDays(selectedDate, -1)) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev", tint = NavyDeep) }
                    TextButton(onClick = { showDatePicker = true }) {
                        Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = WarningRose, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(FormatUtils.formatDateReadable(selectedDate, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    }
                    IconButton(onClick = { onDateChange(FormatUtils.shiftDateByDays(selectedDate, 1)) }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = NavyDeep) }
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = WarningRose) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(strings.dashTodayExpense, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        Text(FormatUtils.formatTakaWord(total, lang), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                    Text("${FormatUtils.formatCount(dayExpenses.size, lang)} entries", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }
        if (dayExpenses.isEmpty()) {
            item { EmptyStateCard(strings.noRecords, icon = Icons.Outlined.MoneyOff) }
        } else {
            items(dayExpenses, key = { it.id }) { exp ->
                ExpenseRecordCard(exp, strings, { onEditExpense(exp) }, { onDeleteExpense(exp) })
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
fun MonthlyExpenseScreen(
    selectedMonthYear: Pair<Int, Int>,
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings,
    buildCategories: (List<ExpenseEntity>) -> List<CategoryExpenseSummary>,
    onMonthYearChange: (Int, Int) -> Unit,
    onOpenDailyExpense: (String) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val (year, month) = selectedMonthYear
    val lang = strings.lang
    val monthExpenses = remember(allExpenses, year, month) { allExpenses.filter { it.expenseYear == year && it.expenseMonth == month } }
    val total = remember(monthExpenses) { monthExpenses.sumOf { it.amount } }
    val categories = remember(monthExpenses) { buildCategories(monthExpenses) }
    val byDate = remember(monthExpenses) { monthExpenses.groupBy { it.expenseDate } }
    val days = FormatUtils.daysInMonth(year, month)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("monthly_expense_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { val (ny, nm) = FormatUtils.shiftMonth(year, month, -1); onMonthYearChange(ny, nm) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.prevMonth, tint = NavyDeep)
                    }
                    Row(verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.CalendarMonth, contentDescription = null, tint = WarningRose, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(FormatUtils.formatMonthYear(year, month, lang), style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    }
                    IconButton(onClick = { val (ny, nm) = FormatUtils.shiftMonth(year, month, 1); onMonthYearChange(ny, nm) }) {
                        Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextMonth, tint = NavyDeep)
                    }
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = WarningRose) {
                Row(modifier = Modifier.padding(16.dp), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                    Column {
                        Text(strings.dashMonthExpense, style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                        Text(FormatUtils.formatTakaWord(total, lang), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                    }
                    Text("${FormatUtils.formatCount(monthExpenses.size, lang)} entries", style = MaterialTheme.typography.labelLarge, color = Color.White)
                }
            }
        }

        if (categories.isNotEmpty()) {
            item {
                CategoryBreakdownCard(strings.expCategoryBreakdown, categories, total, strings)
            }
        }

        item {
            Text(strings.expDailyList, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
        }
        items((1..days).toList(), key = { it }) { day ->
            val iso = FormatUtils.makeIsoDate(year, month, day)
            val list = byDate[iso].orEmpty()
            val daySum = list.sumOf { it.amount }
            if (daySum > 0) {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onOpenDailyExpense(iso) },
                    shape = RoundedCornerShape(12.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(FormatUtils.formatDateReadable(iso, lang), fontWeight = FontWeight.SemiBold, color = NavyDeep)
                        Text(FormatUtils.formatTakaWord(daySum, lang), fontWeight = FontWeight.Bold, color = WarningRose)
                    }
                }
            }
        }

        if (monthExpenses.isEmpty()) {
            item { EmptyStateCard(strings.noRecords, icon = Icons.Outlined.MoneyOff) }
        } else {
            item { Text(strings.menuExpenses, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = WarningRose) }
            items(monthExpenses, key = { "mexp_${it.id}" }) { exp ->
                ExpenseRecordCard(exp, strings, { onEditExpense(exp) }, { onDeleteExpense(exp) })
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
fun YearlyExpenseScreen(
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings,
    buildCategories: (List<ExpenseEntity>) -> List<CategoryExpenseSummary>,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    var selectedYear by remember { mutableIntStateOf(FormatUtils.currentYear()) }
    val yearExpenses = remember(allExpenses, selectedYear) { allExpenses.filter { it.expenseYear == selectedYear } }
    val total = remember(yearExpenses) { yearExpenses.sumOf { it.amount } }
    val categories = remember(yearExpenses) { buildCategories(yearExpenses) }
    val lang = strings.lang

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("yearly_expense_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Row(modifier = Modifier.fillMaxWidth().padding(6.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    IconButton(onClick = { selectedYear -= 1 }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev Year", tint = NavyDeep) }
                    Text(FormatUtils.toLocalizedDigits(selectedYear.toString(), lang), style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    IconButton(onClick = { selectedYear += 1 }) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next Year", tint = NavyDeep) }
                }
            }
        }
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = WarningRose) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Text("${strings.menuYearlyExpense} (${FormatUtils.toLocalizedDigits(selectedYear.toString(), lang)})", style = MaterialTheme.typography.labelSmall, color = Color.White.copy(alpha = 0.85f))
                    Text(FormatUtils.formatTakaWord(total, lang), style = MaterialTheme.typography.headlineMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                }
            }
        }
        if (categories.isNotEmpty()) {
            item { CategoryBreakdownCard(strings.expCategoryBreakdown, categories, total, strings) }
        }
        if (yearExpenses.isEmpty()) {
            item { EmptyStateCard(strings.noRecords, icon = Icons.Outlined.MoneyOff) }
        } else {
            items(yearExpenses, key = { "yexp_${it.id}" }) { exp ->
                ExpenseRecordCard(exp, strings, { onEditExpense(exp) }, { onDeleteExpense(exp) })
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun CategoryBreakdownCard(
    title: String,
    categories: List<CategoryExpenseSummary>,
    grandTotal: Int,
    strings: UiStrings
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
            categories.forEach { cat ->
                val ratio = if (grandTotal > 0) cat.totalAmount.toFloat() / grandTotal.toFloat() else 0f
                Column(verticalArrangement = Arrangement.spacedBy(4.dp)) {
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween) {
                        Text("${cat.category} (${FormatUtils.formatCount(cat.count, strings.lang)})", style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.SemiBold), color = NavyDeep)
                        Text(FormatUtils.formatTaka(cat.totalAmount, strings.lang), style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Bold), color = WarningRose)
                    }
                    LinearProgressIndicator(
                        progress = { ratio },
                        modifier = Modifier.fillMaxWidth().height(7.dp).clip(RoundedCornerShape(999.dp)),
                        color = WarningRose,
                        trackColor = WarningContainer
                    )
                }
            }
        }
    }
}
