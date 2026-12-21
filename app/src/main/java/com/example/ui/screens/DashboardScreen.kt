package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.MoneyOff
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.MoneyOff
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BillEntity
import com.example.data.BillReminderEntity
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.components.BillRecordCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.ExpenseRecordCard
import com.example.ui.components.SectionHeader
import com.example.ui.components.StatMetricCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.RoyalBlue
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.DashboardMetrics

@Composable
fun DashboardScreen(
    metrics: DashboardMetrics,
    recentBills: List<BillEntity>,
    recentExpenses: List<ExpenseEntity>,
    upcomingReminders: List<BillReminderEntity>,
    pinEnabled: Boolean,
    strings: UiStrings,
    onNavigate: (AppScreen) -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onCustomerClick: (String) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit,
    onEditExpense: (ExpenseEntity) -> Unit,
    onDeleteExpense: (ExpenseEntity) -> Unit
) {
    val lang = strings.lang
    val todayLabel = FormatUtils.formatDateReadable(FormatUtils.todayIso(), lang)
    val monthLabel = FormatUtils.formatMonthYear(FormatUtils.currentYear(), FormatUtils.currentMonth(), lang)

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        // Hero Card: Today Collection + Month Collection + Remaining (Income - Expense)
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(22.dp), color = Color.Transparent) {
                Box(
                    modifier = Modifier.fillMaxWidth().background(Brush.linearGradient(listOf(NavyDeep, NavyMid, Color(0xFF175190)))).padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(12.dp)) {
                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                                Box(modifier = Modifier.size(34.dp).clip(RoundedCornerShape(10.dp)).background(SkyLight.copy(alpha = 0.22f)), contentAlignment = Alignment.Center) {
                                    Icon(Icons.Rounded.Wifi, contentDescription = null, tint = SkyLight, modifier = Modifier.size(20.dp))
                                }
                                Column {
                                    Text(strings.dashGreeting, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = Color.White)
                                    Text(todayLabel, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                                }
                            }
                            Surface(shape = RoundedCornerShape(999.dp), color = Color.White.copy(alpha = 0.14f)) {
                                Text(strings.offlineBadge, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = SkyLight, modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp))
                            }
                        }

                        Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.Bottom) {
                            Column {
                                Text(strings.dashTodayTotal, style = MaterialTheme.typography.bodySmall, color = Color(0xFFCBD5E1))
                                Text(FormatUtils.formatTaka(metrics.todayTotalAmount, lang), style = MaterialTheme.typography.displayLarge.copy(fontSize = 30.sp, fontWeight = FontWeight.Bold), color = Color.White)
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.dashNetBalance, style = MaterialTheme.typography.labelSmall, color = Color(0xFF6EE7B7))
                                Text(FormatUtils.formatTaka(metrics.netBalanceAllTime, lang), style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = Color(0xFF6EE7B7))
                            }
                        }

                        Row(
                            modifier = Modifier.fillMaxWidth().clip(RoundedCornerShape(12.dp)).background(Color.White.copy(alpha = 0.11f)).padding(horizontal = 12.dp, vertical = 8.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HeroMini(strings.dashTotalIncome, FormatUtils.formatTaka(metrics.totalIncomeAllTime, lang), Color.White, Modifier.weight(1f))
                            Box(modifier = Modifier.width(1.dp).height(30.dp).background(Color.White.copy(alpha = 0.2f)))
                            Spacer(modifier = Modifier.width(10.dp))
                            HeroMini(strings.dashTotalExpense, FormatUtils.formatTaka(metrics.totalExpenseAllTime, lang), Color(0xFFFDA4AF), Modifier.weight(1f))
                        }
                    }
                }
            }
        }

        if (!pinEnabled) {
            item {
                Surface(
                    modifier = Modifier.fillMaxWidth().clickable { onNavigate(AppScreen.SETTINGS) },
                    shape = RoundedCornerShape(14.dp), color = IceSoft, border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.35f))
                ) {
                    Row(modifier = Modifier.padding(horizontal = 14.dp, vertical = 8.dp), verticalAlignment = Alignment.CenterVertically) {
                        Icon(Icons.Outlined.Security, contentDescription = null, tint = RoyalBlue, modifier = Modifier.size(20.dp))
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(strings.dashSecurityTip, style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium), color = NavyDeep, modifier = Modifier.weight(1f))
                        TextButton(onClick = { onNavigate(AppScreen.SETTINGS) }) { Text(strings.dashSetupPin, color = RoyalBlue, fontWeight = FontWeight.Bold) }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                QuickTile(strings.navNew, Icons.Rounded.AddCircle, Color.White, NavyDeep, Modifier.weight(1f)) { onNavigate(AppScreen.NEW_BILL) }
                QuickTile(strings.navExpense, Icons.Rounded.MoneyOff, WarningRose, WarningContainer, Modifier.weight(1f), WarningRose.copy(alpha = 0.25f)) { onNavigate(AppScreen.EXPENSES) }
                QuickTile(strings.navHandover, Icons.Rounded.FactCheck, SuccessGreen, SuccessContainer, Modifier.weight(1f), SuccessGreen.copy(alpha = 0.25f)) { onNavigate(AppScreen.OFFICE_HANDOVER) }
                QuickTile("PDF", Icons.Outlined.PictureAsPdf, NavyMid, SurfaceWhite, Modifier.weight(1f), CardBorder) { onNavigate(AppScreen.PDF_REPORTS) }
            }
        }

        // Complete Metric Grid
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(strings.dashMonthTotal, FormatUtils.formatTaka(metrics.monthTotalAmount, lang), Icons.Outlined.CalendarMonth, Modifier.weight(1f), RoyalBlue, IceContainer, monthLabel) { onNavigate(AppScreen.MONTHLY_REPORT) }
                    StatMetricCard(strings.dashMonthExpense, FormatUtils.formatTaka(metrics.monthExpenseAmount, lang), Icons.Outlined.MoneyOff, Modifier.weight(1f), WarningRose, WarningContainer, monthLabel) { onNavigate(AppScreen.MONTHLY_EXPENSE) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(strings.dashTodayCustomers, "${FormatUtils.formatCount(metrics.todayCustomerCount, lang)} ${strings.customersUnit}", Icons.Outlined.Groups, Modifier.weight(1f), SkyBlue, IceContainer) { onNavigate(AppScreen.DAILY_REPORT) }
                    StatMetricCard(strings.dashMonthBills, "${FormatUtils.formatCount(metrics.monthBillCount, lang)} ${strings.billsUnit}", Icons.Outlined.ReceiptLong, Modifier.weight(1f), NavyMid, IceSoft) { onNavigate(AppScreen.MONTHLY_REPORT) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(strings.dashTodayExpense, FormatUtils.formatTaka(metrics.todayExpenseAmount, lang), Icons.Outlined.MoneyOff, Modifier.weight(1f), WarningRose, WarningContainer) { onNavigate(AppScreen.DAILY_EXPENSE) }
                    StatMetricCard(strings.dashTotalCustomers, "${FormatUtils.formatCount(metrics.totalCustomersCount, lang)} ${strings.customersUnit}", Icons.Outlined.AccountBalanceWallet, Modifier.weight(1f), NavyDeep, IceContainer) { onNavigate(AppScreen.CUSTOMER_HISTORY) }
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    StatMetricCard(strings.dashHandedOver, FormatUtils.formatTaka(metrics.handedOverAmountAllTime, lang), Icons.Outlined.CheckCircle, Modifier.weight(1f), SuccessGreen, SuccessContainer, "${FormatUtils.formatCount(metrics.handedOverBillCount, lang)} ${strings.billsUnit}") { onNavigate(AppScreen.OFFICE_HANDOVER) }
                    StatMetricCard(strings.dashPendingAmount, FormatUtils.formatTaka(metrics.pendingHandoverAllTime, lang), Icons.Outlined.PendingActions, Modifier.weight(1f), PendingAmber, PendingContainer, "${FormatUtils.formatCount(metrics.pendingBillCount, lang)} ${strings.billsUnit}") { onNavigate(AppScreen.OFFICE_HANDOVER) }
                }
            }
        }

        // Upcoming Bill Reminders Card
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.NotificationsActive, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                        Text(strings.dashUpcomingReminders, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    }
                    if (upcomingReminders.isEmpty()) {
                        Text(strings.noRecords, style = MaterialTheme.typography.bodySmall, color = TextMuted)
                    } else {
                        upcomingReminders.take(4).forEach { rem ->
                            Row(
                                modifier = Modifier.fillMaxWidth().background(IceSoft, RoundedCornerShape(10.dp)).clickable { onCustomerClick(rem.customerId) }.padding(horizontal = 10.dp, vertical = 8.dp),
                                horizontalArrangement = Arrangement.SpaceBetween,
                                verticalAlignment = Alignment.CenterVertically
                            ) {
                                Column(modifier = Modifier.weight(1f)) {
                                    Text("${rem.customerId} • ${rem.customerName}", style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep, maxLines = 1, overflow = TextOverflow.Ellipsis)
                                    Text(rem.address, style = MaterialTheme.typography.labelSmall, color = TextSecondary, maxLines = 1)
                                }
                                Column(horizontalAlignment = Alignment.End) {
                                    Text(FormatUtils.formatTaka(rem.previousAmount, lang), style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold), color = SkyBlue)
                                    Text("Next: ${FormatUtils.formatDateSlash(rem.nextCollectionDate, lang)}", style = MaterialTheme.typography.labelSmall, color = PendingAmber)
                                }
                            }
                        }
                    }
                }
            }
        }

        // Last 7 Days Trend
        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        Icon(Icons.Outlined.TrendingUp, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                        Text(strings.dashMonthTrend, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    }
                    Spacer(modifier = Modifier.height(12.dp))
                    TrendBars(metrics.last7DaysTrend, strings)
                }
            }
        }

        // Recent Bills
        item { SectionHeader(strings.dashRecentBills, actionText = if (recentBills.isNotEmpty()) strings.dashViewAll else null, onActionClick = { onNavigate(AppScreen.ALL_BILLS) }) }
        if (recentBills.isEmpty()) {
            item { EmptyStateCard(strings.noRecords, hint = strings.formTitle) }
        } else {
            items(recentBills.take(4), key = { "b_${it.id}" }) { bill ->
                BillRecordCard(bill, strings, { onToggleHandover(bill) }, { onCustomerClick(bill.customerId) }, { onEditBill(bill) }, { onDeleteBill(bill) })
            }
        }

        // Recent Expenses
        item { SectionHeader(strings.dashRecentExpenses, actionText = if (recentExpenses.isNotEmpty()) strings.dashViewAll else null, onActionClick = { onNavigate(AppScreen.EXPENSES) }) }
        if (recentExpenses.isEmpty()) {
            item { EmptyStateCard(strings.noRecords, hint = strings.expFormTitle, icon = Icons.Outlined.MoneyOff) }
        } else {
            items(recentExpenses.take(3), key = { "e_${it.id}" }) { exp ->
                ExpenseRecordCard(exp, strings, { onEditExpense(exp) }, { onDeleteExpense(exp) })
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun HeroMini(label: String, value: String, color: Color, modifier: Modifier = Modifier) {
    Column(modifier = modifier) {
        Text(label, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD), maxLines = 1, overflow = TextOverflow.Ellipsis)
        Text(value, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = color, maxLines = 1)
    }
}

@Composable
private fun QuickTile(title: String, icon: ImageVector, tint: Color, bg: Color, modifier: Modifier = Modifier, borderColor: Color? = null, onClick: () -> Unit) {
    Surface(modifier = modifier.height(68.dp).clickable(onClick = onClick), shape = RoundedCornerShape(14.dp), color = bg, border = borderColor?.let { BorderStroke(1.dp, it) }) {
        Column(modifier = Modifier.fillMaxSize().padding(4.dp), horizontalAlignment = Alignment.CenterHorizontally, verticalArrangement = Arrangement.Center) {
            Icon(icon, contentDescription = title, tint = tint, modifier = Modifier.size(21.dp))
            Spacer(modifier = Modifier.height(3.dp))
            Text(title, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold), color = tint, maxLines = 1, overflow = TextOverflow.Ellipsis)
        }
    }
}

