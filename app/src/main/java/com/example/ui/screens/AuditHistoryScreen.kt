package com.example.ui.screens

import androidx.compose.foundation.BorderStroke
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
import androidx.compose.foundation.lazy.items
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.DeleteOutline
import androidx.compose.material.icons.outlined.EditNote
import androidx.compose.material.icons.outlined.History
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableIntStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.BillAuditLogEntity
import com.example.data.ExpenseAuditLogEntity
import com.example.ui.UiStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SuccessContainer
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextMuted
import com.example.ui.theme.TextPrimary
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningBorder
import com.example.ui.theme.WarningContainer
import com.example.ui.theme.WarningRose
import com.example.util.FormatUtils

@Composable
fun AuditHistoryScreen(
    billLogs: List<BillAuditLogEntity>,
    expenseLogs: List<ExpenseAuditLogEntity>,
    strings: UiStrings
) {
    val lang = strings.lang
    var tab by remember { mutableIntStateOf(0) } // 0 = Bills, 1 = Expenses

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("audit_history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(strings.auditTitle, style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
        }
        item {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                FilterChip(
                    selected = tab == 0, onClick = { tab = 0 },
                    label = { Text("${strings.menuAllBills} (${FormatUtils.formatCount(billLogs.size, lang)})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyDeep, selectedLabelColor = Color.White, containerColor = SurfaceWhite)
                )
                FilterChip(
                    selected = tab == 1, onClick = { tab = 1 },
                    label = { Text("${strings.menuExpenses} (${FormatUtils.formatCount(expenseLogs.size, lang)})", fontWeight = FontWeight.Bold) },
                    modifier = Modifier.weight(1f),
                    colors = FilterChipDefaults.filterChipColors(selectedContainerColor = WarningRose, selectedLabelColor = Color.White, containerColor = SurfaceWhite)
                )
            }
        }

        if (tab == 0) {
            if (billLogs.isEmpty()) {
                item { EmptyStateCard(strings.auditEmpty, icon = Icons.Outlined.History) }
            } else {
                items(billLogs, key = { "bl_${it.id}" }) { log ->
                    val isEdit = log.action == AppConstants.ACTION_EDIT
                    AuditCard(
                        isEdit = isEdit, date = log.changeDate, time = log.changeTime, strings = strings,
                        oldTitle = "${log.oldCustomerId} • ${log.oldCustomerName}",
                        oldSub = "${log.oldAddress} • ${FormatUtils.formatTaka(log.oldAmount, lang)} • ${FormatUtils.formatDateSlash(log.oldDate, lang)}",
                        newTitle = if (isEdit && log.newCustomerId != null) "${log.newCustomerId} • ${log.newCustomerName ?: ""}" else null,
                        newSub = if (isEdit && log.newCustomerId != null) "${log.newAddress ?: ""} • ${FormatUtils.formatTaka(log.newAmount ?: 0, lang)} • ${FormatUtils.formatDateSlash(log.newDate ?: log.oldDate, lang)}" else null
                    )
                }
            }
        } else {
            if (expenseLogs.isEmpty()) {
                item { EmptyStateCard(strings.auditEmpty, icon = Icons.Outlined.History) }
            } else {
                items(expenseLogs, key = { "el_${it.id}" }) { log ->
                    val isEdit = log.action == AppConstants.ACTION_EDIT
                    AuditCard(
                        isEdit = isEdit, date = log.changeDate, time = log.changeTime, strings = strings,
                        oldTitle = "${log.oldCategory} • ${FormatUtils.formatTaka(log.oldAmount, lang)}",
                        oldSub = "${log.oldDescription} • ${FormatUtils.formatDateSlash(log.oldDate, lang)}",
                        newTitle = if (isEdit && log.newCategory != null) "${log.newCategory} • ${FormatUtils.formatTaka(log.newAmount ?: 0, lang)}" else null,
                        newSub = if (isEdit && log.newCategory != null) "${log.newDescription ?: ""} • ${FormatUtils.formatDateSlash(log.newDate ?: log.oldDate, lang)}" else null
                    )
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun AuditCard(
    isEdit: Boolean,
    date: String,
    time: String,
    strings: UiStrings,
    oldTitle: String,
    oldSub: String,
    newTitle: String?,
    newSub: String?
) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, if (isEdit) CardBorder else WarningBorder)) {
        Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
            Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.SpaceBetween, verticalAlignment = Alignment.CenterVertically) {
                StatusPill(
                    text = if (isEdit) strings.actionEditBadge else strings.actionDeleteBadge,
                    textColor = if (isEdit) NavyDeep else WarningRose,
                    backgroundColor = if (isEdit) IceContainer else WarningContainer,
                    borderColor = if (isEdit) CardBorder else WarningBorder,
                    icon = if (isEdit) Icons.Outlined.EditNote else Icons.Outlined.DeleteOutline
                )
                Text("${FormatUtils.formatDateSlash(date, strings.lang)} • $time", style = MaterialTheme.typography.labelSmall, color = TextMuted)
            }
            Column(modifier = Modifier.fillMaxWidth().background(if (isEdit) IceSoft else WarningContainer.copy(alpha = 0.6f), RoundedCornerShape(10.dp)).padding(10.dp)) {
                Text(strings.auditOldData, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = if (isEdit) TextSecondary else WarningRose)
                Text(oldTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                Text(oldSub, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
            }
            if (newTitle != null && newSub != null) {
                Column(modifier = Modifier.fillMaxWidth().background(SuccessContainer, RoundedCornerShape(10.dp)).padding(10.dp)) {
                    Text(strings.auditNewData, style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = SuccessGreen)
                    Text(newTitle, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = TextPrimary)
                    Text(newSub, style = MaterialTheme.typography.bodySmall, color = SuccessGreen)
                }
            }
        }
    }
}
