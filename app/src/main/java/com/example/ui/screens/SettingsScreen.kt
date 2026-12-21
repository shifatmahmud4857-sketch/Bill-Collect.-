package com.example.ui.screens

import androidx.activity.compose.rememberLauncherForActivityResult
import androidx.activity.result.contract.ActivityResultContracts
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
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.lazy.LazyColumn
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.text.KeyboardOptions
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.Backup
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Info
import androidx.compose.material.icons.outlined.Language
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.Restore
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
    totalBillsCount: Int,
    totalLogsCount: Int,
    strings: UiStrings,
    onLanguageChange: (AppLanguage) -> Unit,
    onSetPin: (String) -> Unit,
    onDisablePin: () -> Unit,
    onVerifyCurrentPin: (String) -> Boolean,
    onSetAutoLockDuration: (Long) -> Unit,
    onLockNow: () -> Unit,
    onOpenAuditHistory: () -> Unit,
    onExportJsonBackup: (android.net.Uri) -> Unit,
    onRestoreJsonBackup: (android.net.Uri, Boolean) -> Unit,
    onExportCsv: (android.net.Uri) -> Unit,
    onShareCsv: () -> Unit
) {
    var showPinDialog by remember { mutableStateOf(false) }
    var isChangingPin by remember { mutableStateOf(false) }
    var showDisablePinDialog by remember { mutableStateOf(false) }
    var pendingRestoreUri by remember { mutableStateOf<android.net.Uri?>(null) }

    val jsonSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("application/json")
    ) { uri -> if (uri != null) onExportJsonBackup(uri) }

    val jsonOpenLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.OpenDocument()
    ) { uri -> if (uri != null) pendingRestoreUri = uri }

    val csvSaveLauncher = rememberLauncherForActivityResult(
        contract = ActivityResultContracts.CreateDocument("text/csv")
    ) { uri -> if (uri != null) onExportCsv(uri) }

    if (showPinDialog) {
        PinSetupDialog(
            isChange = isChangingPin,
            strings = strings,
            onVerifyCurrent = onVerifyCurrentPin,
            onDismiss = { showPinDialog = false },
            onPinSaved = { newPin ->
                onSetPin(newPin)
                showPinDialog = false
            }
        )
    }

    if (showDisablePinDialog) {
        DisablePinDialog(
            strings = strings,
            onVerifyCurrent = onVerifyCurrentPin,
            onDismiss = { showDisablePinDialog = false },
            onDisabled = {
                onDisablePin()
                showDisablePinDialog = false
            }
        )
    }

    pendingRestoreUri?.let { uri ->
        AlertDialog(
            onDismissRequest = { pendingRestoreUri = null },
            title = {
                Text(
                    if (language == AppLanguage.BANGLA) "ব্যাকআপ রিস্টোর পদ্ধতি" else "Restore Backup Mode",
                    fontWeight = FontWeight.Bold,
                    color = NavyDeep
                )
            },
            text = {
                Text(
                    if (language == AppLanguage.BANGLA) {
                        "বর্তমান সব ডাটা মুছে ব্যাকআপ দিয়ে প্রতিস্থাপন করতে চান, নাকি বিদ্যমান ডাটার সাথে যুক্ত করতে চান?"
                    } else {
                        "Replace all existing data with this backup, or merge it with current records?"
                    }
                )
            },
            confirmButton = {
                Button(
                    onClick = {
                        onRestoreJsonBackup(uri, true)
                        pendingRestoreUri = null
                    },
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
                ) {
                    Text(if (language == AppLanguage.BANGLA) "প্রতিস্থাপন করুন" else "Replace All", color = Color.White)
                }
            },
            dismissButton = {
                OutlinedButton(
                    onClick = {
                        onRestoreJsonBackup(uri, false)
                        pendingRestoreUri = null
                    }
                ) {
                    Text(if (language == AppLanguage.BANGLA) "যুক্ত করুন (Merge)" else "Merge", color = NavyDeep)
                }
            },
            containerColor = SurfaceWhite
        )
    }

    LazyColumn(
        modifier = Modifier
            .fillMaxSize()
            .testTag("settings_screen"),
        contentPadding = PaddingValues(16.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Language Card
        item {
            SettingsCard(title = strings.settingsLanguage, icon = Icons.Outlined.Language) {
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(10.dp)
                ) {
                    FilterChip(
                        selected = language == AppLanguage.BANGLA,
                        onClick = { onLanguageChange(AppLanguage.BANGLA) },
                        label = { Text("বাংলা (Bangla)", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyDeep,
                            selectedLabelColor = Color.White
                        )
                    )
                    FilterChip(
                        selected = language == AppLanguage.ENGLISH,
                        onClick = { onLanguageChange(AppLanguage.ENGLISH) },
                        label = { Text("English", fontWeight = FontWeight.Bold) },
                        modifier = Modifier.weight(1f),
                        colors = FilterChipDefaults.filterChipColors(
                            selectedContainerColor = NavyDeep,
                            selectedLabelColor = Color.White
                        )
                    )
                }
            }
        }

        // Security & Auto-Lock Card
        item {
            SettingsCard(title = strings.settingsSecurity, icon = Icons.Outlined.Security) {
                Text(
                    text = if (pinEnabled) strings.settingsPinStatusOn else strings.settingsPinStatusOff,
                    style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.Medium),
                    color = if (pinEnabled) SuccessGreen else TextSecondary
                )

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Button(
                        onClick = {
                            isChangingPin = pinEnabled
                            showPinDialog = true
                        },
                        modifier = Modifier.weight(1f),
                        colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Text(
                            text = if (pinEnabled) strings.settingsChangePin else strings.settingsSetPin,
                            color = Color.White,
                            fontWeight = FontWeight.Bold
                        )
                    }
                    if (pinEnabled) {
                        OutlinedButton(
                            onClick = { showDisablePinDialog = true },
                            modifier = Modifier.weight(1f),
                            shape = RoundedCornerShape(12.dp)
                        ) {
                            Text(strings.settingsDisablePin, color = WarningRose, fontWeight = FontWeight.SemiBold)
                        }
                    }
                }

                if (pinEnabled) {
                    Text(
                        text = strings.settingsAutoLockTime,
                        style = MaterialTheme.typography.labelLarge.copy(fontWeight = FontWeight.SemiBold),
                        color = NavyDeep
                    )
                    val options = listOf(
                        Pair(5L * 60L * 1000L, if (language == AppLanguage.BANGLA) "৫ মিনিট" else "5 min"),
                        Pair(15L * 60L * 1000L, if (language == AppLanguage.BANGLA) "১৫ মিনিট" else "15 min"),
                        Pair(30L * 60L * 1000L, if (language == AppLanguage.BANGLA) "৩০ মিনিট" else "30 min"),
                        Pair(60L * 60L * 1000L, if (language == AppLanguage.BANGLA) "১ ঘণ্টা" else "1 hour")
                    )
                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(6.dp)
                    ) {
                        options.forEach { (ms, label) ->
                            FilterChip(
                                selected = autoLockDurationMs == ms,
                                onClick = { onSetAutoLockDuration(ms) },
                                label = { Text(label, style = MaterialTheme.typography.labelSmall) },
                                colors = FilterChipDefaults.filterChipColors(
                                    selectedContainerColor = SkyBlue,
                                    selectedLabelColor = Color.White
                                )
                            )
                        }
                    }

                    OutlinedButton(
                        onClick = onLockNow,
                        modifier = Modifier.fillMaxWidth(),
                        shape = RoundedCornerShape(12.dp),
                        border = BorderStroke(1.dp, NavyDeep)
                    ) {
                        Icon(Icons.Outlined.Lock, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                        Spacer(modifier = Modifier.width(6.dp))
                        Text(strings.settingsLockNow, color = NavyDeep, fontWeight = FontWeight.Bold)
                    }
                }
            }
        }

        // Database Backup & Export Card
        item {
            SettingsCard(title = strings.settingsBackup, icon = Icons.Outlined.Backup) {
                Row(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(IceSoft, RoundedCornerShape(10.dp))
                        .padding(horizontal = 12.dp, vertical = 8.dp),
                    horizontalArrangement = Arrangement.SpaceBetween
                ) {
                    Text(
                        text = "${strings.menuAllBills}: ${FormatUtils.formatCount(totalBillsCount, language)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                    Text(
                        text = "${strings.menuAuditHistory}: ${FormatUtils.formatCount(totalLogsCount, language)}",
                        style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                        color = NavyDeep
                    )
                }

                Button(
                    onClick = { jsonSaveLauncher.launch("BillCollect_Backup_${FormatUtils.todayIso()}.json") },
                    modifier = Modifier.fillMaxWidth(),
                    colors = ButtonDefaults.buttonColors(containerColor = NavyDeep),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Backup, contentDescription = null, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsExportJson, color = Color.White, fontWeight = FontWeight.Bold)
                }

                OutlinedButton(
                    onClick = { jsonOpenLauncher.launch(arrayOf("application/json", "text/*", "*/*")) },
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp)
                ) {
                    Icon(Icons.Outlined.Restore, contentDescription = null, tint = NavyDeep, modifier = Modifier.size(18.dp))
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsRestoreJson, color = NavyDeep, fontWeight = FontWeight.Bold)
                }

                Row(
                    modifier = Modifier.fillMaxWidth(),
                    horizontalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    OutlinedButton(
                        onClick = { csvSaveLauncher.launch("BillCollect_${FormatUtils.todayIso()}.csv") },
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.TableView, contentDescription = null, tint = SuccessGreen, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsExportCsv, color = SuccessGreen, style = MaterialTheme.typography.labelMedium)
                    }
                    OutlinedButton(
                        onClick = onShareCsv,
                        modifier = Modifier.weight(1f),
                        shape = RoundedCornerShape(12.dp)
                    ) {
                        Icon(Icons.Outlined.Share, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(16.dp))
                        Spacer(modifier = Modifier.width(4.dp))
                        Text(strings.settingsShareCsv, color = SkyBlue, style = MaterialTheme.typography.labelMedium)
                    }
                }
            }
        }

        // Audit History Shortcut
        item {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(16.dp),
                color = SurfaceWhite,
                border = BorderStroke(1.dp, CardBorder)
            ) {
                TextButton(
                    onClick = onOpenAuditHistory,
                    modifier = Modifier
                        .fillMaxWidth()
                        .padding(vertical = 6.dp)
                ) {
                    Icon(Icons.Outlined.History, contentDescription = null, tint = NavyDeep)
                    Spacer(modifier = Modifier.width(8.dp))
                    Text(strings.settingsAuditButton, color = NavyDeep, fontWeight = FontWeight.Bold)
                }
            }
        }

        // Developer Info Card
        item {
            SettingsCard(title = strings.settingsDevInfo, icon = Icons.Outlined.Info) {
                Surface(
                    modifier = Modifier.fillMaxWidth(),
                    shape = RoundedCornerShape(12.dp),
                    color = IceContainer
                ) {
                    Column(
                        modifier = Modifier.padding(14.dp),
                        verticalArrangement = Arrangement.spacedBy(4.dp)
                    ) {
                        Text(AppConstants.APP_NAME, style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold), color = NavyDeep)
                        Text("${AppConstants.DEVELOPER_BY}: ${AppConstants.DEVELOPER_NAME}", style = MaterialTheme.typography.bodyMedium, color = NavyDeep)
                        Text("Contact: ${AppConstants.DEVELOPER_CONTACT}", style = MaterialTheme.typography.bodyMedium.copy(fontWeight = FontWeight.SemiBold), color = SkyBlue)
                        Text(AppConstants.DEVELOPER_LOCATION, style = MaterialTheme.typography.bodySmall, color = TextSecondary)
                    }
                }
            }
        }

        item { Spacer(modifier = Modifier.height(10.dp)) }
    }
}

