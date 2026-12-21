package com.example.viewmodel

import android.app.Application
import android.net.Uri
import androidx.lifecycle.AndroidViewModel
import androidx.lifecycle.viewModelScope
import com.example.data.AppConstants
import com.example.data.BillAuditLogEntity
import com.example.data.BillDatabase
import com.example.data.BillEntity
import com.example.data.BillReminderEntity
import com.example.data.BillRepository
import com.example.data.CategoryExpenseSummary
import com.example.data.CustomerSummary
import com.example.data.DailySummaryRow
import com.example.data.ExpenseAuditLogEntity
import com.example.data.ExpenseEntity
import com.example.data.HandoverSummary
import com.example.notifications.ReminderReceiver
import com.example.notifications.ReminderScheduler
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
import kotlinx.coroutines.flow.combine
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
    EXPENSES,
    DAILY_EXPENSE,
    MONTHLY_EXPENSE,
    YEARLY_EXPENSE,
    INCOME_EXPENSE_SUMMARY,
    PDF_REPORTS,
    SETTINGS,
    AUDIT_HISTORY
}

data class PendingDuplicateBill(
    val customerId: String,
    val customerName: String,
    val address: String,
    val previousBillAmount: Int,
    val amount: Int,
    val previousPaymentStatus: Boolean,
    val collectionDate: String,
    val collectionTimeMillis: Long
)

