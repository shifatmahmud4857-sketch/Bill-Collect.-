package com.example.ui.screens

import androidx.activity.compose.BackHandler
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
import androidx.compose.material.icons.automirrored.rounded.ArrowBack
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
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
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import com.example.data.BillEntity
import com.example.data.CustomerSummary
import com.example.ui.UiStrings
import com.example.ui.components.BillRecordCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.util.FormatUtils

@Composable
fun CustomerHistoryScreen(
    customers: List<CustomerSummary>,
    allBills: List<BillEntity>,
    selectedCustomerId: String?,
    strings: UiStrings,
    onSelectCustomer: (String) -> Unit,
    onCloseDetail: () -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    if (selectedCustomerId != null) {
        BackHandler { onCloseDetail() }
        CustomerDetailView(
            customerId = selectedCustomerId,
            bills = allBills.filter { it.customerId.equals(selectedCustomerId, ignoreCase = true) },
            strings = strings,
            onBack = onCloseDetail,
            onToggleHandover = onToggleHandover,
            onEditBill = onEditBill,
            onDeleteBill = onDeleteBill
        )
    } else {
        CustomerListView(
            customers = customers,
            strings = strings,
            onSelectCustomer = onSelectCustomer
        )
    }
}

@Composable
private fun CustomerListView(
    customers: List<CustomerSummary>,
    strings: UiStrings,
    onSelectCustomer: (String) -> Unit
) {
    var query by remember { mutableStateOf("") }
    val filtered = remember(customers, query) {
        val q = query.trim()
        if (q.isEmpty()) customers
        else customers.filter {
            it.customerId.contains(q, ignoreCase = true) ||
                it.customerName.contains(q, ignoreCase = true) ||
                it.latestAddress.contains(q, ignoreCase = true)
        }
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customer_history_list"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "${strings.menuCustomerHistory} (${FormatUtils.formatCount(filtered.size, strings.lang)})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = NavyDeep
            )
        }
        item {
            OutlinedTextField(
                value = query,
                onValueChange = { query = it },
                placeholder = { Text(strings.searchHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = SkyBlue) },
                trailingIcon = {
                    if (query.isNotEmpty()) {
                        IconButton(onClick = { query = "" }) {
                            Icon(Icons.Rounded.Close, contentDescription = strings.cancel)
                        }
                    }
                },
                singleLine = true,
                shape = RoundedCornerShape(14.dp),
                colors = OutlinedTextFieldDefaults.colors(
                    focusedBorderColor = NavyDeep,
                    unfocusedBorderColor = CardBorder,
                    focusedContainerColor = SurfaceWhite,
                    unfocusedContainerColor = SurfaceWhite
                ),
                modifier = Modifier.fillMaxWidth()
            )
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(message = strings.noRecords) }
        } else {
            items(filtered, key = { it.customerId }) { c ->
                Surface(
                    modifier = Modifier
                        .fillMaxWidth()
                        .clickable { onSelectCustomer(c.customerId) },
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, CardBorder)
                ) {
                    Row(
                        modifier = Modifier
                            .fillMaxWidth()
                            .padding(14.dp),
                        verticalAlignment = Alignment.CenterVertically
                    ) {
                        Box(
                            modifier = Modifier
                                .background(NavyDeep, RoundedCornerShape(10.dp))
                                .padding(horizontal = 10.dp, vertical = 8.dp),
                            contentAlignment = Alignment.Center
                        ) {
                            Text(
                                text = c.customerId,
                                style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Spacer(modifier = Modifier.width(12.dp))
                        Column(modifier = Modifier.weight(1f)) {
                            Text(
                                text = c.customerName,
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = TextPrimary,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                            Row(verticalAlignment = Alignment.CenterVertically) {
                                Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(13.dp))
                                Spacer(modifier = Modifier.width(3.dp))
                                Text(
                                    text = c.latestAddress,
                                    style = MaterialTheme.typography.bodySmall,
                                    color = TextSecondary,
                                    maxLines = 1,
                                    overflow = TextOverflow.Ellipsis
                                )
                            }
                            Text(
                                text = "${strings.lastPayment}: ${FormatUtils.formatDateSlash(c.lastPaymentDate, strings.lang)} • ${FormatUtils.formatCount(c.monthsPaidCount, strings.lang)} ${strings.totalMonths}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }
                        Spacer(modifier = Modifier.width(8.dp))
                        Column(horizontalAlignment = Alignment.End) {
                            Text(
                                text = FormatUtils.formatTaka(c.totalAmount, strings.lang),
                                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                                color = NavyDeep
                            )
                            Icon(Icons.Rounded.ChevronRight, contentDescription = null, tint = SkyBlue)
                        }
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun CustomerDetailView(
    customerId: String,
    bills: List<BillEntity>,
    strings: UiStrings,
    onBack: () -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    val sorted = remember(bills) {
        bills.sortedWith(compareByDescending<BillEntity> { it.collectionDate }.thenByDescending { it.collectionTimeMillis })
    }
    val latest = sorted.firstOrNull()
    val totalAmount = remember(sorted) { sorted.sumOf { it.amount } }
    val monthsPaid = remember(sorted) {
        sorted.map { "${it.collectionYear}-${it.collectionMonth}" }.distinct().size
    }
    val lang = strings.lang

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("customer_detail_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(verticalAlignment = Alignment.CenterVertically) {
                IconButton(onClick = onBack) {
                    Icon(Icons.AutoMirrored.Rounded.ArrowBack, contentDescription = "Back", tint = NavyDeep)
                }
                Text(
                    text = strings.paymentHistory,
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
            }
        }

        if (latest != null) {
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
                            .padding(18.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            verticalAlignment = Alignment.CenterVertically,
                            horizontalArrangement = Arrangement.spacedBy(10.dp)
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color(0xFF38BDF8).copy(alpha = 0.25f)
                            ) {
                                Text(
                                    text = customerId,
                                    color = Color.White,
                                    fontWeight = FontWeight.Bold,
                                    modifier = Modifier.padding(horizontal = 10.dp, vertical = 4.dp)
                                )
                            }
                            Text(
                                text = latest.customerName,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                        }
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = Color(0xFFBAE6FD), modifier = Modifier.size(16.dp))
                            Spacer(modifier = Modifier.width(4.dp))
                            Text(latest.address, style = MaterialTheme.typography.bodyMedium, color = Color(0xFFE0F2FE))
                        }
                        Row(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(Color.White.copy(alpha = 0.12f), RoundedCornerShape(12.dp))
                                .padding(12.dp),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Column {
                                Text(strings.totalPaid, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                                Text(
                                    FormatUtils.formatTakaWord(totalAmount, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.CenterHorizontally) {
                                Text(strings.totalMonths, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                                Text(
                                    FormatUtils.formatCount(monthsPaid, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                            Column(horizontalAlignment = Alignment.End) {
                                Text(strings.billsUnit, style = MaterialTheme.typography.labelSmall, color = Color(0xFFBAE6FD))
                                Text(
                                    FormatUtils.formatCount(sorted.size, lang),
                                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White
                                )
                            }
                        }
                    }
                }
            }
        }

        if (sorted.isEmpty()) {
            item { EmptyStateCard(message = strings.noRecords) }
        } else {
            items(sorted, key = { it.id }) { bill ->
                BillRecordCard(
                    bill = bill,
                    strings = strings,
                    onToggleHandover = { onToggleHandover(bill) },
                    onCustomerClick = {},
                    onEditClick = { onEditBill(bill) },
                    onDeleteClick = { onDeleteBill(bill) }
                )
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
