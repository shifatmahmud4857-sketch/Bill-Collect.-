package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.horizontalScroll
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.rounded.Close
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.OutlinedTextFieldDefaults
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
import com.example.ui.components.BillRecordCard
import com.example.ui.components.EmptyStateCard
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.util.FormatUtils

private enum class BillStatusFilter { ALL, HANDED_OVER, PENDING, DUPLICATE }

@Composable
fun AllBillsScreen(
    allBills: List<BillEntity>,
    strings: UiStrings,
    onOpenAuditHistory: () -> Unit,
    onToggleHandover: (BillEntity) -> Unit,
    onCustomerClick: (String) -> Unit,
    onEditBill: (BillEntity) -> Unit,
    onDeleteBill: (BillEntity) -> Unit
) {
    var searchQuery by remember { mutableStateOf("") }
    var statusFilter by remember { mutableStateOf(BillStatusFilter.ALL) }

    val filtered = remember(allBills, searchQuery, statusFilter) {
        val q = searchQuery.trim()
        allBills.filter { bill ->
            val matchesQuery = q.isEmpty() ||
                bill.customerId.contains(q, ignoreCase = true) ||
                bill.customerName.contains(q, ignoreCase = true) ||
                bill.address.contains(q, ignoreCase = true)
            val matchesStatus = when (statusFilter) {
                BillStatusFilter.ALL -> true
                BillStatusFilter.HANDED_OVER -> bill.isHandedOver
                BillStatusFilter.PENDING -> !bill.isHandedOver
                BillStatusFilter.DUPLICATE -> bill.isDuplicate
            }
            matchesQuery && matchesStatus
        }
    }

    val totalAmount = remember(filtered) { filtered.sumOf { it.amount } }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("all_bills_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Text(
                    text = "${strings.menuAllBills} (${FormatUtils.formatCount(filtered.size, strings.lang)})",
                    style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
                TextButton(onClick = onOpenAuditHistory) {
                    Icon(Icons.Outlined.History, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(4.dp))
                    Text(strings.menuAuditHistory, color = SkyBlue, style = MaterialTheme.typography.labelMedium)
                }
            }
        }

        item {
            OutlinedTextField(
                value = searchQuery,
                onValueChange = { searchQuery = it },
                placeholder = { Text(strings.searchHint) },
                leadingIcon = { Icon(Icons.Outlined.Search, contentDescription = null, tint = SkyBlue) },
                trailingIcon = {
                    if (searchQuery.isNotEmpty()) {
                        IconButton(onClick = { searchQuery = "" }) {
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
                modifier = Modifier
                    .fillMaxWidth()
                    .testTag("all_bills_search")
            )
        }

        item {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .horizontalScroll(rememberScrollState()),
                horizontalArrangement = Arrangement.spacedBy(8.dp)
            ) {
                val chips = listOf(
                    Triple(BillStatusFilter.ALL, strings.all, NavyDeep),
                    Triple(BillStatusFilter.HANDED_OVER, strings.handedOverShort, SuccessGreen),
                    Triple(BillStatusFilter.PENDING, strings.pendingHandover, PendingAmber),
                    Triple(BillStatusFilter.DUPLICATE, strings.duplicateTag, Color(0xFFBE123C))
                )
                chips.forEach { (filter, label, activeColor) ->
                    FilterChip(
                        selected = statusFilter == filter,
                        onClick = { statusFilter = filter },
                        label = { Text(label, fontWeight = FontWeight.SemiBold) },
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = activeColor,
                            selectedLabelColor = Color.White,
                            containerColor = SurfaceWhite
                        )
                    )
                }
            }
        }

        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(14.dp),
                color = IceContainer,
                border = BorderStroke(1.dp, SkyBlue.copy(alpha = 0.25f))
            ) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(horizontal = 14.dp, vertical = 10.dp),
                    horizontalArrangement = Arrangement.SpaceBetween,
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Text(
                        text = "${FormatUtils.formatCount(filtered.size, strings.lang)} ${strings.billsUnit}",
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                    Text(
                        text = FormatUtils.formatTaka(totalAmount, strings.lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                }
            }
        }

        if (filtered.isEmpty()) {
            item { EmptyStateCard(message = strings.noRecords) }
        } else {
            items(filtered, key = { it.id }) { bill ->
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
