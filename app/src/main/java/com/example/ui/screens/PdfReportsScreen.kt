package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowLeft
import androidx.compose.material.icons.automirrored.rounded.KeyboardArrowRight
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.SaveAlt
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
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
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils
import com.example.util.PdfReportGenerator

@Composable
fun PdfReportsScreen(
    allBills: List<BillEntity>,
    allExpenses: List<ExpenseEntity>,
    strings: UiStrings,
    onSavePdf: (android.net.Uri, PdfReportGenerator.ReportPayload) -> Unit,
    onSharePdf: (PdfReportGenerator.ReportPayload) -> Unit
) {
    val lang = strings.lang
    var dailyDate by remember { mutableStateOf(FormatUtils.todayIso()) }
    var showDatePicker by remember { mutableStateOf(false) }
    var monthYear by remember { mutableStateOf(Pair(FormatUtils.currentYear(), FormatUtils.currentMonth())) }
    var year by remember { mutableIntStateOf(FormatUtils.currentYear()) }
    var pendingSavePayload by remember { mutableStateOf<PdfReportGenerator.ReportPayload?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val payload = pendingSavePayload
        pendingSavePayload = null
        if (uri != null && payload != null) onSavePdf(uri, payload)
    }

    if (showDatePicker) {
        BillDatePickerModal(dailyDate, strings.save, strings.cancel, { dailyDate = it }) { showDatePicker = false }
    }

    val dailyBills = remember(allBills, dailyDate) { allBills.filter { it.collectionDate == dailyDate } }
    val dailyExpenses = remember(allExpenses, dailyDate) { allExpenses.filter { it.expenseDate == dailyDate } }
    val monthlyBills = remember(allBills, monthYear) { allBills.filter { it.collectionYear == monthYear.first && it.collectionMonth == monthYear.second } }
    val monthlyExpenses = remember(allExpenses, monthYear) { allExpenses.filter { it.expenseYear == monthYear.first && it.expenseMonth == monthYear.second } }
    val yearlyBills = remember(allBills, year) { allBills.filter { it.collectionYear == year } }
    val yearlyExpenses = remember(allExpenses, year) { allExpenses.filter { it.expenseYear == year } }

    fun launchSave(payload: PdfReportGenerator.ReportPayload) {
        pendingSavePayload = payload
        savePdfLauncher.launch(payload.fileName)
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("pdf_reports_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(26.dp))
                Text(strings.menuPdfReports, style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
            }
        }

        // 1. Daily PDF (Bills + Expenses + Closing Summary)
        item {
            val dailyCombined = PdfReportGenerator.ReportPayload(
                title = strings.pdfDailyTitle,
                periodLabel = FormatUtils.formatDateReadable(dailyDate, lang),
                fileName = "BillCollect_Daily_${dailyDate}.pdf",
                bills = dailyBills, expenses = dailyExpenses, language = lang
            )
            val dailyExpOnly = PdfReportGenerator.ReportPayload(
                title = strings.pdfExpenseDailyTitle,
                periodLabel = FormatUtils.formatDateReadable(dailyDate, lang),
                fileName = "BillCollect_Expense_Daily_${dailyDate}.pdf",
                bills = emptyList(), expenses = dailyExpenses, language = lang, isExpenseOnly = true
            )
            PdfSectionCard(
                title = strings.pdfDailyTitle,
                subtitle = "${FormatUtils.formatTaka(dailyBills.sumOf { it.amount }, lang)} • ${strings.navExpense}: ${FormatUtils.formatTaka(dailyExpenses.sumOf { it.amount }, lang)}",
                selector = {
                    PeriodStepper(FormatUtils.formatDateReadable(dailyDate, lang), { dailyDate = FormatUtils.shiftDateByDays(dailyDate, -1) }, { dailyDate = FormatUtils.shiftDateByDays(dailyDate, 1) }) { showDatePicker = true }
                },
                strings = strings,
                onSaveFull = { launchSave(dailyCombined) },
                onShareFull = { onSharePdf(dailyCombined) },
                onSaveExpense = { launchSave(dailyExpOnly) },
                onShareExpense = { onSharePdf(dailyExpOnly) }
            )
        }

        // 2. Monthly PDF (Bills + Expenses + Summary)
        item {
            val monthlyCombined = PdfReportGenerator.ReportPayload(
                title = strings.pdfMonthlyTitle,
                periodLabel = FormatUtils.formatMonthYear(monthYear.first, monthYear.second, lang),
                fileName = "BillCollect_Monthly_${monthYear.first}_${monthYear.second}.pdf",
                bills = monthlyBills, expenses = monthlyExpenses, language = lang
            )
            val monthlyExpOnly = PdfReportGenerator.ReportPayload(
                title = strings.pdfExpenseMonthlyTitle,
                periodLabel = FormatUtils.formatMonthYear(monthYear.first, monthYear.second, lang),
                fileName = "BillCollect_Expense_Monthly_${monthYear.first}_${monthYear.second}.pdf",
                bills = emptyList(), expenses = monthlyExpenses, language = lang, isExpenseOnly = true
            )
            PdfSectionCard(
                title = strings.pdfMonthlyTitle,
                subtitle = "${FormatUtils.formatTaka(monthlyBills.sumOf { it.amount }, lang)} • ${strings.navExpense}: ${FormatUtils.formatTaka(monthlyExpenses.sumOf { it.amount }, lang)}",
                selector = {
                    PeriodStepper(
                        FormatUtils.formatMonthYear(monthYear.first, monthYear.second, lang),
                        { monthYear = FormatUtils.shiftMonth(monthYear.first, monthYear.second, -1) },
                        { monthYear = FormatUtils.shiftMonth(monthYear.first, monthYear.second, 1) }
                    )
                },
                strings = strings,
                onSaveFull = { launchSave(monthlyCombined) },
                onShareFull = { onSharePdf(monthlyCombined) },
                onSaveExpense = { launchSave(monthlyExpOnly) },
                onShareExpense = { onSharePdf(monthlyExpOnly) }
            )
        }

        // 3. Yearly PDF (Bills + Expenses + Summary)
        item {
            val yearlyCombined = PdfReportGenerator.ReportPayload(
                title = strings.pdfYearlyTitle,
                periodLabel = FormatUtils.toLocalizedDigits(year.toString(), lang),
                fileName = "BillCollect_Yearly_${year}.pdf",
                bills = yearlyBills, expenses = yearlyExpenses, language = lang
            )
            val yearlyExpOnly = PdfReportGenerator.ReportPayload(
                title = strings.pdfExpenseYearlyTitle,
                periodLabel = FormatUtils.toLocalizedDigits(year.toString(), lang),
                fileName = "BillCollect_Expense_Yearly_${year}.pdf",
                bills = emptyList(), expenses = yearlyExpenses, language = lang, isExpenseOnly = true
            )
            PdfSectionCard(
                title = strings.pdfYearlyTitle,
                subtitle = "${FormatUtils.formatTaka(yearlyBills.sumOf { it.amount }, lang)} • ${strings.navExpense}: ${FormatUtils.formatTaka(yearlyExpenses.sumOf { it.amount }, lang)}",
                selector = {
                    PeriodStepper(FormatUtils.toLocalizedDigits(year.toString(), lang), { year -= 1 }, { year += 1 })
                },
                strings = strings,
                onSaveFull = { launchSave(yearlyCombined) },
                onShareFull = { onSharePdf(yearlyCombined) },
                onSaveExpense = { launchSave(yearlyExpOnly) },
                onShareExpense = { onSharePdf(yearlyExpOnly) }
            )
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun PeriodStepper(label: String, onPrev: () -> Unit, onNext: () -> Unit, onLabelClick: (() -> Unit)? = null) {
    Surface(shape = RoundedCornerShape(12.dp), color = IceSoft, modifier = Modifier.fillMaxWidth()) {
        Row(modifier = Modifier.fillMaxWidth().padding(horizontal = 4.dp, vertical = 2.dp), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
            IconButton(onClick = onPrev) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Prev", tint = NavyDeep) }
            if (onLabelClick != null) {
                TextButton(onClick = onLabelClick) { Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep) }
            } else {
                Text(label, style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
            }
            IconButton(onClick = onNext) { Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next", tint = NavyDeep) }
        }
    }
}

@Composable
private fun PdfSectionCard(
    title: String,
    subtitle: String,
    selector: @Composable () -> Unit,
    strings: UiStrings,
    onSaveFull: () -> Unit,
    onShareFull: () -> Unit,
    onSaveExpense: () -> Unit,
    onShareExpense: () -> Unit
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                Column {
                    Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    Text(subtitle, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                }
            }
            selector()
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Button(onClick = onSaveFull, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(12.dp), colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)) {
                    Icon(Icons.Outlined.SaveAlt, contentDescription = null, modifier = Modifier.size(16.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.pdfSave, color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = onShareFull, modifier = Modifier.weight(1f).height(46.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, NavyDeep)) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(16.dp), tint = NavyDeep)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.pdfShare, color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedButton(onClick = onSaveExpense, modifier = Modifier.weight(1f).height(44.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, WarningRose)) {
                    Icon(Icons.Outlined.MoneyOff, contentDescription = null, modifier = Modifier.size(15.dp), tint = WarningRose)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text("Expense PDF", color = WarningRose, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
                OutlinedButton(onClick = onShareExpense, modifier = Modifier.weight(1f).height(44.dp), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, WarningRose)) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(15.dp), tint = WarningRose)
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.pdfShare, color = WarningRose, style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold))
                }
            }
        }
    }
}