data class DashboardMetrics(
    val todayTotalAmount: Int = 0,
    val monthTotalAmount: Int = 0,
    val todayCustomerCount: Int = 0,
    val monthBillCount: Int = 0,
    val todayExpenseAmount: Int = 0,
    val monthExpenseAmount: Int = 0,
    val totalIncomeAllTime: Int = 0,
    val totalExpenseAllTime: Int = 0,
    val netBalanceAllTime: Int = 0,
    val handedOverAmountAllTime: Int = 0,
    val pendingHandoverAllTime: Int = 0,
    val handedOverTodayAmount: Int = 0,
    val pendingHandoverTodayAmount: Int = 0,
    val handedOverBillCount: Int = 0,
    val pendingBillCount: Int = 0,
    val totalCustomersCount: Int = 0,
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

    private val _pinLength = MutableStateFlow(securityPrefs.getPinLength())
    val pinLength: StateFlow<Int> = _pinLength.asStateFlow()

    private val _autoLockDurationMs = MutableStateFlow(securityPrefs.getAutoLockDurationMs())
    val autoLockDurationMs: StateFlow<Long> = _autoLockDurationMs.asStateFlow()

    private val _lockOnBackground = MutableStateFlow(securityPrefs.isLockOnBackground())
    val lockOnBackground: StateFlow<Boolean> = _lockOnBackground.asStateFlow()

    private val _remindersEnabled = MutableStateFlow(securityPrefs.areRemindersEnabled())
    val remindersEnabled: StateFlow<Boolean> = _remindersEnabled.asStateFlow()

    private val _reminderHour = MutableStateFlow(securityPrefs.getReminderHour())
    val reminderHour: StateFlow<Int> = _reminderHour.asStateFlow()

    private val _reminderMinute = MutableStateFlow(securityPrefs.getReminderMinute())
    val reminderMinute: StateFlow<Int> = _reminderMinute.asStateFlow()

    private val _customCategories = MutableStateFlow(securityPrefs.getCustomExpenseCategories())
    val customCategories: StateFlow<List<String>> = _customCategories.asStateFlow()

    private val _pendingDuplicate = MutableStateFlow<PendingDuplicateBill?>(null)
    val pendingDuplicate: StateFlow<PendingDuplicateBill?> = _pendingDuplicate.asStateFlow()

    private val _selectedDailyDate = MutableStateFlow(FormatUtils.todayIso())
    val selectedDailyDate: StateFlow<String> = _selectedDailyDate.asStateFlow()

    private val _selectedExpenseDate = MutableStateFlow(FormatUtils.todayIso())
    val selectedExpenseDate: StateFlow<String> = _selectedExpenseDate.asStateFlow()

    private val _selectedHandoverDate = MutableStateFlow(FormatUtils.todayIso())
    val selectedHandoverDate: StateFlow<String> = _selectedHandoverDate.asStateFlow()

    private val _selectedMonthYear = MutableStateFlow(Pair(FormatUtils.currentYear(), FormatUtils.currentMonth()))
    val selectedMonthYear: StateFlow<Pair<Int, Int>> = _selectedMonthYear.asStateFlow()

    private val _selectedExpenseMonthYear = MutableStateFlow(Pair(FormatUtils.currentYear(), FormatUtils.currentMonth()))
    val selectedExpenseMonthYear: StateFlow<Pair<Int, Int>> = _selectedExpenseMonthYear.asStateFlow()

    private val _toastMessage = MutableSharedFlow<String>(extraBufferCapacity = 8)
    val toastMessage: SharedFlow<String> = _toastMessage.asSharedFlow()

    val allBills: StateFlow<List<BillEntity>> = repository.allBills
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val auditLogs: StateFlow<List<BillAuditLogEntity>> = repository.auditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenses: StateFlow<List<ExpenseEntity>> = repository.allExpenses
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val expenseAuditLogs: StateFlow<List<ExpenseAuditLogEntity>> = repository.expenseAuditLogs
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allReminders: StateFlow<List<BillReminderEntity>> = repository.allReminders
        .stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    val allExpenseCategories: StateFlow<List<String>> = _customCategories.map { custom ->
        (AppConstants.PREDEFINED_EXPENSE_CATEGORIES + custom).distinct()
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), AppConstants.PREDEFINED_EXPENSE_CATEGORIES)

    val dashboardMetrics: StateFlow<DashboardMetrics> = combine(allBills, allExpenses) { bills, expenses ->
        val today = FormatUtils.todayIso()
        val year = FormatUtils.currentYear()
        val month = FormatUtils.currentMonth()

        val todayBills = bills.filter { it.collectionDate == today }
        val monthBills = bills.filter { it.collectionYear == year && it.collectionMonth == month }
        val todayExpenses = expenses.filter { it.expenseDate == today }
        val monthExpenses = expenses.filter { it.expenseYear == year && it.expenseMonth == month }

        val todayTotal = todayBills.sumOf { it.amount }
        val todayHanded = todayBills.filter { it.isHandedOver }.sumOf { it.amount }
        val totalIncomeAll = bills.sumOf { it.amount }
        val totalExpenseAll = expenses.sumOf { it.amount }
        val handedOverAll = bills.filter { it.isHandedOver }.sumOf { it.amount }
        val handedCount = bills.count { it.isHandedOver }

        val trend = (6 downTo 0).map { offset ->
            val dateIso = FormatUtils.shiftDateByDays(today, -offset)
            dateIso to bills.filter { it.collectionDate == dateIso }.sumOf { it.amount }
        }

        DashboardMetrics(
            todayTotalAmount = todayTotal,
            monthTotalAmount = monthBills.sumOf { it.amount },
            todayCustomerCount = todayBills.map { it.customerId.uppercase() }.distinct().size,
            monthBillCount = monthBills.size,
            todayExpenseAmount = todayExpenses.sumOf { it.amount },
            monthExpenseAmount = monthExpenses.sumOf { it.amount },
            totalIncomeAllTime = totalIncomeAll,
            totalExpenseAllTime = totalExpenseAll,
            netBalanceAllTime = totalIncomeAll - totalExpenseAll,
            handedOverAmountAllTime = handedOverAll,
            pendingHandoverAllTime = totalIncomeAll - handedOverAll,
            handedOverTodayAmount = todayHanded,
            pendingHandoverTodayAmount = todayTotal - todayHanded,
            handedOverBillCount = handedCount,
            pendingBillCount = bills.size - handedCount,
            totalCustomersCount = bills.map { it.customerId.uppercase() }.distinct().size,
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
                    latestBillAmount = latest.amount,
                    totalAmount = group.sumOf { it.amount },
                    totalBills = group.size,
                    lastPaymentDate = latest.collectionDate,
                    monthsPaidCount = group.map { "${it.collectionYear}-${it.collectionMonth}" }.distinct().size
                )
            }
            .sortedBy { it.customerId }
    }.stateIn(viewModelScope, SharingStarted.WhileSubscribed(5000), emptyList())

    // Navigation Helpers
    fun navigateTo(screen: AppScreen) {
        recordActivity()
        _currentScreen.value = screen
        if (screen != AppScreen.CUSTOMER_HISTORY) _selectedCustomerId.value = null
    }

    fun openDailyReportForDate(dateIso: String) {
        recordActivity()
        _selectedDailyDate.value = dateIso
        _currentScreen.value = AppScreen.DAILY_REPORT
    }

    fun openDailyExpenseForDate(dateIso: String) {
        recordActivity()
        _selectedExpenseDate.value = dateIso
        _currentScreen.value = AppScreen.DAILY_EXPENSE
    }

    fun openCustomerHistory(customerId: String) {
        recordActivity()
        _selectedCustomerId.value = customerId.uppercase()
        _currentScreen.value = AppScreen.CUSTOMER_HISTORY
    }

    fun closeCustomerDetail() { _selectedCustomerId.value = null }
    fun setDailyDate(dateIso: String) { _selectedDailyDate.value = dateIso }
    fun setExpenseDate(dateIso: String) { _selectedExpenseDate.value = dateIso }
    fun setHandoverDate(dateIso: String) { _selectedHandoverDate.value = dateIso }
    fun setMonthYear(year: Int, month: Int) { _selectedMonthYear.value = Pair(year, month) }
    fun setExpenseMonthYear(year: Int, month: Int) { _selectedExpenseMonthYear.value = Pair(year, month) }

    fun toggleLanguage() {
        setLanguage(if (_language.value == AppLanguage.BANGLA) AppLanguage.ENGLISH else AppLanguage.BANGLA)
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

    fun onAppBackgrounded() {
        securityPrefs.recordUserActivity()
        if (securityPrefs.isPinEnabled() && securityPrefs.isLockOnBackground()) {
            securityPrefs.setLocked(true)
            _isLocked.value = true
        }
    }

    fun recordActivity() {
        if (!_isLocked.value) securityPrefs.recordUserActivity()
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
        } else false
    }

    fun setPin(newPin: String) {
        securityPrefs.setPin(newPin)
        _pinEnabled.value = true
        _pinLength.value = newPin.length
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

    fun setLockOnBackground(enabled: Boolean) {
        securityPrefs.setLockOnBackground(enabled)
        _lockOnBackground.value = enabled
    }

    fun verifyCurrentPin(pin: String): Boolean = securityPrefs.verifyPin(pin)

    // Reminder Settings
    fun setRemindersEnabled(enabled: Boolean) {
        securityPrefs.setRemindersEnabled(enabled)
        _remindersEnabled.value = enabled
        viewModelScope.launch(Dispatchers.IO) {
            ReminderScheduler.rescheduleAll(getApplication(), repository.getAllRemindersOnce())
        }
    }

    fun setReminderTime(hour24: Int, minute: Int) {
        securityPrefs.setReminderTime(hour24, minute)
        _reminderHour.value = hour24
        _reminderMinute.value = minute
        viewModelScope.launch(Dispatchers.IO) {
            ReminderScheduler.rescheduleAll(getApplication(), repository.getAllRemindersOnce())
        }
    }

    fun sendTestNotification() {
        val sample = allReminders.value.firstOrNull()
        ReminderReceiver.showReminderNotification(
            context = getApplication(),
            notificationId = 99999,
            customerId = sample?.customerId ?: "DI-001",
            customerName = sample?.customerName ?: "Rahim",
            address = sample?.address ?: AppConstants.PREDEFINED_ADDRESSES.first(),
            amount = sample?.previousAmount ?: 700,
            nextDateIso = sample?.nextCollectionDate ?: FormatUtils.computeNextCollectionDate(FormatUtils.todayIso())
        )
    }

    // Custom Expense Category
    fun addCustomExpenseCategory(name: String) {
        securityPrefs.addCustomExpenseCategory(name)
        _customCategories.value = securityPrefs.getCustomExpenseCategories()
    }

    // Bill Actions
    suspend fun lookupLatestCustomer(digits: String): BillEntity? {
        if (digits.isBlank()) return null
        return repository.findLatestBillForCustomer(FormatUtils.buildCustomerId(digits))
    }

    fun submitNewBill(
        digits: String,
        customerName: String,
        address: String,
        previousBillAmount: Int,
        amount: Int,
        previousPaymentStatus: Boolean,
        collectionDate: String,
        collectionTimeMillis: Long,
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
                    previousBillAmount = previousBillAmount,
                    amount = amount,
                    previousPaymentStatus = previousPaymentStatus,
                    collectionDate = collectionDate,
                    collectionTimeMillis = collectionTimeMillis
                )
            } else {
                val (_, reminder) = repository.saveNewBill(
                    customerId = fullId,
                    customerName = customerName,
                    address = address,
                    previousBillAmount = previousBillAmount,
                    amount = amount,
                    previousPaymentStatus = previousPaymentStatus,
                    collectionDate = collectionDate,
                    collectionTimeMillis = collectionTimeMillis,
                    isDuplicate = false
                )
                ReminderScheduler.scheduleReminder(getApplication(), reminder)
                recordActivity()
                onSaved()
            }
        }
    }

    fun confirmDuplicateBill(onSaved: () -> Unit) {
        val pending = _pendingDuplicate.value ?: return
        _pendingDuplicate.value = null
        viewModelScope.launch {
            val (_, reminder) = repository.saveNewBill(
                customerId = pending.customerId,
                customerName = pending.customerName,
                address = pending.address,
                previousBillAmount = pending.previousBillAmount,
                amount = pending.amount,
                previousPaymentStatus = pending.previousPaymentStatus,
                collectionDate = pending.collectionDate,
                collectionTimeMillis = pending.collectionTimeMillis,
                isDuplicate = true
            )
            ReminderScheduler.scheduleReminder(getApplication(), reminder)
            recordActivity()
            onSaved()
        }
    }

    fun dismissDuplicateAlert() { _pendingDuplicate.value = null }

    fun editBill(
        original: BillEntity,
        newDigits: String,
        newCustomerName: String,
        newAddress: String,
        newPreviousBillAmount: Int,
        newAmount: Int,
        newPreviousPaymentStatus: Boolean,
        newDate: String,
        newTimeMillis: Long,
        newIsHandedOver: Boolean,
        successMsg: String
    ) {
        viewModelScope.launch {
            val (newReminder, removedOldId) = repository.editBill(
                original = original,
                newCustomerId = FormatUtils.buildCustomerId(newDigits),
                newCustomerName = newCustomerName,
                newAddress = newAddress,
                newPreviousBillAmount = newPreviousBillAmount,
                newAmount = newAmount,
                newPreviousPaymentStatus = newPreviousPaymentStatus,
                newDate = newDate,
                newTimeMillis = newTimeMillis,
                newIsHandedOver = newIsHandedOver
            )
            if (removedOldId != null) ReminderScheduler.cancelReminder(getApplication(), removedOldId)
            if (newReminder != null) ReminderScheduler.scheduleReminder(getApplication(), newReminder)
            recordActivity()
            _toastMessage.tryEmit(successMsg)
        }
    }

    fun deleteBill(bill: BillEntity, successMsg: String) {
        viewModelScope.launch {
            val (remainingReminder, removedAll) = repository.deleteBill(bill)
            if (removedAll) {
                ReminderScheduler.cancelReminder(getApplication(), bill.customerId)
            } else if (remainingReminder != null) {
                ReminderScheduler.scheduleReminder(getApplication(), remainingReminder)
            }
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

    // Expense Actions
    fun saveNewExpense(
        category: String,
        description: String,
        amount: Int,
        expenseDate: String,
        expenseTimeMillis: Long,
        note: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.saveNewExpense(category, description, amount, expenseDate, expenseTimeMillis, note)
            recordActivity()
            _toastMessage.tryEmit(successMsg)
        }
    }

    fun editExpense(
        original: ExpenseEntity,
        newCategory: String,
        newDescription: String,
        newAmount: Int,
        newDate: String,
        newTimeMillis: Long,
        newNote: String,
        successMsg: String
    ) {
        viewModelScope.launch {
            repository.editExpense(original, newCategory, newDescription, newAmount, newDate, newTimeMillis, newNote)
            recordActivity()
            _toastMessage.tryEmit(successMsg)
        }
    }

    fun deleteExpense(expense: ExpenseEntity, successMsg: String) {
        viewModelScope.launch {
            repository.deleteExpense(expense)
            recordActivity()
            _toastMessage.tryEmit(successMsg)
        }
    }

    // Computing Summaries
    fun buildMonthlyDailyRows(
        bills: List<BillEntity>,
        expenses: List<ExpenseEntity>,
        year: Int,
        month: Int
    ): List<DailySummaryRow> {
        val days = FormatUtils.daysInMonth(year, month)
        val billsByDate = bills.filter { it.collectionYear == year && it.collectionMonth == month }.groupBy { it.collectionDate }
        val expByDate = expenses.filter { it.expenseYear == year && it.expenseMonth == month }.groupBy { it.expenseDate }

        return (1..days).map { day ->
            val dateIso = FormatUtils.makeIsoDate(year, month, day)
            val list = billsByDate[dateIso].orEmpty()
            val expList = expByDate[dateIso].orEmpty()
            val total = list.sumOf { it.amount }
            val handed = list.filter { it.isHandedOver }.sumOf { it.amount }
            DailySummaryRow(
                dayOfMonth = day,
                dateStr = dateIso,
                totalAmount = total,
                billCount = list.size,
                customerCount = list.map { it.customerId.uppercase() }.distinct().size,
                handedOverAmount = handed,
                pendingAmount = total - handed,
                expenseAmount = expList.sumOf { it.amount }
            )
        }
    }

    fun buildCategorySummaries(expenses: List<ExpenseEntity>): List<CategoryExpenseSummary> {
        return expenses.groupBy { it.category }
            .map { (cat, list) ->
                CategoryExpenseSummary(category = cat, totalAmount = list.sumOf { it.amount }, count = list.size)
            }
            .sortedByDescending { it.totalAmount }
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
    fun savePdfToUri(uri: Uri, payload: PdfReportGenerator.ReportPayload, successMsg: String, errorPrefix: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val context = getApplication<Application>()
                    context.contentResolver.openOutputStream(uri)?.use { out ->
                        PdfReportGenerator.writeReportToStream(context, payload, out)
                    } ?: error("Cannot open destination file")
                }
            }
            _toastMessage.tryEmit(if (result.isSuccess) successMsg else "$errorPrefix: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}")
        }
    }

    fun sharePdf(payload: PdfReportGenerator.ReportPayload, chooserTitle: String, errorPrefix: String) {
        viewModelScope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                runCatching { PdfReportGenerator.writeReportToCacheFile(getApplication(), payload) }
            }
            fileResult.onSuccess { file ->
                runCatching {
                    BackupExportManager.shareFile(getApplication(), file, "application/pdf", chooserTitle)
                }.onFailure { err -> _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}") }
            }.onFailure { err -> _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}") }
        }
    }

    // Backup / Restore / CSV
    fun exportJsonBackupToUri(uri: Uri, successMsg: String, errorPrefix: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val json = BackupExportManager.buildJsonBackup(
                        repository.getAllBillsOnce(),
                        repository.getAllAuditLogsOnce(),
                        repository.getAllExpensesOnce(),
                        repository.getAllExpenseAuditLogsOnce(),
                        repository.getAllRemindersOnce()
                    )
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(json.toByteArray(Charsets.UTF_8))
                    } ?: error("Cannot open destination file")
                }
            }
            _toastMessage.tryEmit(if (result.isSuccess) successMsg else "$errorPrefix: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}")
        }
    }

    fun restoreJsonBackupFromUri(
        uri: Uri,
        replaceExisting: Boolean,
        successMsgBuilder: (Int, Int) -> String,
        errorPrefix: String
    ) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val text = getApplication<Application>().contentResolver.openInputStream(uri)?.use { input ->
                        input.bufferedReader(Charsets.UTF_8).readText()
                    } ?: error("Cannot read backup file")
                    val parsed = BackupExportManager.parseJsonBackup(text)
                    repository.restoreBackup(
                        parsed.bills, parsed.logs, parsed.expenses, parsed.expenseLogs, parsed.reminders, replaceExisting
                    )
                    ReminderScheduler.rescheduleAll(getApplication(), repository.getAllRemindersOnce())
                    Pair(parsed.bills.size, parsed.expenses.size)
                }
            }
            result.onSuccess { (b, e) -> _toastMessage.tryEmit(successMsgBuilder(b, e)) }
                .onFailure { err -> _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Invalid backup"}") }
        }
    }

    fun exportCsvToUri(uri: Uri, successMsg: String, errorPrefix: String) {
        viewModelScope.launch {
            val result = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = BackupExportManager.buildCombinedCsvExport(
                        repository.getAllBillsOnce(),
                        repository.getAllExpensesOnce()
                    )
                    getApplication<Application>().contentResolver.openOutputStream(uri)?.use { out ->
                        out.write(bytes)
                    } ?: error("Cannot open destination file")
                }
            }
            _toastMessage.tryEmit(if (result.isSuccess) successMsg else "$errorPrefix: ${result.exceptionOrNull()?.localizedMessage ?: "Error"}")
        }
    }

    fun shareCsv(chooserTitle: String, errorPrefix: String) {
        viewModelScope.launch {
            val fileResult = withContext(Dispatchers.IO) {
                runCatching {
                    val bytes = BackupExportManager.buildCombinedCsvExport(
                        repository.getAllBillsOnce(),
                        repository.getAllExpensesOnce()
                    )
                    BackupExportManager.writeBytesToCacheFile(getApplication(), "bill_collect_${FormatUtils.todayIso()}.csv", bytes)
                }
            }
            fileResult.onSuccess { file ->
                runCatching {
                    BackupExportManager.shareFile(getApplication(), file, "text/csv", chooserTitle)
                }.onFailure { err -> _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}") }
            }.onFailure { err -> _toastMessage.tryEmit("$errorPrefix: ${err.localizedMessage ?: "Error"}") }
        }
    }
}
