package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.BillAuditLogEntity
import com.example.data.BillDatabase
import com.example.data.BillEntity
import com.example.data.BillRepository
import com.example.data.CustomerSummary
import com.example.data.DailySummaryRow
import com.example.data.HandoverSummary
import com.example.util.AppLanguage
import com.example.util.BackupExportManager
import com.example.util.FormatUtils
import com.example.util.PdfReportGenerator
import com.example.util.SecurityPreferences
import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.flow.MutableSharedFlow
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.SharedFlow
import kotlinx.coroutines.flow.SharingStarted
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asSharedFlow
import kotlinx.coroutines.flow.asStateFlow
import kotlinx.coroutines.flow.map
import kotlinx.coroutines.flow.stateIn
import kotlinx.coroutines.launch
import kotlinx.coroutines.withContext

enum class AppScreen {
    DASHBOARD,
    NEW_BILL,
    ALL_BILLS,
    DAILY_REPORT,
    MONTHLY_REPORT,
    CUSTOMER_HISTORY,
    YEARLY_HISTORY,
    OFFICE_HANDOVER,
    PDF_REPORTS,
    SETTINGS,
    AUDIT_HISTORY
}

data class PendingDuplicateBill(
    val customerId: String,
    val customerName: String,
    val address: String,
    val amount: Int,
    val collectionDate: String
)

data class DashboardMetrics(
    val todayTotalAmount: Int = 0,
    val monthTotalAmount: Int = 0,
    val todayCustomerCount: Int = 0,
    val monthBillCount: Int = 0,
    val todayHandedOverAmount: Int = 0,
    val todayPendingAmount: Int = 0,
    val overallPendingAmount: Int = 0,
    val todayBillCount: Int = 0,
    val last7DaysTrend: List<Pair<String, Int>> = emptyList()
)

class BillCollectViewModel(application: Application) : AndroidViewModel(application) {
    private val db = BillDatabase.getInstance(application)
    private val repository = BillRepository(db.billDao())
    private val securityPrefs = SecurityPreferences(application)

    private val _currentScreen = MutableStateFlow(AppScreen.DASHBOARD)
    val currentScreen: StateFlow<AppScreen> = _currentScreen.asStateFlow()

    private val _selectedCustomerId = MutableStateFlow<String?>(null)
    val selectedCustomerId: StateFlow<String?> = _selectedCustomerId.asStateFlow()

    private val _language = MutableStateFlow(securityPrefs.getLanguage())
    val language: StateFlow<AppLanguage> = _language.asStateFlow()

    private val _isLocked = MutableStateFlow(securityPrefs.shouldBeLockedNow())
    val isLocked: StateFlow<Boolean> = _isLocked.asStateFlow()

    private val _pinEnabled = MutableStateFlow(securityPrefs.isPinEnabled())
    val pinEnabled: StateFlow<Boolean> = _pinEnabled.asStateFlow()

    private val _autoLockDurationMs = MutableStateFlow(securityPrefs.getAutoLockDurationMs())
    val autoLockDurationMs: StateFlow<Long> = _autoLockDurationMs.asStateFlow()

    private val _pendingDuplicate = MutableStateFlow<PendingDuplicateBill?>(null)
    val pendingDuplicate: StateFlow<PendingDuplicateBill?> = _pendingDuplicate.asStateFlow()

    private val _selectedDailyDate = MutableStateFlow(FormatUtils.todayIso())
    val selectedDailyDate: StateFlow<String> = _selectedDailyDate.asStateFlow()

    private val _selectedHandoverDate = MutableStateFlow(FormatUtils.todayIso())
    val selectedHandoverDate: StateFlow<String> = _selectedHandoverDate.asStateFlow()

