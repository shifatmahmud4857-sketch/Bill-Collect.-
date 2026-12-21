package com.example.ui.components

import android.app.TimePickerDialog
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.CalendarToday
import androidx.compose.material.icons.outlined.Delete
import androidx.compose.material.icons.outlined.Edit
import androidx.compose.material.icons.outlined.LocationOn
import androidx.compose.material.icons.outlined.Notes
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.WarningAmber
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material3.Checkbox
import androidx.compose.material3.CheckboxDefaults
import androidx.compose.material3.DatePicker
import androidx.compose.material3.DatePickerDialog
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.rememberDatePickerState
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.LocalContext
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextAlign
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.ExpenseEntity
import com.example.ui.UiStrings
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.PendingAmber
import com.example.ui.theme.PendingBorder
import com.example.ui.theme.PendingContainer
import com.example.ui.theme.SkyBlue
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
fun DeveloperFooter(
    modifier: Modifier = Modifier,
    darkStyle: Boolean = false
) {
    val bgColor = if (darkStyle) NavyDeep else SurfaceWhite
    val borderColor = if (darkStyle) Color.White.copy(alpha = 0.14f) else CardBorder
    val primaryColor = if (darkStyle) Color.White else NavyDeep
    val secondaryColor = if (darkStyle) Color(0xFFBAE6FD) else TextSecondary

    Surface(
        modifier = modifier.fillMaxWidth(),
        color = bgColor,
        border = BorderStroke(0.8.dp, borderColor)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(horizontal = 10.dp, vertical = 4.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Text(
                text = "${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME}",
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                color = primaryColor,
                maxLines = 1
            )
            Text(
                text = "${AppConstants.DEVELOPER_LOCATION}  •  Contact: ${AppConstants.DEVELOPER_CONTACT}",
                style = MaterialTheme.typography.labelSmall.copy(fontSize = 10.sp),
                color = secondaryColor,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
        }
    }
}

@Composable
fun StatMetricCard(
    title: String,
    value: String,
    icon: ImageVector,
    modifier: Modifier = Modifier,
    accentColor: Color = SkyBlue,
    containerColor: Color = IceContainer,
    subtitle: String? = null,
    onClick: (() -> Unit)? = null
) {
    val cardModifier = if (onClick != null) modifier.clickable(onClick = onClick) else modifier
    Surface(
        modifier = cardModifier,
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(12.dp)
        ) {
            Box(
                modifier = Modifier
                    .size(34.dp)
                    .clip(RoundedCornerShape(10.dp))
                    .background(containerColor),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = accentColor, modifier = Modifier.size(19.dp))
            }
            Spacer(modifier = Modifier.height(8.dp))
            Text(
                text = value,
                style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold, fontSize = 17.5.sp),
                color = TextPrimary,
                maxLines = 1,
                overflow = TextOverflow.Ellipsis
            )
            Spacer(modifier = Modifier.height(1.dp))
            Text(
                text = title,
                style = MaterialTheme.typography.bodySmall.copy(fontSize = 11.5.sp),
                color = TextSecondary,
                maxLines = 2,
                overflow = TextOverflow.Ellipsis
            )
            if (!subtitle.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(2.dp))
                Text(
                    text = subtitle,
                    style = MaterialTheme.typography.labelSmall,
                    color = accentColor,
                    maxLines = 1,
                    overflow = TextOverflow.Ellipsis
                )
            }
        }
    }
}

@Composable
fun StatusPill(
    text: String,
    textColor: Color,
    backgroundColor: Color,
    borderColor: Color,
    icon: ImageVector? = null,
    modifier: Modifier = Modifier
) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(999.dp),
        color = backgroundColor,
        border = BorderStroke(0.8.dp, borderColor)
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp),
            verticalAlignment = Alignment.CenterVertically,
            horizontalArrangement = Arrangement.spacedBy(4.dp)
        ) {
            if (icon != null) {
                Icon(icon, contentDescription = null, tint = textColor, modifier = Modifier.size(12.dp))
            }
            Text(
                text = text,
                style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.SemiBold),
                color = textColor,
                maxLines = 1
            )
        }
    }
}

@Composable
fun SectionHeader(
    title: String,
    modifier: Modifier = Modifier,
    actionText: String? = null,
    onActionClick: (() -> Unit)? = null
) {
    Row(
        modifier = modifier.fillMaxWidth(),
        horizontalArrangement = Arrangement.SpaceBetween,
        verticalAlignment = Alignment.CenterVertically
    ) {
        Text(
            text = title,
            style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
            color = NavyDeep
        )
        if (actionText != null && onActionClick != null) {
            TextButton(onClick = onActionClick) {
                Text(
                    text = actionText,
                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.SemiBold),
                    color = SkyBlue
                )
            }
        }
    }
}

