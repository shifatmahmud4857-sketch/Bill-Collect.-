package com.example.ui

import androidx.activity.compose.BackHandler
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.WindowInsets
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.navigationBars
import androidx.compose.foundation.layout.navigationBarsPadding
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.statusBarsPadding
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.layout.windowInsetsPadding
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.outlined.AddCircleOutline
import androidx.compose.material.icons.outlined.CalendarMonth
import androidx.compose.material.icons.outlined.Dashboard
import androidx.compose.material.icons.outlined.FactCheck
import androidx.compose.material.icons.outlined.History
import androidx.compose.material.icons.outlined.Lock
import androidx.compose.material.icons.outlined.PeopleOutline
import androidx.compose.material.icons.outlined.PictureAsPdf
import androidx.compose.material.icons.outlined.ReceiptLong
import androidx.compose.material.icons.outlined.Search
import androidx.compose.material.icons.outlined.Settings
import androidx.compose.material.icons.outlined.Today
import androidx.compose.material.icons.rounded.AddCircle
import androidx.compose.material.icons.rounded.Dashboard
import androidx.compose.material.icons.rounded.FactCheck
import androidx.compose.material.icons.rounded.Menu
import androidx.compose.material.icons.rounded.PictureAsPdf
import androidx.compose.material.icons.rounded.ReceiptLong
import androidx.compose.material.icons.rounded.Wifi
import androidx.compose.material3.DrawerValue
import androidx.compose.material3.ExperimentalMaterial3Api
import androidx.compose.material3.HorizontalDivider
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.ModalDrawerSheet
import androidx.compose.material3.ModalNavigationDrawer
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.NavigationDrawerItem
import androidx.compose.material3.NavigationDrawerItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.material3.TopAppBar
import androidx.compose.material3.TopAppBarDefaults
import androidx.compose.material3.rememberDrawerState
import androidx.compose.runtime.Composable
import androidx.compose.runtime.DisposableEffect
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.rememberCoroutineScope
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.platform.testTag
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.lifecycle.Lifecycle
import androidx.lifecycle.LifecycleEventObserver
import androidx.lifecycle.compose.LocalLifecycleOwner
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.ui.components.DeleteConfirmDialog
import com.example.ui.components.DeveloperFooter
import com.example.ui.components.DuplicateBillAlertDialog
import com.example.ui.components.EditBillDialog
import com.example.ui.screens.AllBillsScreen
import com.example.ui.screens.AuditHistoryScreen
import com.example.ui.screens.CustomerHistoryScreen
import com.example.ui.screens.DailyReportScreen
import com.example.ui.screens.DashboardScreen
import com.example.ui.screens.MonthlyReportScreen
import com.example.ui.screens.NewBillScreen
import com.example.ui.screens.OfficeHandoverScreen
import com.example.ui.screens.PdfReportsScreen
import com.example.ui.screens.PinLockScreen
import com.example.ui.screens.SettingsScreen
import com.example.ui.screens.YearlyHistoryScreen
import com.example.ui.theme.AppBackground
import com.example.ui.theme.CardBorder
import com.example.ui.theme.IceContainer
import com.example.ui.theme.NavyDeep
import com.example.ui.theme.NavyMid
import com.example.ui.theme.SkyBlue
import com.example.ui.theme.SkyLight
import com.example.ui.theme.SurfaceWhite
import com.example.util.AppLanguage
import com.example.util.FormatUtils
import com.example.viewmodel.AppScreen
import com.example.viewmodel.BillCollectViewModel
import kotlinx.coroutines.delay
import kotlinx.coroutines.launch

private data class MenuEntry(
    val screen: AppScreen,
    val label: String,
    val icon: ImageVector
)