    private val _selectedMonthYear = MutableStateFlow(
        Pair(FormatUtils.currentYear(), FormatUtils.currentMonth())
    )
    val selectedMonthYear: StateFlow<Pair<Int, Int>> = _selectedMonthYear.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val allBills: StateFlow<List<BillEntity>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<BillAuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val dashboardMetrics: StateFlow<DashboardMetrics> = allBills.map { bills ->
        val today = FormatUtils.todayIso()
        val year = FormatUtils.currentYear()
        val month = FormatUtils.currentMonth()

        val todayBills = bills.filter { it.collectionDate == today }
        val monthBills = bills.filter { it.collectionYear == year && it.collectionMonth == month }

        val todayTotal = todayBills.sumOf { it.amount }
        val todayHanded = todayBills.filter { it.isHandedOver }.sumOf { it.amount }
        val todayPending = todayTotal - todayHanded
        val overallPending = bills.filter { !it.isHandedOver }.sumOf { it.amount }

        val trend = (6 downTo 0).map { offset ->
            val dateIso = FormatUtils.shiftDateByDays(today, -offset)
            val sum = bills.filter { it.collectionDate == dateIso }.sumOf { it.amount }
            dateIso to sum
        }

        DashboardMetrics(
            todayTotalAmount = todayTotal,
            monthTotalAmount = monthBills.sumOf { it.amount },
            todayCustomerCount = todayBills.map { it.customerId.uppercase() }.distinct().size,
            monthBillCount = monthBills.size,
            todayHandedOverAmount = todayHanded,
            todayPendingAmount = todayPending,
            overallPendingAmount = overallPending,
            todayBillCount = todayBills.size,
            last7DaysTrend = trend
        )
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), DashboardMetrics())

    val customerSummaries: StateFlow<List<CustomerSummary>> = allBills.map { bills ->
        bills.groupBy { it.customerId.uppercase() }
            .values
            .map { group ->
                val latest = group.maxWithOrNull(
                    compareBy<BillEntity> { it.collectionDate }.thenBy { it.collectionTimeMillis }
                ) ?: group.first()
                CustomerSummary(
                    customerId = latest.customerId,
                    customerName = latest.customerName,
                    latestAddress = latest.address,
                    totalAmount = group.sumOf { it.amount },
                    totalBills = group.size,
                    lastPaymentDate = latest.collectionDate,
                    monthsPaidCount = group.map { "${it.collectionYear}-${it.collectionMonth}" }.distinct().size
                )
            }
            .sortedBy { it.customerId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    fun navigateTo(screen: AppScreen) {
        recordActivity()
        _currentScreen.value = screen
        if (screen != AppScreen.CUSTOMER_HISTORY) {
            _selectedCustomerId.value = null
        }
    }

    fun openDailyReportForDate(dateIso: String) {
        recordActivity()
        _selectedDailyDate.value = dateIso
        _currentScreen.value = AppScreen.DAILY_REPORT
    }

    fun openCustomerHistory(customerId: String) {
        recordActivity()
        _selectedCustomerId.value = customerId.uppercase()
        _currentScreen.value = AppScreen.CUSTOMER_HISTORY
    }

    fun closeCustomerDetail() {
        _selectedCustomerId.value = null
    }

    fun setDailyDate(dateIso: String) {
        _selectedDailyDate.value = dateIso
    }

    fun setHandoverDate(dateIso: String) {
        _selectedHandoverDate.value = dateIso
    }

    fun setMonthYear(year: Int, month: Int) {
        _selectedMonthYear.value = Pair(year, month)
    }

    fun toggleLanguage() {
        val next = if (_language.value == AppLanguage.BANGLA) AppLanguage.ENGLISH else AppLanguage.BANGLA
        setLanguage(next)
    }

    fun setLanguage(lang: AppLanguage) {
        securityPrefs.setLanguage(lang)
        _language.value = lang
    }

    // Security & Auto-Lock
    fun checkAutoLock() {
        if (securityPrefs.shouldBeLockedNow()) {
            securityPrefs.setLocked(true)
            _isLocked.value = true
        }
    }

    fun recordActivity() {
        if (!_isLocked.value) {
            securityPrefs.recordUserActivity()
        }
    }

    fun lockNow() {
        if (securityPrefs.isPinEnabled()) {
            securityPrefs.setLocked(true)
            _isLocked.value = true
        }
    }

    fun unlockWithPin(pin: String): Boolean {
        return if (securityPrefs.verifyPin(pin)) {
            securityPrefs.setLocked(false)
            _isLocked.value = false
            true
        } else {
            false
        }
    }

    fun setPin(newPin: String) {
        securityPrefs.setPin(newPin)
        _pinEnabled.value = true
        _isLocked.value = false
    }

    fun disablePin() {
        securityPrefs.disablePin()
        _pinEnabled.value = false
        _isLocked.value = false
    }

    fun setAutoLockDuration(durationMs: Long) {
        securityPrefs.setAutoLockDurationMs(durationMs)
        _autoLockDurationMs.value = durationMs
        securityPrefs.recordUserActivity()
    }

    fun verifyCurrentPin(pin: String): Boolean = securityPrefs.verifyPin(pin)

    // Bill Actions
    suspend fun lookupLatestCustomer(digits: String): BillEntity? {
        if (digits.isBlank()) return null
        val fullId = FormatUtils.buildCustomerId(digits)
        return repository.findLatestBillForCustomer(fullId)
    }

    fun submitNewBill(
        digits: String,
        customerName: String,
        address: String,
        amount: Int,
        collectionDate: String,
        onSaved: () -> Unit
    ) {
        viewModelScope.launch {
            val fullId = FormatUtils.buildCustomerId(digits)
            val (year, month, _) = FormatUtils.parseDateParts(collectionDate)
            val isDup = repository.hasDuplicateInMonth(fullId, year, month)
            if (isDup) {
                _pendingDuplicate.value = PendingDuplicateBill(
                    customerId = fullId,
                    customerName = customerName.trim(),
                    address = address.trim(),
                    amount = amount,
                    collectionDate = collectionDate
                )
            } else {
                repository.saveNewBill(
                    customerId = fullId,
                    customerName = customerName,
                    address = address,
                    amount = amount,
                    collectionDate = collectionDate,
                    isDuplicate = false
                )
                recordActivity()
                onSaved()
            }
        }
    }

    fun confirmDuplicateBill(onSaved: () -> Unit) {
        val pending = _pendingDuplicate.value ?: return
        _pendingDuplicate.value = null
        viewModelScope.launch {
            repository.saveNewBill(
                customerId = pending.customerId,
                customerName = pending.customerName,
                address = pending.address,
                amount = pending.amount,
                collectionDate = pending.collectionDate,
                isDuplicate = true
            )
            recordActivity()
            onSaved()
        }
    }

    fun dismissDuplicateAlert() {
        _pendingDuplicate.value = null
    }

    fun editBill(
        original: BillEntity,
        newDigits: String,
        newCustomerName: String,
        newAddress: String,
        newAmount: Int,
        newDate: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.editBill(
                original = original,
                newCustomerId = FormatUtils.buildCustomerId(newDigits),
                newCustomerName = newCustomerName,
                newAddress = newAddress,
                newAmount = newAmount,
                newDate = newDate
            )
            recordActivity()
            _toastMessage.tryEmit(successMsg)
        }
    }

    fun deleteBill(bill: BillEntity, successMsg: String) {
        viewModelScope.launch {
            repository.deleteBill(bill)
            recordActivity()
            _toastMessage.tryEmit(successMsg)
        }
    }

    fun toggleHandover(bill: BillEntity) {
        viewModelScope.launch {
            repository.toggleHandover(bill.id, !bill.isHandedOver)
            recordActivity()
        }
    }

    fun setHandoverForDate(dateIso: String, handedOver: Boolean) {
        viewModelScope.launch {
            repository.setHandoverForDate(dateIso, handedOver)
            recordActivity()
        }
    }

    // Computing Summaries
    fun buildMonthlyDailyRows(bills: List<BillEntity>, year: Int, month: Int): List<DailySummaryRow> {
        val days = FormatUtils.daysInMonth(year, month)
        val monthBillsByDate = bills
            .filter { it.collectionYear == year && it.collectionMonth == month }
            .groupBy { it.collectionDate }

        return (1..days).map { day ->
            val dateIso = FormatUtils.makeIsoDate(year, month, day)
            val list = monthBillsByDate[dateIso].orEmpty()
            val total = list.sumOf { it.amount }
            val handed = list.filter { it.isHandedOver }.sumOf { it.amount }
            DailySummaryRow(
                dayOfMonth = day,
                dateStr = dateIso,
                totalAmount = total,
                billCount = list.size,
                customerCount = list.map { it.customerId.uppercase() }.distinct().size,
                handedOverAmount = handed,
                pendingAmount = total - handed
            )
        }
    }

    fun computeHandoverSummary(bills: List<BillEntity>): HandoverSummary {
        val totalBills = bills.size
        val handedOverBills = bills.count { it.isHandedOver }
        val totalAmount = bills.sumOf { it.amount }
        val handedOverAmount = bills.filter { it.isHandedOver }.sumOf { it.amount }
        return HandoverSummary(
            totalBills = totalBills,
            handedOverBills = handedOverBills,
            pendingBills = totalBills - handedOverBills,
            totalAmount = totalAmount,
            handedOverAmount = handedOverAmount,
            pendingAmount = totalAmount - handedOverAmount,
            customerCount = bills.map { it.customerId.uppercase() }.distinct().size
        )
    }

    // PDF Reports
    fun savePdfToUri(
        uri: Uri,
        payload: PdfReportGenerator.ReportPayload,
        successMsg: String,
        errorPrefix: String
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val context = getApplication<Application>()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        PdfReportGenerator.writeReportToStream(context, payload, out)
                    } ?: error("Cannot open destination file")
                }
            }
            if (result.isSuccess) {
                _toastMessage.tryEmit(successMsg)
            } else {
                _toastMessage.tryEmit("$errorPrefix: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}")
            }
        }
    }

    fun sharePdf(payload: PdfReportGenerator.ReportPayload, chooserTitle: String, errorPrefix: String) {
        viewModelScope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                runCatching {
                    PdfReportGenerator.writeReportToCacheFile(getApplication(), payload)
                }
            }
            fileResult.onSuccess { file ->
                runCatching {
                    BackupExportManager.shareFile(getApplication(), file, "application/pdf", chooserTitle)
                }.onFailure { err ->
                    _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}")
                }
            }.onFailure { err ->
                _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}")
            }
        }
    }

    // Backup / Restore / CSV Export
    fun exportJsonBackupToUri(uri: Uri, successMsg: String, errorPrefix: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = BackupExportManager.buildJsonBackup(
                        repository.getAllBillsOnce(),
                        repository.getAllAuditLogsOnce()
                    )
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination file")
                }
            }
            _toastMessage.tryEmit(
                if (result.isSuccess) successMsg
                else "$errorPrefix: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}"
            )
        }
    }

    fun restoreJsonBackupFromUri(
        uri: Uri,
        replaceExisting: Boolean,
        successMsgBuilder: (Int) -> String,
        errorPrefix: String
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Cannot read backup file")
                    val parsed = BackupExportManager.parseJsonBackup(text)
                    repository.restoreBackup(parsed.bills, parsed.logs, replaceExisting)
                    parsed.bills.size
                }
            }
            result.onSuccess { count ->
                _toastMessage.tryEmit(successMsgBuilder(count))
            }.onFailure { err ->
                _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Invalid backup"}")
            }
        }
    }

    fun exportCsvToUri(uri: Uri, successMsg: String, errorPrefix: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = BackupExportManager.buildCsvExport(repository.getAllBillsOnce())
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(bytes)
                    } ?: error("Cannot open destination file")
                }
            }
            _toastMessage.tryEmit(
                if (result.isSuccess) successMsg
                else "$errorPrefix: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}"
            )
        }
    }

    fun shareCsv(chooserTitle: String, errorPrefix: String) {
        viewModelScope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = BackupExportManager.buildCsvExport(repository.getAllBillsOnce())
                    val fileName = "bill_collect_${FormatUtils.todayIso()}.csv"
                    BackupExportManager.writeBytesToCacheFile(getApplication(), fileName, bytes)
                }
            }
            fileResult.onSuccess { file ->
                runCatching {
                    BackupExportManager.shareFile(getApplication(), file, "text/csv", chooserTitle)
                }.onFailure { err ->
                    _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}")
                }
            }.onFailure { err ->
                _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}")
            }
        }
    }
}