@Composable
private fun TrendBars(trend: List<Pair<String, Int>>, strings: UiStrings) {
    val maxVal = (trend.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
        Canvas(modifier = Modifier.fillMaxWidth().height(92.dp)) {
            val count = trend.size.coerceAtLeast(1)
            val gap = 12.dp.toPx()
            val bw = (size.width - gap * (count - 1)) / count
            val maxH = size.height - 4.dp.toPx()
            trend.forEachIndexed { i, (_, amt) ->
                val x = i * (bw + gap)
                drawRoundRect(IceSoft, Offset(x, 0f), Size(bw, maxH), CornerRadius(7.dp.toPx(), 7.dp.toPx()))
                val h = if (amt > 0) ((amt.toFloat() / maxVal) * maxH).coerceAtLeast(8.dp.toPx()) else 0f
                if (h > 0f) drawRoundRect(if (i == trend.lastIndex) NavyDeep else SkyBlue, Offset(x, maxH - h), Size(bw, h), CornerRadius(7.dp.toPx(), 7.dp.toPx()))
            }
        }
        Row(modifier = Modifier.fillMaxWidth()) {
            trend.forEach { (iso, _) ->
                val (_, _, d) = FormatUtils.parseDateParts(iso)
                Text(FormatUtils.toLocalizedDigits(d.toString(), strings.lang), style = MaterialTheme.typography.labelSmall, color = TextMuted, modifier = Modifier.weight(1f), textAlign = TextAlign.Center)
            }
        }
    }
}
