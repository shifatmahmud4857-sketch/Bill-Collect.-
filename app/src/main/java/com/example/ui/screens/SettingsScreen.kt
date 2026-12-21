package com.example.ui.screens

import android.Manifest
import android.os.Build
import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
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
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.NotificationsActive
import androidx.compose.material.icons.outlined.Restore
import androidx.compose.material.icons.outlined.Schedule
import androidx.compose.material.icons.outlined.Security
import androidx.compose.material.icons.outlined.Share
import androidx.compose.material.icons.outlined.TableView
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.FilterChip
import androidx.compose.material3.FilterChipDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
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
import androidx.compose.ui.text.input.KeyboardType
import androidx.compose.ui.text.input.PasswordVisualTransformation
import androidx.compose.ui.unit.dp
import com.example.data.AppConstants
import com.example.ui.UiStrings
import com.example.ui.components.rememberShowTimePicker
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.IceSoft
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SuccessGreen
import com.example.ui.theme.SurfaceWhite
import com.example.ui.theme.TextSecondary
import com.example.ui.theme.WarningRose
import com.example.util.AppLanguage
import com.example.util.FormatUtils

@Composable
fun SettingsScreen(
    language: AppLanguage,
    pinEnabled: Boolean,
    autoLockDurationMs: Long,
    lockOnBackground: Boolean,
    remindersEnabled: Boolean,
    reminderHour: Int,
    reminderMinute: Int,
    totalBillsCount: Int,
    totalExpensesCount: Int,
    totalLogsCount: Int,
    strings: UiStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onSetPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onVerifyCurrentPin: (String) -> Boolean,
    onSetAutoLockDuration: (Long) -> Unit,
    onSetLockOnBackground: (Boolean) -> Unit,
    onLockNow: () -> Unit,
    onSetRemindersEnabled: (Boolean) -> Unit,
    onSetReminderTime: (Int, Int) -> Unit,
    onTestNotification: () -> Unit,
    onOpenAuditHistory: () -> Unit,
    onExportJsonBackup: (android.net.Uri) -> Unit,
    onRestoreJsonBackup: (android.net.Uri, Boolean) -> Unit,
    onExportCsv: (android.net.Uri) -> Unit,
    onShareCsv: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var isChangingPin by remember { mutableStateOf(false) }
    var showDisablePinDialog by remember { mutableStateOf(false) }
    var showCustomTimeoutDialog by remember { mutableStateOf(false) }
    var customMinutesInput by remember { mutableStateOf((autoLockDurationMs / 60_000L).toString()) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val notificationPermissionLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.RequestPermission()
    ) { granted ->
        if (granted) onTestNotification()
    }

    val openReminderTimePicker = rememberShowTimePicker(reminderHour, reminderMinute) { h, m ->
        onSetReminderTime(h, m)
    }

    val jsonSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("application/json")) { uri ->
        if (uri != null) onExportJsonBackup(uri)
    }
    val jsonOpenLauncher = rememberLauncherForActivityResult(ActivityResultContracts.OpenDocument()) { uri ->
        if (uri != null) pendingRestoreUri = uri
    }
    val csvSaveLauncher = rememberLauncherForActivityResult(ActivityResultContracts.CreateDocument("text/csv")) { uri ->
        if (uri != null) onExportCsv(uri)
    }

    if (showPinDialog) {
        PinSetupDialog(isChange = isChangingPin, strings = strings, onVerifyCurrent = onVerifyCurrentPin, onDismiss = { showPinDialog = false }) { newPin ->
            onSetPin(newPin); showPinDialog = false
        }
    }
    if (showDisablePinDialog) {
        DisablePinDialog(strings = strings, onVerifyCurrent = onVerifyCurrentPin, onDismiss = { showDisablePinDialog = false }) {
            onDisablePin(); showDisablePinDialog = false
        }
    }
    if (showCustomTimeoutDialog) {
        AlertDialog(
            onDismissRequest = { showCustomTimeoutDialog = false },
            title = { Text(if (language == AppLanguage.BANGLA) "কাস্টম অটো লক সময় (মিনিট)" else "Custom Auto-Lock (minutes)", fontWeight = FontWeight.Bold, color = NavyDeep) },
            text = {
                OutlinedTextField(
                    value = customMinutesInput,
                    onValueChange = { customMinutesInput = it.filter { c -> c.isDigit() } },
                    label = { Text(if (language == AppLanguage.BANGLA) "মিনিট (যেমন: 45)" else "Minutes (e.g. 45)") },
                    singleLine = true,
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.Number),
                    modifier = Modifier.fillMaxWidth()
                )
            },
            confirmButton = {
                Button(onClick = {
                    val mins = customMinutesInput.toLongOrNull()?.coerceIn(1L, 1440L) ?: 60L
                    onSetAutoLockDuration(mins * 60_000L)
                    showCustomTimeoutDialog = false
                }, colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)) { Text(strings.save, color = Color.White) }
            },
            dismissButton = { TextButton(onClick = { showCustomTimeoutDialog = false }) { Text(strings.cancel) } },
            containerColor = SurfaceWhite
        )
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = { Text(if (language == AppLanguage.BANGLA) "ব্যাকআপ রিস্টোর পদ্ধতি" else "Restore Mode", fontWeight = FontWeight.Bold, color = NavyDeep) },
            text = {
                Text(if (language == AppLanguage.BANGLA) "বর্তমান সব ডাটা প্রতিস্থাপন করবেন নাকি যুক্ত (Merge) করবেন?" else "Replace existing data or merge with current records?")
            },
            confirmButton = {
                Button(onClick = { onRestoreJsonBackup(uri, true); pendingRestoreUri = null }, colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)) {
                    Text(if (language == AppLanguage.BANGLA) "প্রতিস্থাপন" else "Replace All", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(onClick = { onRestoreJsonBackup(uri, false); pendingRestoreUri = null }) {
                    Text(if (language == AppLanguage.BANGLA) "যুক্ত (Merge)" else "Merge", color = NavyDeep)
                }
            },
            containerColor = SurfaceWhite
        )
    }

    LazyColumn(
        modifier = Modifier.fillMaxSize().testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language
        item {
            SettingsCard(strings.settingsLanguage, Icons.Outlined.Language) {
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(10.dp)) {
                    FilterChip(selected = language == AppLanguage.BANGLA, onClick = { onLanguageChange(AppLanguage.BANGLA) }, label = { Text("বাংলা (Bangla)", fontWeight = FontWeight.Bold) }, modifier = Modifier.weight(1f), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyDeep, selectedLabelColor = Color.White))
                    FilterChip(selected = language == AppLanguage.ENGLISH, onClick = { onLanguageChange(AppLanguage.ENGLISH) }, label = { Text("English", fontWeight = FontWeight.Bold) }, modifier = Modifier.weight(1f), colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyDeep, selectedLabelColor = Color.White))
                }
            }
        }

        // Reminders & Notifications
        item {
            SettingsCard(strings.settingsReminders, Icons.Outlined.NotificationsActive) {
                Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                    Text(strings.settingsReminderEnable, style = MaterialTheme.typography.bodyMedium, color = NavyDeep, modifier = Modifier.weight(1f))
                    Switch(checked = remindersEnabled, onCheckedChange = onSetRemindersEnabled)
                }
                if (remindersEnabled) {
                    OutlinedButton(onClick = openReminderTimePicker, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Outlined.Schedule, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text("${strings.settingsReminderTime}: ${FormatUtils.formatHourMinute(reminderHour, reminderMinute)}", color = NavyDeep, fontWeight = FontWeight.Bold)
                    }
                    Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                            OutlinedButton(
                                onClick = { notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS) },
                                modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)
                            ) { Text(strings.settingsPermissionGrant, style = MaterialTheme.typography.labelMedium, color = NavyDeep) }
                        }
                        Button(
                            onClick = {
                                if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                                    notificationPermissionLauncher.launch(Manifest.permission.POST_NOTIFICATIONS)
                                } else onTestNotification()
                            },
                            modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = SkyBlue), shape = RoundedCornerShape(12.dp)
                        ) { Text(strings.settingsTestNotification, color = Color.White, style = MaterialTheme.typography.labelMedium) }
                    }
                }
            }
        }

        // App Lock & Auto-Lock (4-6 digits, 10/15/30/60/Custom, Lock on Background)
        item {
            SettingsCard(strings.settingsSecurity, Icons.Outlined.Security) {
                Text(if (pinEnabled) strings.settingsPinStatusOn else strings.settingsPinStatusOff, style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium), color = if (pinEnabled) SuccessGreen else TextSecondary)
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    Button(onClick = { isChangingPin = pinEnabled; showPinDialog = true }, modifier = Modifier.weight(1f), colors = ButtonDefaults.buttonColors(containerColor = NavyDeep), shape = RoundedCornerShape(12.dp)) {
                        Text(if (pinEnabled) strings.settingsChangePin else strings.settingsSetPin, color = Color.White, fontWeight = FontWeight.Bold)
                    }
                    if (pinEnabled) {
                        OutlinedButton(onClick = { showDisablePinDialog = true }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                            Text(strings.settingsDisablePin, color = WarningRose, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }
                if (pinEnabled) {
                    Row(modifier = Modifier.fillMaxWidth(), verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.SpaceBetween) {
                        Text(strings.settingsLockOnBg, style = MaterialTheme.typography.bodySmall, color = NavyDeep, modifier = Modifier.weight(1f))
                        Switch(checked = lockOnBackground, onCheckedChange = onSetLockOnBackground)
                    }
                    Text(strings.settingsAutoLockTime, style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold), color = NavyDeep)
                    val options = listOf(
                        10L * 60_000L to "10m",
                        15L * 60_000L to "15m",
                        30L * 60_000L to "30m",
                        60L * 60_000L to "60m"
                    )
                    Row(modifier = Modifier.fillMaxWidth().horizontalScroll(rememberScrollState()), horizontalArrangement = Arrangement.spacedBy(6.dp)) {
                        options.forEach { (ms, lbl) ->
                            FilterChip(selected = autoLockDurationMs == ms, onClick = { onSetAutoLockDuration(ms) }, label = { Text(lbl) }, colors = FilterChipDefaults.filterChipColors(selectedContainerColor = SkyBlue, selectedLabelColor = Color.White))
                        }
                        val isCustom = options.none { it.first == autoLockDurationMs }
                        FilterChip(
                            selected = isCustom,
                            onClick = { customMinutesInput = (autoLockDurationMs / 60_000L).toString(); showCustomTimeoutDialog = true },
                            label = { Text(if (isCustom) "${autoLockDurationMs / 60_000L}m" else "Custom") },
                            colors = FilterChipDefaults.filterChipColors(selectedContainerColor = NavyDeep, selectedLabelColor = Color.White)
                        )
                    }
                    OutlinedButton(onClick = onLockNow, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), border = BorderStroke(1.dp, NavyDeep)) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.settingsLockNow, color = NavyDeep, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Database Backup & Export
        item {
            SettingsCard(strings.settingsBackup, Icons.Outlined.Backup) {
                Row(modifier = Modifier.fillMaxWidth().background(IceSoft, RoundedCornerShape(10.dp)).padding(horizontal = 12.dp, vertical = 8.dp), horizontalArrangement = Arrangement.SpaceBetween) {
                    Text("${strings.navHome}: ${FormatUtils.formatCount(totalBillsCount, language)}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                    Text("${strings.navExpense}: ${FormatUtils.formatCount(totalExpensesCount, language)}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = WarningRose)
                    Text("Audit: ${FormatUtils.formatCount(totalLogsCount, language)}", style = MaterialTheme.typography.labelSmall.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                }
                Button(onClick = { jsonSaveLauncher.launch("BillCollect_Backup_${FormatUtils.todayIso()}.json") }, modifier = Modifier.fillMaxWidth(), colors = ButtonDefaults.buttonColors(containerColor = NavyDeep), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsExportJson, color = Color.White, fontWeight = FontWeight.Bold)
                }
                OutlinedButton(onClick = { jsonOpenLauncher.launch(arrayOf("application/json", "text/*", "*/*")) }, modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp)) {
                    Icon(Icons.Outlined.Restore, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsRestoreJson, color = NavyDeep, fontWeight = FontWeight.Bold)
                }
                Row(modifier = Modifier.fillMaxWidth(), horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                    OutlinedButton(onClick = { csvSaveLauncher.launch("BillCollect_${FormatUtils.todayIso()}.csv") }, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Outlined.TableView, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsExportCsv, color = SuccessGreen, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(onClick = onShareCsv, modifier = Modifier.weight(1f), shape = RoundedCornerShape(12.dp)) {
                        Icon(Icons.Outlined.Share, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsShareCsv, color = SkyBlue, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        item {
            Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(16.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
                TextButton(onClick = onOpenAuditHistory, modifier = Modifier.fillMaxWidth().padding(vertical = 6.dp)) {
                    Icon(Icons.Outlined.History, contentDescription = null, tint = NavyDeep)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsAuditButton, color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            }
        }

        item {
            SettingsCard(strings.settingsDevInfo, Icons.Outlined.Info) {
                Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(12.dp), color = IceContainer) {
                    Column(modifier = Modifier.padding(14.dp), verticalArrangement = Arrangement.spacedBy(4.dp)) {
                        Text(AppConstants.APP_NAME, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        Text("${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME}", style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                        Text(AppConstants.DEVELOPER_LOCATION, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                        Text("Contact: ${AppConstants.DEVELOPER_CONTACT}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = SkyBlue)
                    }
                }
            }
        }
        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SettingsCard(title: String, icon: androidx.compose.ui.graphics.vector.ImageVector, content: @Composable () -> Unit) {
    Surface(modifier = Modifier.fillMaxWidth(), shape = RoundedCornerShape(18.dp), color = SurfaceWhite, border = BorderStroke(1.dp, CardBorder)) {
        Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
            Row(verticalAlignment = Alignment.CenterVertically, horizontalArrangement = Arrangement.spacedBy(8.dp)) {
                Icon(icon, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                Text(title, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
            }
            content()
        }
    }
}

@Composable
private fun PinSetupDialog(isChange: Boolean, strings: UiStrings, onVerifyCurrent: (String) -> Boolean, onDismiss: () -> Unit, onPinSaved: (String) -> Unit) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(if (isChange) strings.settingsChangePin else strings.settingsSetPin, fontWeight = FontWeight.Bold, color = NavyDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isChange) {
                    OutlinedTextField(
                        value = oldPin, onValueChange = { if (it.length <= 6) oldPin = it.filter { c -> c.isDigit() } },
                        label = { Text(if (strings.lang == AppLanguage.BANGLA) "বর্তমান PIN" else "Current PIN") },
                        visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = newPin, onValueChange = { if (it.length <= 6) newPin = it.filter { c -> c.isDigit() } },
                    label = { Text(if (strings.lang == AppLanguage.BANGLA) "নতুন ৪-৬ ডিজিটের PIN" else "New 4–6 digit PIN") },
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin, onValueChange = { if (it.length <= 6) confirmPin = it.filter { c -> c.isDigit() } },
                    label = { Text(if (strings.lang == AppLanguage.BANGLA) "PIN পুনরায় লিখুন" else "Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = {
                when {
                    isChange && !onVerifyCurrent(oldPin) -> error = strings.pinWrongError
                    newPin.length !in 4..6 -> error = strings.pinLockSubtitle
                    newPin != confirmPin -> error = strings.pinMismatchError
                    else -> onPinSaved(newPin)
                }
            }, colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)) { Text(strings.save, color = Color.White) }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) } },
        containerColor = SurfaceWhite
    )
}

@Composable
private fun DisablePinDialog(strings: UiStrings, onVerifyCurrent: (String) -> Boolean, onDismiss: () -> Unit, onDisabled: () -> Unit) {
    var currentPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.settingsDisablePin, fontWeight = FontWeight.Bold, color = NavyDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentPin, onValueChange = { if (it.length <= 6) currentPin = it.filter { c -> c.isDigit() } },
                    label = { Text(strings.pinLockSubtitle) },
                    visualTransformation = PasswordVisualTransformation(), keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword), singleLine = true, modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(onClick = { if (onVerifyCurrent(currentPin)) onDisabled() else error = strings.pinWrongError }, colors = ButtonDefaults.buttonColors(containerColor = WarningRose)) {
                Text(strings.confirmDelete, color = Color.White)
            }
        },
        dismissButton = { TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) } },
        containerColor = SurfaceWhite
    )
}
