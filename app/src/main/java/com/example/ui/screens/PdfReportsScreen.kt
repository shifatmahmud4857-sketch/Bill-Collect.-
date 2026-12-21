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
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CalendarToday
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
import com.example.ui.UiStrings
import com.example.ui.components.BillDatePickerModal
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils
import com.example.util.PdfReportGenerator

@Composable
fun PdfReportsScreen(
    allBills: List<BillEntity>,
    strings: UiStrings,
    onSavePdf: (android.net.Uri, PdfReportGenerator.ReportPayload) -> Unit,
    onSharePdf: (PdfReportGenerator.ReportPayload) -> Unit
) {
    val lang = strings.lang
    var dailyDate by remember { mutableStateOf(FormatUtils.todayIso()) }
    var showDatePicker by remember { mutableStateOf(false) }

    var monthYear by remember { mutableStateOf(Pair(FormatUtils.currentYear(), FormatUtils.currentMonth())) }
    var pendingSavePayload by remember { mutableStateOf<PdfReportGenerator.ReportPayload?>(null) }

    val savePdfLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/pdf")
    ) { uri ->
        val payload = pendingSavePayload
        pendingSavePayload = null
        if (uri != null && payload != null) {
            onSavePdf(uri, payload)
        }
    }

    val dailyBills = remember(allBills, dailyDate) {
        allBills.filter { it.collectionDate == dailyDate }
    }
    val monthlyBills = remember(allBills, monthYear) {
        allBills.filter { it.collectionYear == monthYear.first && it.collectionMonth == monthYear.second }
    }

    if (showDatePicker) {
        BillDatePickerModal(
            initialIsoDate = dailyDate,
            confirmText = strings.save,
            dismissText = strings.cancel,
            onDateSelected = { dailyDate = it },
            onDismiss = { showDatePicker = false }
        )
    }

    fun buildDailyPayload(): PdfReportGenerator.ReportPayload = PdfReportGenerator.ReportPayload(
        title = strings.pdfDailyTitle,
        periodLabel = FormatUtils.formatDateReadable(dailyDate, lang),
        fileName = "BillCollect_Daily_${dailyDate}.pdf",
        bills = dailyBills,
        language = lang
    )

    fun buildMonthlyPayload(): PdfReportGenerator.ReportPayload = PdfReportGenerator.ReportPayload(
        title = strings.pdfMonthlyTitle,
        periodLabel = FormatUtils.formatMonthYear(monthYear.first, monthYear.second, lang),
        fileName = "BillCollect_Monthly_${monthYear.first}_${monthYear.second}.pdf",
        bills = monthlyBills,
        language = lang
    )

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("pdf_reports_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(16.dp)
    ) {
        item {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(Icons.Outlined.PictureAsPdf, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(26.dp))
                Text(
                    text = strings.menuPdfReports,
                    style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
            }
        }

        // Daily PDF Report Card
        item {
            val total = dailyBills.sumOf { it.amount }
            val handed = dailyBills.filter { it.isHandedOver }.sumOf { it.amount }
            PdfReportCard(
                title = strings.pdfDailyTitle,
                icon = Icons.Outlined.CalendarToday,
                billCount = dailyBills.size,
                totalAmount = total,
                handedOverAmount = handed,
                pendingAmount = total - handed,
                strings = strings,
                selectorContent = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IceSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(onClick = { dailyDate = FormatUtils.shiftDateByDays(dailyDate, -1) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = "Previous Day", tint = NavyDeep)
                            }
                            TextButton(onClick = { showDatePicker = true }) {
                                Text(
                                    text = FormatUtils.formatDateReadable(dailyDate, lang),
                                    style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                    color = NavyDeep
                                )
                            }
                            IconButton(onClick = { dailyDate = FormatUtils.shiftDateByDays(dailyDate, 1) }) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = "Next Day", tint = NavyDeep)
                            }
                        }
                    }
                },
                onSaveClick = {
                    val payload = buildDailyPayload()
                    pendingSavePayload = payload
                    savePdfLauncher.launch(payload.fileName)
                },
                onShareClick = { onSharePdf(buildDailyPayload()) }
            )
        }

        // Monthly PDF Report Card
        item {
            val total = monthlyBills.sumOf { it.amount }
            val handed = monthlyBills.filter { it.isHandedOver }.sumOf { it.amount }
            PdfReportCard(
                title = strings.pdfMonthlyTitle,
                icon = Icons.Outlined.CalendarMonth,
                billCount = monthlyBills.size,
                totalAmount = total,
                handedOverAmount = handed,
                pendingAmount = total - handed,
                strings = strings,
                selectorContent = {
                    Surface(
                        shape = RoundedCornerShape(12.dp),
                        color = IceSoft,
                        modifier = Modifier.fillMaxWidth()
                    ) {
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .padding(horizontal = 4.dp, vertical = 2.dp),
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            IconButton(
                                onClick = {
                                    monthYear = FormatUtils.shiftMonth(monthYear.first, monthYear.second, -1)
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowLeft, contentDescription = strings.prevMonth, tint = NavyDeep)
                            }
                            Text(
                                text = FormatUtils.formatMonthYear(monthYear.first, monthYear.second, lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep
                            )
                            IconButton(
                                onClick = {
                                    monthYear = FormatUtils.shiftMonth(monthYear.first, monthYear.second, 1)
                                }
                            ) {
                                Icon(Icons.AutoMirrored.Rounded.KeyboardArrowRight, contentDescription = strings.nextMonth, tint = NavyDeep)
                            }
                        }
                    }
                },
                onSaveClick = {
                    val payload = buildMonthlyPayload()
                    pendingSavePayload = payload
                    savePdfLauncher.launch(payload.fileName)
                },
                onShareClick = { onSharePdf(buildMonthlyPayload()) }
            )
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun PdfReportCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    billCount: Int,
    totalAmount: Int,
    handedOverAmount: Int,
    pendingAmount: Int,
    strings: UiStrings,
    selectorContent: @Composable () -> Unit,
    onSaveClick: () -> Unit,
    onShareClick: () -> Unit
) {
    val lang = strings.lang
    Surface(
        modifier = Modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier.padding(16.dp),
            verticalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Row(
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                Icon(icon, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(22.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
            }

            selectorContent()

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Column {
                    Text(strings.billsUnit, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        FormatUtils.formatCount(billCount, lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                }
                Column {
                    Text(strings.dailyTotalCollection, style = MaterialTheme.typography.labelSmall, color = TextSecondary)
                    Text(
                        FormatUtils.formatTaka(totalAmount, lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                }
                Column {
                    Text(strings.handedOverShort, style = MaterialTheme.typography.labelSmall, color = SuccessGreen)
                    Text(
                        FormatUtils.formatTaka(handedOverAmount, lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = SuccessGreen
                    )
                }
                Column(horizontalAlignment = Alignment.End) {
                    Text(strings.pendingHandover, style = MaterialTheme.typography.labelSmall, color = PendingAmber)
                    Text(
                        FormatUtils.formatTaka(pendingAmount, lang),
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = PendingAmber
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                Button(
                    onClick = onSaveClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                ) {
                    Icon(Icons.Outlined.SaveAlt, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.pdfSave, color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(
                    onClick = onShareClick,
                    modifier = Modifier
                        .weight(1f)
                        .height(48.dp),
                    shape = RoundedCornerShape(12.dp),
                    border = BorderStroke(1.dp, NavyDeep)
                ) {
                    Icon(Icons.Outlined.Share, contentDescription = null, modifier = Modifier.size(18.dp), tint = NavyDeep)
                    Spacer(modifier = Modifier.width(6.dp))
                    Text(strings.pdfShare, color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            }
        }
    }
}