@Composable
private fun SettingsCard(
    title: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    content: @Composable () -> Unit
) {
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
                Icon(icon, contentDescription = null, tint = SkyBlue, modifier = Modifier.size(20.dp))
                Text(
                    text = title,
                    style = MaterialTheme.typography.titleMedium.copy(fontWeight = FontWeight.Bold),
                    color = NavyDeep
                )
            }
            content()
        }
    }
}

@Composable
private fun PinSetupDialog(
    isChange: Boolean,
    strings: UiStrings,
    onVerifyCurrent: (String) -> Boolean,
    onDismiss: () -> Unit,
    onPinSaved: (String) -> Unit
) {
    var oldPin by remember { mutableStateOf("") }
    var newPin by remember { mutableStateOf("") }
    var confirmPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = {
            Text(
                if (isChange) strings.settingsChangePin else strings.settingsSetPin,
                fontWeight = FontWeight.Bold,
                color = NavyDeep
            )
        },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                if (isChange) {
                    OutlinedTextField(
                        value = oldPin,
                        onValueChange = { if (it.length <= 4) oldPin = it.filter { c -> c.isDigit() } },
                        label = { Text(if (strings.lang == AppLanguage.BANGLA) "বর্তমান PIN" else "Current PIN") },
                        visualTransformation = PasswordVisualTransformation(),
                        keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                        singleLine = true,
                        modifier = Modifier.fillMaxWidth()
                    )
                }
                OutlinedTextField(
                    value = newPin,
                    onValueChange = { if (it.length <= 4) newPin = it.filter { c -> c.isDigit() } },
                    label = { Text(if (strings.lang == AppLanguage.BANGLA) "নতুন ৪ ডিজিটের PIN" else "New 4-digit PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                OutlinedTextField(
                    value = confirmPin,
                    onValueChange = { if (it.length <= 4) confirmPin = it.filter { c -> c.isDigit() } },
                    label = { Text(if (strings.lang == AppLanguage.BANGLA) "PIN পুনরায় লিখুন" else "Confirm PIN") },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let {
                    Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall)
                }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    when {
                        isChange && !onVerifyCurrent(oldPin) -> error = strings.pinWrongError
                        newPin.length != 4 -> error = strings.pinLockSubtitle
                        newPin != confirmPin -> error = strings.pinMismatchError
                        else -> onPinSaved(newPin)
                    }
                },
                colors = ButtonDefaults.buttonColors(containerColor = NavyDeep)
            ) {
                Text(strings.save, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) }
        },
        containerColor = SurfaceWhite
    )
}