@OptIn(ExperimentalMaterial3Api::class)
@Composable
fun BillCollectApp(viewModel: BillCollectViewModel) {
    val language by viewModel.language.collectAsStateWithLifecycle()
    val strings = remember(language) { UiStrings(language) }

    val isLocked by viewModel.isLocked.collectAsStateWithLifecycle()
    val pinEnabled by viewModel.pinEnabled.collectAsStateWithLifecycle()
    val autoLockDurationMs by viewModel.autoLockDurationMs.collectAsStateWithLifecycle()
    val currentScreen by viewModel.currentScreen.collectAsStateWithLifecycle()
    val selectedCustomerId by viewModel.selectedCustomerId.collectAsStateWithLifecycle()
    val allBills by viewModel.allBills.collectAsStateWithLifecycle()
    val auditLogs by viewModel.auditLogs.collectAsStateWithLifecycle()
    val dashboardMetrics by viewModel.dashboardMetrics.collectAsStateWithLifecycle()
    val customerSummaries by viewModel.customerSummaries.collectAsStateWithLifecycle()
    val pendingDuplicate by viewModel.pendingDuplicate.collectAsStateWithLifecycle()
    val selectedDailyDate by viewModel.selectedDailyDate.collectAsStateWithLifecycle()
    val selectedHandoverDate by viewModel.selectedHandoverDate.collectAsStateWithLifecycle()
    val selectedMonthYear by viewModel.selectedMonthYear.collectAsStateWithLifecycle()

    var editingBill by remember { mutableStateOf<BillEntity?>(null) }
    var deletingBill by remember { mutableStateOf<BillEntity?>(null) }
    var pendingNewBillReset by remember { mutableStateOf<(() -> Unit)?>(null) }

    val snackbarHostState = remember { SnackbarHostState() }
    val drawerState = rememberDrawerState(DrawerValue.Closed)
    val scope = rememberCoroutineScope()

    // Lifecycle check for persistent 1-hour auto-lock (survives background/kill/reboot)
    val lifecycleOwner = LocalLifecycleOwner.current
    DisposableEffect(lifecycleOwner) {
        val observer = LifecycleEventObserver { _, event ->
            when (event) {
                Lifecycle.Event.ON_START, Lifecycle.Event.ON_RESUME -> viewModel.checkAutoLock()
                Lifecycle.Event.ON_PAUSE -> viewModel.recordActivity()
                else -> Unit
            }
        }
        lifecycleOwner.lifecycle.addObserver(observer)
        onDispose { lifecycleOwner.lifecycle.removeObserver(observer) }
    }

    // Periodic foreground check while app remains open
    LaunchedEffect(pinEnabled, isLocked) {
        while (pinEnabled && !isLocked) {
            delay(30_000L)
            viewModel.checkAutoLock()
        }
    }

    // Observe Toast/Snackbar events
    LaunchedEffect(Unit) {
        viewModel.toastMessage.collect { msg ->
            snackbarHostState.showSnackbar(msg)
        }
    }

    // If locked by 4-digit PIN, hide all app content behind PinLockScreen
    if (isLocked) {
        PinLockScreen(
            strings = strings,
            onSubmitPin = { pin -> viewModel.unlockWithPin(pin) }
        )
        return
    }

    // Back navigation on secondary screens returns to Dashboard
    if (currentScreen != AppScreen.DASHBOARD && selectedCustomerId == null) {
        BackHandler {
            if (currentScreen == AppScreen.AUDIT_HISTORY) {
                viewModel.navigateTo(AppScreen.ALL_BILLS)
            } else {
                viewModel.navigateTo(AppScreen.DASHBOARD)
            }
        }
    }

    // Global Duplicate Bill Alert Dialog
    pendingDuplicate?.let { dup ->
        val (y, m, _) = FormatUtils.parseDateParts(dup.collectionDate)
        DuplicateBillAlertDialog(
            strings = strings,
            customerId = dup.customerId,
            monthLabel = FormatUtils.formatMonthYear(y, m, language),
            onCancel = {
                viewModel.dismissDuplicateAlert()
                pendingNewBillReset = null
            },
            onContinue = {
                viewModel.confirmDuplicateBill {
                    pendingNewBillReset?.invoke()
                    pendingNewBillReset = null
                    scope.launch { snackbarHostState.showSnackbar(strings.billSavedSuccess) }
                }
            }
        )
    }

    // Global Edit Bill Dialog
    editingBill?.let { bill ->
        EditBillDialog(
            bill = bill,
            strings = strings,
            onDismiss = { editingBill = null },
            onSave = { digits, name, addr, amt, dateIso ->
                viewModel.editBill(
                    original = bill,
                    newDigits = digits,
                    newCustomerName = name,
                    newAddress = addr,
                    newAmount = amt,
                    newDate = dateIso,
                    successMsg = strings.billUpdatedSuccess
                )
                editingBill = null
            }
        )
    }

    // Global Delete Confirmation Dialog
    deletingBill?.let { bill ->
        DeleteConfirmDialog(
            strings = strings,
            bill = bill,
            onCancel = { deletingBill = null },
            onConfirm = {
                viewModel.deleteBill(bill, strings.billDeletedSuccess)
                deletingBill = null
            }
        )
    }

    // All 10 required menu destinations + Audit History
    val menuItems = remember(strings) {
        listOf(
            MenuEntry(AppScreen.DASHBOARD, strings.menuDashboard, Icons.Outlined.Dashboard),
            MenuEntry(AppScreen.NEW_BILL, strings.menuNewBill, Icons.Outlined.AddCircleOutline),
            MenuEntry(AppScreen.ALL_BILLS, strings.menuAllBills, Icons.Outlined.ReceiptLong),
            MenuEntry(AppScreen.DAILY_REPORT, strings.menuDailyReport, Icons.Outlined.Today),
            MenuEntry(AppScreen.MONTHLY_REPORT, strings.menuMonthlyReport, Icons.Outlined.CalendarMonth),
            MenuEntry(AppScreen.CUSTOMER_HISTORY, strings.menuCustomerHistory, Icons.Outlined.PeopleOutline),
            MenuEntry(AppScreen.YEARLY_HISTORY, strings.menuYearlyHistory, Icons.Outlined.Search),
            MenuEntry(AppScreen.OFFICE_HANDOVER, strings.menuOfficeHandover, Icons.Outlined.FactCheck),
            MenuEntry(AppScreen.PDF_REPORTS, strings.menuPdfReports, Icons.Outlined.PictureAsPdf),
            MenuEntry(AppScreen.SETTINGS, strings.menuSettings, Icons.Outlined.Settings)
        )
    }

    val currentTitle = when (currentScreen) {
        AppScreen.DASHBOARD -> strings.appName
        AppScreen.NEW_BILL -> strings.menuNewBill
        AppScreen.ALL_BILLS -> strings.menuAllBills
        AppScreen.DAILY_REPORT -> strings.menuDailyReport
        AppScreen.MONTHLY_REPORT -> strings.menuMonthlyReport
        AppScreen.CUSTOMER_HISTORY -> strings.menuCustomerHistory
        AppScreen.YEARLY_HISTORY -> strings.menuYearlyHistory
        AppScreen.OFFICE_HANDOVER -> strings.menuOfficeHandover
        AppScreen.PDF_REPORTS -> strings.menuPdfReports
        AppScreen.SETTINGS -> strings.menuSettings
        AppScreen.AUDIT_HISTORY -> strings.menuAuditHistory
    }

    ModalNavigationDrawer(
        drawerState = drawerState,
        drawerContent = {
            ModalDrawerSheet(
                drawerContainerColor = SurfaceWhite,
                modifier = Modifier.width(292.dp)
            ) {
                Column(modifier = Modifier.fillMaxSize()) {
                    // Drawer Brand Header
                    Box(
                        modifier = Modifier
                            .fillMaxWidth()
                            .background(Brush.linearGradient(listOf(NavyDeep, NavyMid)))
                            .statusBarsPadding()
                            .padding(horizontal = 20.dp, vertical = 20.dp)
                    ) {
                        Column(verticalArrangement = Arrangement.spacedBy(6.dp)) {
                            Box(
                                modifier = Modifier
                                    .size(44.dp)
                                    .clip(RoundedCornerShape(12.dp))
                                    .background(SkyLight.copy(alpha = 0.22f)),
                                contentAlignment = Alignment.Center
                            ) {
                                Icon(
                                    imageVector = Icons.Rounded.Wifi,
                                    contentDescription = null,
                                    tint = SkyLight,
                                    modifier = Modifier.size(26.dp)
                                )
                            }
                            Text(
                                text = AppConstants.APP_NAME,
                                style = MaterialTheme.typography.headlineSmall.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            Text(
                                text = strings.appSubtitle,
                                style = MaterialTheme.typography.bodySmall,
                                color = Color(0xFFBAE6FD)
                            )
                        }
                    }

                    Column(
                        modifier = Modifier
                            .weight(1f)
                            .verticalScroll(rememberScrollState())
                            .padding(horizontal = 10.dp, vertical = 10.dp)
                    ) {
                        menuItems.forEachIndexed { idx, entry ->
                            NavigationDrawerItem(
                                label = {
                                    Text(
                                        text = "${FormatUtils.formatCount(idx + 1, language)}. ${entry.label}",
                                        style = MaterialTheme.typography.titleSmall.copy(
                                            fontWeight = if (currentScreen == entry.screen) FontWeight.Bold else FontWeight.Medium
                                        )
                                    )
                                },
                                icon = {
                                    Icon(entry.icon, contentDescription = null, modifier = Modifier.size(20.dp))
                                },
                                selected = currentScreen == entry.screen,
                                onClick = {
                                    viewModel.navigateTo(entry.screen)
                                    scope.launch { drawerState.close() }
                                },
                                colors = NavigationDrawerItemDefaults.colors(
                                    selectedContainerColor = IceContainer,
                                    selectedIconColor = NavyDeep,
                                    selectedTextColor = NavyDeep,
                                    unselectedContainerColor = Color.Transparent
                                ),
                                modifier = Modifier
                                    .padding(vertical = 2.dp)
                                    .testTag("drawer_${entry.screen.name.lowercase()}")
                            )
                        }
                        HorizontalDivider(modifier = Modifier.padding(vertical = 6.dp), color = CardBorder)
                        NavigationDrawerItem(
                            label = {
                                Text(
                                    text = strings.menuAuditHistory,
                                    style = MaterialTheme.typography.titleSmall
                                )
                            },
                            icon = { Icon(Icons.Outlined.History, contentDescription = null, modifier = Modifier.size(20.dp)) },
                            selected = currentScreen == AppScreen.AUDIT_HISTORY,
                            onClick = {
                                viewModel.navigateTo(AppScreen.AUDIT_HISTORY)
                                scope.launch { drawerState.close() }
                            },
                            colors = NavigationDrawerItemDefaults.colors(
                                selectedContainerColor = IceContainer,
                                selectedIconColor = NavyDeep,
                                selectedTextColor = NavyDeep
                            )
                        )
                    }

                    DeveloperFooter(
                        darkStyle = true,
                        modifier = Modifier.navigationBarsPadding()
                    )
                }
            }
        }
    ) {
        Scaffold(
            containerColor = AppBackground,
            contentWindowInsets = WindowInsets(0, 0, 0, 0),
            snackbarHost = { SnackbarHost(snackbarHostState) },
            topBar = {
                TopAppBar(
                    colors = TopAppBarDefaults.topAppBarColors(
                        containerColor = NavyDeep,
                        titleContentColor = Color.White,
                        navigationIconContentColor = Color.White,
                        actionIconContentColor = Color.White
                    ),
                    navigationIcon = {
                        IconButton(
                            onClick = { scope.launch { drawerState.open() } },
                            modifier = Modifier.testTag("menu_button")
                        ) {
                            Icon(Icons.Rounded.Menu, contentDescription = "Open Menu")
                        }
                    },
                    title = {
                        Column {
                            Text(
                                text = currentTitle,
                                style = MaterialTheme.typography.titleLarge.copy(fontWeight = FontWeight.Bold),
                                color = Color.White
                            )
                            if (currentScreen == AppScreen.DASHBOARD) {
                                Text(
                                    text = strings.appSubtitle,
                                    style = MaterialTheme.typography.labelSmall,
                                    color = Color(0xFFBAE6FD)
                                )
                            }
                        }
                    },
                    actions = {
                        if (pinEnabled) {
                            IconButton(
                                onClick = { viewModel.lockNow() },
                                modifier = Modifier.testTag("top_lock_button")
                            ) {
                                Icon(Icons.Outlined.Lock, contentDescription = strings.settingsLockNow)
                            }
                        }
                        TextButton(
                            onClick = { viewModel.toggleLanguage() },
                            modifier = Modifier.testTag("language_toggle_button")
                        ) {
                            Surface(
                                shape = RoundedCornerShape(8.dp),
                                color = Color.White.copy(alpha = 0.16f)
                            ) {
                                Text(
                                    text = if (language == AppLanguage.BANGLA) "EN" else "বাংলা",
                                    style = MaterialTheme.typography.labelMedium.copy(fontWeight = FontWeight.Bold),
                                    color = Color.White,
                                    modifier = Modifier.padding(horizontal = 8.dp, vertical = 4.dp)
                                )
                            }
                        }
                    }
                )
            },
            bottomBar = {
                Column(
                    modifier = Modifier
                        .fillMaxWidth()
                        .background(SurfaceWhite)
                        .windowInsetsPadding(WindowInsets.navigationBars)
                ) {
                    NavigationBar(
                        containerColor = SurfaceWhite,
                        tonalElevation = 0.dp,
                        windowInsets = WindowInsets(0, 0, 0, 0)
                    ) {
                        val navItems = listOf(
                            Triple(AppScreen.DASHBOARD, strings.navHome, Icons.Rounded.Dashboard),
                            Triple(AppScreen.NEW_BILL, strings.navNew, Icons.Rounded.AddCircle),
                            Triple(AppScreen.ALL_BILLS, strings.navBills, Icons.Rounded.ReceiptLong),
                            Triple(AppScreen.OFFICE_HANDOVER, strings.navHandover, Icons.Rounded.FactCheck),
                            Triple(AppScreen.PDF_REPORTS, strings.navReports, Icons.Rounded.PictureAsPdf)
                        )
                        navItems.forEach { (screen, label, icon) ->
                            val selected = currentScreen == screen
                            NavigationBarItem(
                                selected = selected,
                                onClick = { viewModel.navigateTo(screen) },
                                icon = { Icon(icon, contentDescription = label) },
                                label = {
                                    Text(
                                        text = label,
                                        style = MaterialTheme.typography.labelSmall.copy(
                                            fontWeight = if (selected) FontWeight.Bold else FontWeight.Medium
                                        ),
                                        maxLines = 1
                                    )
                                },
                                colors = NavigationBarItemDefaults.colors(
                                    selectedIconColor = NavyDeep,
                                    selectedTextColor = NavyDeep,
                                    indicatorColor = IceContainer,
                                    unselectedIconColor = Color(0xFF64748B),
                                    unselectedTextColor = Color(0xFF64748B)
                                ),
                                modifier = Modifier.testTag("bottom_${screen.name.lowercase()}")
                            )
                        }
                    }
                    // Permanent Footer at the very bottom of the app
                    DeveloperFooter()
                }
            }
        ) { innerPadding ->
            Box(
                modifier = Modifier
                    .fillMaxSize()
                    .padding(innerPadding)
            ) {
                when (currentScreen) {
                    AppScreen.DASHBOARD -> DashboardScreen(
                        metrics = dashboardMetrics,
                        recentBills = allBills,
                        pinEnabled = pinEnabled,
                        strings = strings,
                        onNavigate = { viewModel.navigateTo(it) },
                        onToggleHandover = { viewModel.toggleHandover(it) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onEditBill = { editingBill = it },
                        onDeleteBill = { deletingBill = it }
                    )

                    AppScreen.NEW_BILL -> NewBillScreen(
                        strings = strings,
                        existingCustomers = customerSummaries,
                        lookupCustomerByDigits = { viewModel.lookupLatestCustomer(it) },
                        onSubmitBill = { digits, name, address, amount, dateIso, onSavedReset ->
                            pendingNewBillReset = onSavedReset
                            viewModel.submitNewBill(digits, name, address, amount, dateIso) {
                                onSavedReset()
                                pendingNewBillReset = null
                                scope.launch { snackbarHostState.showSnackbar(strings.billSavedSuccess) }
                            }
                        }
                    )

                    AppScreen.ALL_BILLS -> AllBillsScreen(
                        allBills = allBills,
                        strings = strings,
                        onOpenAuditHistory = { viewModel.navigateTo(AppScreen.AUDIT_HISTORY) },
                        onToggleHandover = { viewModel.toggleHandover(it) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onEditBill = { editingBill = it },
                        onDeleteBill = { deletingBill = it }
                    )

                    AppScreen.DAILY_REPORT -> DailyReportScreen(
                        selectedDate = selectedDailyDate,
                        allBills = allBills,
                        strings = strings,
                        computeSummary = { viewModel.computeHandoverSummary(it) },
                        onDateChange = { viewModel.setDailyDate(it) },
                        onToggleHandover = { viewModel.toggleHandover(it) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onEditBill = { editingBill = it },
                        onDeleteBill = { deletingBill = it }
                    )

                    AppScreen.MONTHLY_REPORT -> MonthlyReportScreen(
                        selectedMonthYear = selectedMonthYear,
                        allBills = allBills,
                        strings = strings,
                        buildMonthlyRows = { bills, y, m -> viewModel.buildMonthlyDailyRows(bills, y, m) },
                        onMonthYearChange = { y, m -> viewModel.setMonthYear(y, m) },
                        onOpenDailyDate = { viewModel.openDailyReportForDate(it) }
                    )

                    AppScreen.CUSTOMER_HISTORY -> CustomerHistoryScreen(
                        customers = customerSummaries,
                        allBills = allBills,
                        selectedCustomerId = selectedCustomerId,
                        strings = strings,
                        onSelectCustomer = { viewModel.openCustomerHistory(it) },
                        onCloseDetail = { viewModel.closeCustomerDetail() },
                        onToggleHandover = { viewModel.toggleHandover(it) },
                        onEditBill = { editingBill = it },
                        onDeleteBill = { deletingBill = it }
                    )

                    AppScreen.YEARLY_HISTORY -> YearlyHistoryScreen(
                        allBills = allBills,
                        strings = strings,
                        onToggleHandover = { viewModel.toggleHandover(it) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) },
                        onEditBill = { editingBill = it },
                        onDeleteBill = { deletingBill = it }
                    )

                    AppScreen.OFFICE_HANDOVER -> OfficeHandoverScreen(
                        selectedDate = selectedHandoverDate,
                        allBills = allBills,
                        strings = strings,
                        computeSummary = { viewModel.computeHandoverSummary(it) },
                        onDateChange = { viewModel.setHandoverDate(it) },
                        onToggleHandover = { viewModel.toggleHandover(it) },
                        onSetAllHandoverForDate = { d, status -> viewModel.setHandoverForDate(d, status) },
                        onCustomerClick = { viewModel.openCustomerHistory(it) }
                    )

                    AppScreen.PDF_REPORTS -> PdfReportsScreen(
                        allBills = allBills,
                        strings = strings,
                        onSavePdf = { uri, payload ->
                            viewModel.savePdfToUri(
                                uri = uri,
                                payload = payload,
                                successMsg = strings.pdfSavedSuccess,
                                errorPrefix = "PDF"
                            )
                        },
                        onSharePdf = { payload ->
                            viewModel.sharePdf(
                                payload = payload,
                                chooserTitle = strings.pdfShare,
                                errorPrefix = "PDF"
                            )
                        }
                    )

                    AppScreen.SETTINGS -> SettingsScreen(
                        language = language,
                        pinEnabled = pinEnabled,
                        autoLockDurationMs = autoLockDurationMs,
                        totalBillsCount = allBills.size,
                        totalLogsCount = auditLogs.size,
                        strings = strings,
                        onLanguageChange = { viewModel.setLanguage(it) },
                        onSetPin = {
                            viewModel.setPin(it)
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (language == AppLanguage.BANGLA) "PIN সফলভাবে সেট হয়েছে" else "PIN saved successfully"
                                )
                            }
                        },
                        onDisablePin = {
                            viewModel.disablePin()
                            scope.launch {
                                snackbarHostState.showSnackbar(
                                    if (language == AppLanguage.BANGLA) "PIN লক বন্ধ করা হয়েছে" else "PIN lock disabled"
                                )
                            }
                        },
                        onVerifyCurrentPin = { viewModel.verifyCurrentPin(it) },
                        onSetAutoLockDuration = { viewModel.setAutoLockDuration(it) },
                        onLockNow = { viewModel.lockNow() },
                        onOpenAuditHistory = { viewModel.navigateTo(AppScreen.AUDIT_HISTORY) },
                        onExportJsonBackup = { uri ->
                            viewModel.exportJsonBackupToUri(
                                uri = uri,
                                successMsg = if (language == AppLanguage.BANGLA) "ব্যাকআপ সফলভাবে সেভ হয়েছে" else "Backup saved successfully",
                                errorPrefix = "Backup"
                            )
                        },
                        onRestoreJsonBackup = { uri, replace ->
                            viewModel.restoreJsonBackupFromUri(
                                uri = uri,
                                replaceExisting = replace,
                                successMsgBuilder = { count ->
                                    if (language == AppLanguage.BANGLA) "${FormatUtils.formatCount(count, language)} টি বিল রিস্টোর হয়েছে"
                                    else "Restored $count bills successfully"
                                },
                                errorPrefix = "Restore"
                            )
                        },
                        onExportCsv = { uri ->
                            viewModel.exportCsvToUri(
                                uri = uri,
                                successMsg = if (language == AppLanguage.BANGLA) "CSV ফাইল সফলভাবে এক্সপোর্ট হয়েছে" else "CSV exported successfully",
                                errorPrefix = "CSV"
                            )
                        },
                        onShareCsv = {
                            viewModel.shareCsv(
                                chooserTitle = strings.settingsShareCsv,
                                errorPrefix = "CSV"
                            )
                        }
                    )

                    AppScreen.AUDIT_HISTORY -> AuditHistoryScreen(
                        logs = auditLogs,
                        strings = strings
                    )
                }
            }
        }
    }
}
