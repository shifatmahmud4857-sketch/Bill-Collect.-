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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AccountBalanceWallet
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.CheckCircle
import androidx.compose.material.icons.outlined.Groups
import androidx.compose.material.icons.outlined.PendingActions
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.outlined.TrendingUp
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.BillEntity
import com.example.ui.UiStrings
import com.example.ui.components.BillRecordCard
import com.example.ui.components.EmptyStateCard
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
import com.example.util.FormatUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.DashboardMetrics

@Composable
fun DashboardScreen(
    metrics: DashboardMetrics,
    recentBills: List<BillEntity>,
    pinEnabled: Boolean,
    strings: UiStrings,
    onNavigate: (AppScreen) -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onCustomerClick: (String) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    val lang = strings.lang
    val todayLabel = FormatUtils.formatDateReadable(FormatUtils.todayIso(), lang)
    val monthLabel = FormatUtils.formatMonthYear(FormatUtils.currentYear(), FormatUtils.currentMonth(), lang)

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("dashboard_screen"),
        contentPadding = PaddingValues(horizontal = 16.dp, vertical = 14.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Hero Banner: Dark Blue gradient with Today & Month Total
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(22.dp),
                color = Color.Transparent
            ) {
                Box(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(
                            Brush.linearGradient(
                                colors = listOf(NavyDeep, NavyMid, Color(0xFF175190))
                            )
                        )
                        .padding(18.dp)
                ) {
                    Column(verticalArrangement = Arrangement.spacedBy(14.dp)) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            Row(
                                verticalAlignment = Alignment.CenterVertically,
                                horizontalArrangement = Arrangement.spacedBy(8.dp)
                            ) {
                                Box(
                                    modifier = Modifier
                                        .size(34.dp)
                                        .clip(RoundedCornerShape(10.dp))
                                        .background(SkyLight.copy(alpha = 0.22f)),
                                    contentAlignment = Alignment.Center
                                ) {
                                    Icon(
                                        imageVector = Icons.Rounded.Wifi,
                                        contentDescription = null,
                                        tint = SkyLight,
                                        modifier = Modifier.size(20.dp)
                                    )
                                }
                                Column {
                                    Text(
                                        text = strings.dashGreeting,
                                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                        color = Color.White
                                    )
                                    Text(
                                        text = todayLabel,
                                        style = MaterialTheme.typography.labelSmall,
                                        color = Color(0xFFBAE6FD)
                                    )
                                }
                            }
                            Surface(
                                shape = RoundedCornerShape(999.dp),
                                color = Color.White.copy(alpha = 0.14f)
                            ) {
                                Text(
                                    text = strings.offlineBadge,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                                    color = SkyLight,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                        }

                        // Metric 1: Today's Total Collection
                        Column {
                            Text(
                                text = strings.dashTodayTotal,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFCBD5E1)
                            )
                            Text(
                                text = FormatUtils.formatTaka(metrics.todayTotalAmount, lang),
                                style = MaterialTheme.typography.displayLarge.copy(
                                    fontSize = 32.sp,
                                    fontWeight = FontWeight.Bold
                                ),
                                color = Color.White
                            )
                        }

                        // Sub-strip inside Hero: Metric 2 & Metric 5 & Metric 6
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .clip(RoundedCornerShape(14.dp))
                                .background(Color.White.copy(alpha = 0.11f))
                                .padding(horizontal = 12.dp, vertical = 10.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            HeroSubStat(
                                label = strings.dashMonthTotal,
                                value = FormatUtils.formatTaka(metrics.monthTotalAmount, lang),
                                color = Color.White,
                                modifier = Modifier.weight(1f)
                            )
                            Box(
                                modifier = Modifier
                                    .width(1.dp)
                                    .height(34.dp)
                                    .background(Color.White.copy(alpha = 0.2f))
                            )
                            Spacer(modifier = Modifier.width(12.dp))
                            HeroSubStat(
                                label = strings.dashTodayHandedOver,
                                value = FormatUtils.formatTaka(metrics.todayHandedOverAmount, lang),
                                color = Color(0xFF6EE7B7),
                                modifier = Modifier.weight(1f)
                            )
                        }
                    }
                }
            }
        }

        // Security reminder banner if PIN is not yet set
        if (!pinEnabled) {
            item {
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onNavigate(AppScreen.SETTINGS) },
                    shape = RoundedCornerShape(14.dp),
                    color = IceSoft,
                    border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.35f))
                ) {
                    Row(
                        modifier = Modifier.padding(horizontal = 14.dp, vertical = 10.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.Security,
                            contentDescription = null,
                            tint = RoyalBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Spacer(modifier = Modifier.width(10.dp))
                        Text(
                            text = strings.dashSecurityTip,
                            style = MaterialTheme.typography.bodySmall.copy(fontWeight = FontWeight.Medium),
                            color = NavyDeep,
                            modifier = Modifier.weight(1f)
                        )
                        TextButton(onClick = { onNavigate(AppScreen.SETTINGS) }) {
                            Text(strings.dashSetupPin, color = RoyalBlue, fontWeight = FontWeight.Bold)
                        }
                    }
                }
            }
        }

        // Quick Actions Row
        item {
            SectionHeader(title = strings.dashQuickActions)
            Spacer(modifier = Modifier.height(8.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(10.dp)
            ) {
                QuickActionTile(
                    title = strings.navNew,
                    icon = Icons.Rounded.AddCircle,
                    tint = Color.White,
                    bg = NavyDeep,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_new_bill"),
                    onClick = { onNavigate(AppScreen.NEW_BILL) }
                )
                QuickActionTile(
                    title = strings.navHandover,
                    icon = Icons.Rounded.FactCheck,
                    tint = SuccessGreen,
                    bg = SuccessContainer,
                    borderColor = SuccessGreen.copy(alpha = 0.25f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_handover"),
                    onClick = { onNavigate(AppScreen.OFFICE_HANDOVER) }
                )
                QuickActionTile(
                    title = strings.menuDailyReport,
                    icon = Icons.Outlined.Today,
                    tint = RoyalBlue,
                    bg = IceContainer,
                    borderColor = SkyBlue.copy(alpha = 0.25f),
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_daily_report"),
                    onClick = { onNavigate(AppScreen.DAILY_REPORT) }
                )
                QuickActionTile(
                    title = "PDF",
                    icon = Icons.Outlined.PictureAsPdf,
                    tint = NavyMid,
                    bg = SurfaceWhite,
                    borderColor = CardBorder,
                    modifier = Modifier
                        .weight(1f)
                        .testTag("quick_pdf"),
                    onClick = { onNavigate(AppScreen.PDF_REPORTS) }
                )
            }
        }

        // Complete 8-Metric Dashboard Grid (Rows of 2)
        item {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Metric 3: Today Customers Paid
                    StatMetricCard(
                        title = strings.dashTodayCustomers,
                        value = "${FormatUtils.formatCount(metrics.todayCustomerCount, lang)} ${strings.customersUnit}",
                        icon = Icons.Outlined.Groups,
                        accentColor = SkyBlue,
                        containerColor = IceContainer,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.DAILY_REPORT) }
                    )
                    // Metric 4: Month Bill Count
                    StatMetricCard(
                        title = strings.dashMonthBills,
                        value = "${FormatUtils.formatCount(metrics.monthBillCount, lang)} ${strings.billsUnit}",
                        icon = Icons.Outlined.ReceiptLong,
                        accentColor = RoyalBlue,
                        containerColor = IceSoft,
                        subtitle = monthLabel,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.MONTHLY_REPORT) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Metric 5: Today Handed Over
                    StatMetricCard(
                        title = strings.dashTodayHandedOver,
                        value = FormatUtils.formatTaka(metrics.todayHandedOverAmount, lang),
                        icon = Icons.Outlined.CheckCircle,
                        accentColor = SuccessGreen,
                        containerColor = SuccessContainer,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.OFFICE_HANDOVER) }
                    )
                    // Metric 6: Pending Handover (today + total subtitle)
                    StatMetricCard(
                        title = strings.dashPendingAmount,
                        value = FormatUtils.formatTaka(metrics.todayPendingAmount, lang),
                        icon = Icons.Outlined.PendingActions,
                        accentColor = PendingAmber,
                        containerColor = PendingContainer,
                        subtitle = if (metrics.overallPendingAmount != metrics.todayPendingAmount) {
                            "${strings.all}: ${FormatUtils.formatTaka(metrics.overallPendingAmount, lang)}"
                        } else null,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.OFFICE_HANDOVER) }
                    )
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    // Metric 7: Today Total Bill Count
                    StatMetricCard(
                        title = strings.dashTodayBillCount,
                        value = "${FormatUtils.formatCount(metrics.todayBillCount, lang)} ${strings.billsUnit}",
                        icon = Icons.Outlined.AccountBalanceWallet,
                        accentColor = NavyDeep,
                        containerColor = IceContainer,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.DAILY_REPORT) }
                    )
                    // Metric 8: Monthly Total Collection
                    StatMetricCard(
                        title = strings.dashMonthlyCollection,
                        value = FormatUtils.formatTaka(metrics.monthTotalAmount, lang),
                        icon = Icons.Outlined.CalendarMonth,
                        accentColor = NavyMid,
                        containerColor = IceSoft,
                        subtitle = monthLabel,
                        modifier = Modifier.weight(1f),
                        onClick = { onNavigate(AppScreen.MONTHLY_REPORT) }
                    )
                }
            }
        }

        // Last 7 Days Trend Bar Chart
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp)) {
                    Row(
                        verticalAlignment = Alignment.CenterVertically,
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        Icon(
                            imageVector = Icons.Outlined.TrendingUp,
                            contentDescription = null,
                            tint = SkyBlue,
                            modifier = Modifier.size(20.dp)
                        )
                        Text(
                            text = strings.dashMonthTrend,
                            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                            color = NavyDeep
                        )
                    }
                    Spacer(modifier = Modifier.height(14.dp))
                    WeeklyTrendBarChart(
                        trend = metrics.last7DaysTrend,
                        strings = strings
                    )
                }
            }
        }

        // Recent Collections
        item {
            SectionHeader(
                title = strings.dashRecentBills,
                actionText = if (recentBills.isNotEmpty()) strings.dashViewAll else null,
                onActionClick = { onNavigate(AppScreen.ALL_BILLS) }
            )
        }

        if (recentBills.isEmpty()) {
            item {
                EmptyStateCard(
                    message = strings.noRecords,
                    hint = strings.formTitle
                )
                Spacer(modifier = Modifier.height(10.dp))
                Button(
                    onClick = { onNavigate(AppScreen.NEW_BILL) },
                    modifier = Modifier
                        .fillMaxWidth()
                        .height(50.dp),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                    shape = RoundedCornerShape(14.dp)
                ) {
                    Icon(Icons.Rounded.AddCircle, contentDescription = null)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.menuNewBill, fontWeight = FontWeight.Bold)
                }
            }
        } else {
            items(recentBills.take(6), key = { it.id }) { bill ->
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

@Composable
private fun HeroSubStat(
    label: String,
    value: String,
    color: Color,
    modifier: Modifier = Modifier
) {
    Column(modifier = modifier) {
        Text(
            text = label,
            style = MaterialTheme.typography.labelSmall,
            color = Color(0xFFBAE6FD),
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
        Text(
            text = value,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = color,
            maxLines = 1,
            overflow = TextOverflow.Ellipsis
        )
    }
}

@Composable
private fun QuickActionTile(
    title: String,
    icon: ImageVector,
    tint: Color,
    bg: Color,
    modifier: Modifier = Modifier,
    borderColor: Color? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(74.dp)
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(14.dp),
        color = bg,
        border = borderColor?.let { BorderStroke(1.dp, it) }
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(horizontal = 6.dp, vertical = 8.dp),
            horizontalAlignment = Alignment.CenterHorizontally,
            verticalArrangement = Arrangement.Center
        ) {
            Icon(
                imageVector = icon,
                contentDescription = title,
                tint = tint,
                modifier = Modifier.size(22.dp)
            )
            Spacer(modifier = Modifier.height(4.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = tint,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
private fun WeeklyTrendBarChart(
    trend: List<Pair<String, Int>>,
    strings: UiStrings
) {
    val maxVal = (trend.maxOfOrNull { it.second } ?: 0).coerceAtLeast(1)
    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
        Canvas(
            modifier = Modifier
                .fillMaxWidth()
                .height(110.dp)
        ) {
            val count = trend.size.coerceAtLeast(1)
            val gap = 14.dp.toPx()
            val barWidth = (size.width - gap * (count - 1)) / count
            val maxBarHeight = size.height - 6.dp.toPx()

            trend.forEachIndexed { idx, (_, amount) ->
                val x = idx * (barWidth + gap)
                // Background track
                drawRoundRect(
                    color = IceSoft,
                    topLeft = Offset(x, 0f),
                    size = Size(barWidth, maxBarHeight),
                    cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                )
                // Value bar
                val ratio = amount.toFloat() / maxVal.toFloat()
                val h = if (amount > 0) (ratio * maxBarHeight).coerceAtLeast(10.dp.toPx()) else 0f
                if (h > 0f) {
                    drawRoundRect(
                        color = if (idx == trend.lastIndex) NavyDeep else SkyBlue,
                        topLeft = Offset(x, maxBarHeight - h),
                        size = Size(barWidth, h),
                        cornerRadius = CornerRadius(8.dp.toPx(), 8.dp.toPx())
                    )
                }
            }
        }
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.SpaceBetween
        ) {
            trend.forEach { (dateIso, _) ->
                val (_, _, day) = FormatUtils.parseDateParts(dateIso)
                Text(
                    text = FormatUtils.toLocalizedDigits(day.toString(), strings.lang),
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.weight(1f),
                    textAlign = androidx.compose.ui.text.style.TextAlign.Center
                )
            }
        }
    }
}