@Composable
private fun DisablePinDialog(
    strings: UiStrings,
    onVerifyCurrent: (String) -> Boolean,
    onDismiss: () -> Unit,
    onDisabled: () -> Unit
) {
    var currentPin by remember { mutableStateOf("") }
    var error by remember { mutableStateOf<String?>(null) }

    AlertDialog(
        onDismissRequest = onDismiss,
        title = { Text(strings.settingsDisablePin, fontWeight = FontWeight.Bold, color = NavyDeep) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                OutlinedTextField(
                    value = currentPin,
                    onValueChange = { if (it.length <= 4) currentPin = it.filter { c -> c.isDigit() } },
                    label = { Text(strings.pinLockSubtitle) },
                    visualTransformation = PasswordVisualTransformation(),
                    keyboardOptions = KeyboardOptions(keyboardType = KeyboardType.NumberPassword),
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                error?.let { Text(it, color = WarningRose, style = MaterialTheme.typography.bodySmall) }
            }
        },
        confirmButton = {
            Button(
                onClick = {
                    if (onVerifyCurrent(currentPin)) onDisabled() else error = strings.pinWrongError
                },
                colors = ButtonDefaults.buttonColors(containerColor = WarningRose)
            ) {
                Text(strings.confirmDelete, color = Color.White)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) { Text(strings.cancel, color = TextSecondary) }
        },
        containerColor = SurfaceWhite
    )
}
