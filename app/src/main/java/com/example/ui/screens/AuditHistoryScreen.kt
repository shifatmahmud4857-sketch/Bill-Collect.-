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
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.data.BillAuditLogEntity
import com.example.ui.UiStrings
import com.example.ui.components.EmptyStateCard
import com.example.ui.components.StatusPill
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SuccessBorder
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
    logs: List<BillAuditLogEntity>,
    strings: UiStrings
) {
    val lang = strings.lang

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("audit_history_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(12.dp)
    ) {
        item {
            Text(
                text = "${strings.auditTitle} (${FormatUtils.formatCount(logs.size, lang)})",
                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                color = NavyDeep
            )
        }

        if (logs.isEmpty()) {
            item {
                EmptyStateCard(
                    message = strings.auditEmpty,
                    icon = Icons.Outlined.History
                )
            }
        } else {
            items(logs, key = { it.id }) { log ->
                val isEdit = log.action == AppConstants.ACTION_EDIT
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(16.dp),
                    color = SurfaceWhite,
                    border = BorderStroke(1.dp, if (isEdit) CardBorder else WarningBorder)
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(10.dp)
                    ) {
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween,
                            verticalAlignment = Alignment.CenterVertically
                        ) {
                            StatusPill(
                                text = if (isEdit) strings.actionEditBadge else strings.actionDeleteBadge,
                                textColor = if (isEdit) NavyDeep else WarningRose,
                                backgroundColor = if (isEdit) IceContainer else WarningContainer,
                                borderColor = if (isEdit) CardBorder else WarningBorder,
                                icon = if (isEdit) Icons.Outlined.EditNote else Icons.Outlined.DeleteOutline
                            )
                            Text(
                                text = "${FormatUtils.formatDateSlash(log.changeDate, lang)} • ${log.changeTime}",
                                style = MaterialTheme.typography.labelSmall,
                                color = TextMuted
                            )
                        }

                        // Previous Data
                        Column(
                            modifier = Modifier
                                .fillMaxWidth()
                                .background(if (isEdit) IceSoft else WarningContainer.copy(alpha = 0.6f), RoundedCornerShape(10.dp))
                                .padding(10.dp),
                            verticalArrangement = Arrangement.spacedBy(2.dp)
                        ) {
                            Text(
                                text = strings.auditOldData,
                                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                color = if (isEdit) TextSecondary else WarningRose
                            )
                            Text(
                                text = "${log.oldCustomerId}  •  ${log.oldCustomerName}",
                                style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                color = TextPrimary
                            )
                            Text(
                                text = "${log.oldAddress}  •  ${FormatUtils.formatTaka(log.oldAmount, lang)}  •  ${FormatUtils.formatDateSlash(log.oldDate, lang)}",
                                style = MaterialTheme.typography.bodySmall,
                                color = TextSecondary
                            )
                        }

                        // Updated Data (only for EDIT)
                        if (isEdit && log.newCustomerId != null) {
                            Column(
                                modifier = Modifier
                                    .fillMaxWidth()
                                    .background(SuccessContainer, RoundedCornerShape(10.dp))
                                    .padding(10.dp),
                                verticalArrangement = Arrangement.spacedBy(2.dp)
                            ) {
                                Text(
                                    text = strings.auditNewData,
                                    style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                                    color = SuccessGreen
                                )
                                Text(
                                    text = "${log.newCustomerId}  •  ${log.newCustomerName ?: ""}",
                                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold),
                                    color = TextPrimary
                                )
                                Text(
                                    text = "${log.newAddress ?: ""}  •  ${FormatUtils.formatTaka(log.newAmount ?: 0, lang)}  •  ${FormatUtils.formatDateSlash(log.newDate ?: log.oldDate, lang)}",
                                    style = MaterialTheme.typography.bodySmall,
                                    color = SuccessGreen
                                )
                            }
                        }
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}