@Composable
fun EmptyStateCard(
    message: String,
    modifier: Modifier = Modifier,
    hint: String? = null,
    icon: ImageVector = Icons.Rounded.ReceiptLong
) {
    Surface(
        modifier = modifier.fillMaxWidth(),
        shape = RoundedCornerShape(18.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(vertical = 28.dp, horizontal = 20.dp),
            horizontalAlignment = Alignment.CenterHorizontally
        ) {
            Box(
                modifier = Modifier
                    .size(52.dp)
                    .clip(CircleShape)
                    .background(IceSoft),
                contentAlignment = Alignment.Center
            ) {
                Icon(icon, contentDescription = null, tint = NavyMid.copy(alpha = 0.6f), modifier = Modifier.size(26.dp))
            }
            Spacer(modifier = Modifier.height(10.dp))
            Text(
                text = message,
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary,
                textAlign = TextAlign.Center
            )
            if (!hint.isNullOrBlank()) {
                Spacer(modifier = Modifier.height(4.dp))
                Text(text = hint, style = MaterialTheme.typography.bodySmall, color = TextMuted, textAlign = TextAlign.Center)
            }
        }
    }
}

@Composable
fun BillRecordCard(
    bill: BillEntity,
    strings: UiStrings,
    onToggleHandover: () -> Unit,
    onCustomerClick: () -> Unit,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = strings.lang
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("bill_card_${bill.customerId}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, if (bill.isDuplicate) WarningBorder else CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = NavyDeep,
                    modifier = Modifier.clickable(onClick = onCustomerClick)
                ) {
                    Text(
                        text = bill.customerId,
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = Color.White,
                        modifier = Modifier.padding(horizontal = 9.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.width(10.dp))
                Column(modifier = Modifier.weight(1f).clickable(onClick = onCustomerClick)) {
                    Text(
                        text = bill.customerName,
                        style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.Bold),
                        color = TextPrimary,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis
                    )
                    Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(3.dp)) {
                        Icon(Icons.Outlined.LocationOn, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(13.dp))
                        Text(
                            text = bill.address,
                            style = MaterialTheme.typography.bodySmall,
                            color = TextSecondary,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                    }
                }
                Spacer(modifier = Modifier.width(8.dp))
                Column(horizontalAlignment = Alignment.End) {
                    Text(
                        text = FormatUtils.formatTaka(bill.amount, lang),
                        style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                    if (bill.previousBillAmount > 0) {
                        Text(
                            text = "${strings.formPreviousBill.take(10)}: ${FormatUtils.formatTaka(bill.previousBillAmount, lang)}",
                            style = MaterialTheme.typography.labelSmall,
                            color = TextMuted
                        )
                    }
                }
            }

            Spacer(modifier = Modifier.height(6.dp))

            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.spacedBy(6.dp)
            ) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                Text(
                    text = "${FormatUtils.formatDateSlash(bill.collectionDate, lang)} • ${FormatUtils.formatTimeDisplay(bill.collectionTimeMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted
                )
                Spacer(modifier = Modifier.weight(1f))
                StatusPill(
                    text = "${strings.formPrevPayStatus.take(9)}: ${if (bill.previousPaymentStatus) strings.yesLabel else strings.noLabel}",
                    textColor = if (bill.previousPaymentStatus) SuccessGreen else PendingAmber,
                    backgroundColor = if (bill.previousPaymentStatus) SuccessContainer else PendingContainer,
                    borderColor = if (bill.previousPaymentStatus) SuccessBorder else PendingBorder
                )
                if (bill.isDuplicate) {
                    StatusPill(
                        text = strings.duplicateTag,
                        textColor = WarningRose,
                        backgroundColor = WarningContainer,
                        borderColor = WarningBorder,
                        icon = Icons.Outlined.WarningAmber
                    )
                }
            }

            Spacer(modifier = Modifier.height(4.dp))

            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Row(
                    modifier = Modifier
                        .weight(1f)
                        .clip(RoundedCornerShape(10.dp))
                        .clickable(onClick = onToggleHandover)
                        .padding(end = 8.dp),
                    verticalAlignment = Alignment.CenterVertically
                ) {
                    Checkbox(
                        checked = bill.isHandedOver,
                        onCheckedChange = { onToggleHandover() },
                        colors = CheckboxDefaults.colors(checkedColor = SuccessGreen, uncheckedColor = PendingAmber)
                    )
                    StatusPill(
                        text = if (bill.isHandedOver) strings.handedOver else strings.pendingHandover,
                        textColor = if (bill.isHandedOver) SuccessGreen else PendingAmber,
                        backgroundColor = if (bill.isHandedOver) SuccessContainer else PendingContainer,
                        borderColor = if (bill.isHandedOver) SuccessBorder else PendingBorder,
                        icon = if (bill.isHandedOver) Icons.Rounded.CheckCircle else Icons.Outlined.Schedule
                    )
                }
                IconButton(onClick = onEditClick, modifier = Modifier.testTag("edit_bill_${bill.id}")) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.edit, tint = NavyMid, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDeleteClick, modifier = Modifier.testTag("delete_bill_${bill.id}")) {
                    Icon(Icons.Outlined.Delete, contentDescription = strings.delete, tint = WarningRose, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@Composable
fun ExpenseRecordCard(
    expense: ExpenseEntity,
    strings: UiStrings,
    onEditClick: () -> Unit,
    onDeleteClick: () -> Unit,
    modifier: Modifier = Modifier
) {
    val lang = strings.lang
    Surface(
        modifier = modifier
            .fillMaxWidth()
            .testTag("expense_card_${expense.id}"),
        shape = RoundedCornerShape(16.dp),
        color = SurfaceWhite,
        border = BorderStroke(1.dp, CardBorder)
    ) {
        Column(
            modifier = Modifier
                .fillMaxWidth()
                .padding(start = 14.dp, end = 6.dp, top = 12.dp, bottom = 6.dp)
        ) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(end = 8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Surface(
                    shape = RoundedCornerShape(8.dp),
                    color = WarningContainer,
                    border = BorderStroke(0.7.dp, WarningBorder)
                ) {
                    Text(
                        text = expense.category,
                        style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold),
                        color = WarningRose,
                        maxLines = 1,
                        overflow = TextOverflow.Ellipsis,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                    )
                }
                Spacer(modifier = Modifier.weight(1f))
                Text(
                    text = FormatUtils.formatTaka(expense.amount, lang),
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = WarningRose
                )
            }
            Spacer(modifier = Modifier.height(6.dp))
            Text(
                text = expense.description.ifBlank { expense.category },
                style = MaterialTheme.typography.titleSmall.copy(fontWeight = FontWeight.SemiBold),
                color = TextPrimary
            )
            if (expense.note.isNotBlank()) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.spacedBy(4.dp)
                ) {
                    Icon(Icons.Outlined.Notes, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                    Text(text = expense.note, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                }
            }
            Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically) {
                Icon(Icons.Outlined.CalendarToday, contentDescription = null, tint = TextMuted, modifier = Modifier.size(13.dp))
                Spacer(modifier = Modifier.width(4.dp))
                Text(
                    text = "${FormatUtils.formatDateSlash(expense.expenseDate, lang)} • ${FormatUtils.formatTimeDisplay(expense.expenseTimeMillis)}",
                    style = MaterialTheme.typography.labelSmall,
                    color = TextMuted,
                    modifier = Modifier.weight(1f)
                )
                IconButton(onClick = onEditClick) {
                    Icon(Icons.Outlined.Edit, contentDescription = strings.edit, tint = NavyMid, modifier = Modifier.size(20.dp))
                }
                IconButton(onClick = onDeleteClick) {
                    Icon(Icons.Outlined.Delete, contentDescription = strings.delete, tint = WarningRose, modifier = Modifier.size(20.dp))
                }
            }
        }
    }
}

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillDatePickerModal(
    initialIsoDate: String,
    confirmText: String,
    dismissText: String,
    onDateSelected: (String) -> Unit,
    onDismiss: () -> Unit
) {
    val state = rememberDatePickerState(
        initialSelectedDateMillis = FormatUtils.pickerUtcMillisFromIsoDate(initialIsoDate)
    )
    DatePickerDialog(
        onDismissRequest = onDismiss,
        confirmButton = {
            TextButton(
                onClick = {
                    val millis = state.selectedDateMillis
                    if (millis != null) onDateSelected(FormatUtils.isoDateFromPickerUtcMillis(millis))
                    onDismiss()
                }
            ) { Text(confirmText, fontWeight = FontWeight.Bold, color = NavyDeep) }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(dismissText, color = TextSecondary) }
        }
    ) {
        DatePicker(state = state)
    }
}

@Composable
fun rememberShowTimePicker(
    hour: Int,
    minute: Int,
    onTimePicked: (Int, Int) -> Unit
): () -> Unit {
    val context = LocalContext.current
    return {
        TimePickerDialog(
            context,
            { _, selectedHour, selectedMinute -> onTimePicked(selectedHour, selectedMinute) },
            hour,
            minute,
            false
        ).show()
    }
}
