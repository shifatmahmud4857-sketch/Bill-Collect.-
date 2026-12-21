package com.example.data

import com.example.notifications.ReminderScheduler
import com.example.util.FormatUtils
import kotlinx.coroutines.flow.Flow

class BillRepository(private val billDao: BillDao) {
    val allBills: Flow<List<BillEntity>> = billDao.observeAllBills()
    val auditLogs: Flow<List<BillAuditLogEntity>> = billDao.observeAuditLogs()
    val allExpenses: Flow<List<ExpenseEntity>> = billDao.observeAllExpenses()
    val expenseAuditLogs: Flow<List<ExpenseAuditLogEntity>> = billDao.observeExpenseAuditLogs()
    val allReminders: Flow<List<BillReminderEntity>> = billDao.observeAllReminders()

    suspend fun getAllBillsOnce(): List<BillEntity> = billDao.getAllBillsOnce()
    suspend fun getAllAuditLogsOnce(): List<BillAuditLogEntity> = billDao.getAllAuditLogsOnce()
    suspend fun getAllExpensesOnce(): List<ExpenseEntity> = billDao.getAllExpensesOnce()
    suspend fun getAllExpenseAuditLogsOnce(): List<ExpenseAuditLogEntity> = billDao.getAllExpenseAuditLogsOnce()
    suspend fun getAllRemindersOnce(): List<BillReminderEntity> = billDao.getAllRemindersOnce()

    suspend fun hasDuplicateInMonth(
        customerId: String,
        year: Int,
        month: Int,
        excludeId: Long? = null
    ): Boolean {
        val count = if (excludeId == null) {
            billDao.countBillsForCustomerInMonth(customerId, year, month)
        } else {
            billDao.countBillsForCustomerInMonthExcluding(customerId, year, month, excludeId)
        }
        return count > 0
    }

    suspend fun findLatestBillForCustomer(customerId: String): BillEntity? =
        billDao.getLatestBillForCustomer(customerId)

    suspend fun saveNewBill(
        customerId: String,
        customerName: String,
        address: String,
        previousBillAmount: Int,
        amount: Int,
        previousPaymentStatus: Boolean,
        collectionDate: String,
        collectionTimeMillis: Long,
        isDuplicate: Boolean
    ): Pair<Long, BillReminderEntity> {
        val (year, month, _) = FormatUtils.parseDateParts(collectionDate)
        val now = System.currentTimeMillis()
        val normalizedId = customerId.trim().uppercase()
        val bill = BillEntity(
            customerId = normalizedId,
            customerName = customerName.trim(),
            address = address.trim(),
            amount = amount,
            previousBillAmount = previousBillAmount,
            previousPaymentStatus = previousPaymentStatus,
            collectionDate = collectionDate,
            collectionYear = year,
            collectionMonth = month,
            collectionTimeMillis = collectionTimeMillis,
            isHandedOver = false,
            handedOverAtMillis = null,
            isDuplicate = isDuplicate,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        val id = billDao.insertBill(bill)
        val reminder = upsertReminderFromLatestBill(normalizedId)
            ?: buildReminderFromBill(bill)
        return id to reminder
    }

    suspend fun editBill(
        original: BillEntity,
        newCustomerId: String,
        newCustomerName: String,
        newAddress: String,
        newPreviousBillAmount: Int,
        newAmount: Int,
        newPreviousPaymentStatus: Boolean,
        newDate: String,
        newTimeMillis: Long,
        newIsHandedOver: Boolean
    ): Pair<BillReminderEntity?, String?> {
        val now = System.currentTimeMillis()
        val (newYear, newMonth, _) = FormatUtils.parseDateParts(newDate)
        val normalizedId = newCustomerId.trim().uppercase()

        val hasOtherInMonth = billDao.countBillsForCustomerInMonthExcluding(
            customerId = normalizedId,
            year = newYear,
            month = newMonth,
            excludeId = original.id
        ) > 0

        val updated = original.copy(
            customerId = normalizedId,
            customerName = newCustomerName.trim(),
            address = newAddress.trim(),
            previousBillAmount = newPreviousBillAmount,
            amount = newAmount,
            previousPaymentStatus = newPreviousPaymentStatus,
            collectionDate = newDate,
            collectionYear = newYear,
            collectionMonth = newMonth,
            collectionTimeMillis = newTimeMillis,
            isHandedOver = newIsHandedOver,
            handedOverAtMillis = if (newIsHandedOver) (original.handedOverAtMillis ?: now) else null,
            isDuplicate = original.isDuplicate || hasOtherInMonth,
            updatedAtMillis = now
        )

        val log = BillAuditLogEntity(
            billId = original.id,
            action = AppConstants.ACTION_EDIT,
            oldCustomerId = original.customerId,
            oldCustomerName = original.customerName,
            oldAddress = original.address,
            oldAmount = original.amount,
            oldDate = original.collectionDate,
            newCustomerId = updated.customerId,
            newCustomerName = updated.customerName,
            newAddress = updated.address,
            newAmount = updated.amount,
            newDate = updated.collectionDate,
            changedAtMillis = now,
            changeDate = FormatUtils.formatDateIso(now),
            changeTime = FormatUtils.formatTimeDisplay(now)
        )

        billDao.updateBillWithAudit(updated, log)

        // If customerId changed, refresh old customer's reminder (or remove if no bills remain)
        val removedOldCustomerId = if (!original.customerId.equals(normalizedId, ignoreCase = true)) {
            val refreshedOld = upsertReminderFromLatestBill(original.customerId)
            if (refreshedOld == null) original.customerId else null
        } else null

        val newReminder = upsertReminderFromLatestBill(normalizedId)
        return newReminder to removedOldCustomerId
    }

    suspend fun deleteBill(bill: BillEntity): Pair<BillReminderEntity?, Boolean> {
        val now = System.currentTimeMillis()
        val log = BillAuditLogEntity(
            billId = bill.id,
            action = AppConstants.ACTION_DELETE,
            oldCustomerId = bill.customerId,
            oldCustomerName = bill.customerName,
            oldAddress = bill.address,
            oldAmount = bill.amount,
            oldDate = bill.collectionDate,
            changedAtMillis = now,
            changeDate = FormatUtils.formatDateIso(now),
            changeTime = FormatUtils.formatTimeDisplay(now)
        )
        billDao.deleteBillWithAudit(bill.id, log)
        val remaining = upsertReminderFromLatestBill(bill.customerId)
        return remaining to (remaining == null)
    }

    private suspend fun upsertReminderFromLatestBill(customerId: String): BillReminderEntity? {
        val latest = billDao.getLatestBillForCustomer(customerId)
        return if (latest == null) {
            billDao.deleteReminderForCustomer(customerId)
            null
        } else {
            val reminder = buildReminderFromBill(latest)
            billDao.upsertReminder(reminder)
            reminder
        }
    }

    private fun buildReminderFromBill(bill: BillEntity): BillReminderEntity {
        val nextDate = FormatUtils.computeNextCollectionDate(bill.collectionDate)
        val reminderDate = FormatUtils.computeReminderDate(nextDate)
        return BillReminderEntity(
            customerId = bill.customerId.uppercase(),
            customerName = bill.customerName,
            address = bill.address,
            previousAmount = bill.amount,
            lastCollectionDate = bill.collectionDate,
            nextCollectionDate = nextDate,
            reminderDate = reminderDate,
            notificationId = ReminderScheduler.notificationIdForCustomer(bill.customerId),
            updatedAtMillis = System.currentTimeMillis()
        )
    }

    suspend fun toggleHandover(billId: Long, handedOver: Boolean) {
        val now = System.currentTimeMillis()
        billDao.updateHandoverStatus(
            billId = billId,
            handedOver = handedOver,
            timestamp = if (handedOver) now else null
        )
    }

    suspend fun setHandoverForDate(date: String, handedOver: Boolean) {
        val now = System.currentTimeMillis()
        billDao.updateHandoverForDate(
            date = date,
            handedOver = handedOver,
            timestamp = if (handedOver) now else null,
            now = now
        )
    }

    // --- Expenses ---
    suspend fun saveNewExpense(
        category: String,
        description: String,
        amount: Int,
        expenseDate: String,
        expenseTimeMillis: Long,
        note: String
    ): Long {
        val (year, month, _) = FormatUtils.parseDateParts(expenseDate)
        val now = System.currentTimeMillis()
        return billDao.insertExpense(
            ExpenseEntity(
                category = category.trim(),
                description = description.trim(),
                amount = amount,
                expenseDate = expenseDate,
                expenseYear = year,
                expenseMonth = month,
                expenseTimeMillis = expenseTimeMillis,
                note = note.trim(),
                createdAtMillis = now,
                updatedAtMillis = now
            )
        )
    }

    suspend fun editExpense(
        original: ExpenseEntity,
        newCategory: String,
        newDescription: String,
        newAmount: Int,
        newDate: String,
        newTimeMillis: Long,
        newNote: String
    ) {
        val now = System.currentTimeMillis()
        val (y, m, _) = FormatUtils.parseDateParts(newDate)
        val updated = original.copy(
            category = newCategory.trim(),
            description = newDescription.trim(),
            amount = newAmount,
            expenseDate = newDate,
            expenseYear = y,
            expenseMonth = m,
            expenseTimeMillis = newTimeMillis,
            note = newNote.trim(),
            updatedAtMillis = now
        )
        val log = ExpenseAuditLogEntity(
            expenseId = original.id,
            action = AppConstants.ACTION_EDIT,
            oldCategory = original.category,
            oldDescription = original.description,
            oldAmount = original.amount,
            oldDate = original.expenseDate,
            oldNote = original.note,
            newCategory = updated.category,
            newDescription = updated.description,
            newAmount = updated.amount,
            newDate = updated.expenseDate,
            newNote = updated.note,
            changedAtMillis = now,
            changeDate = FormatUtils.formatDateIso(now),
            changeTime = FormatUtils.formatTimeDisplay(now)
        )
        billDao.updateExpenseWithAudit(updated, log)
    }

    suspend fun deleteExpense(expense: ExpenseEntity) {
        val now = System.currentTimeMillis()
        val log = ExpenseAuditLogEntity(
            expenseId = expense.id,
            action = AppConstants.ACTION_DELETE,
            oldCategory = expense.category,
            oldDescription = expense.description,
            oldAmount = expense.amount,
            oldDate = expense.expenseDate,
            oldNote = expense.note,
            changedAtMillis = now,
            changeDate = FormatUtils.formatDateIso(now),
            changeTime = FormatUtils.formatTimeDisplay(now)
        )
        billDao.deleteExpenseWithAudit(expense.id, log)
    }

    suspend fun restoreBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>,
        expenses: List<ExpenseEntity>,
        expenseLogs: List<ExpenseAuditLogEntity>,
        reminders: List<BillReminderEntity>,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            billDao.replaceAllFromBackup(bills, logs, expenses, expenseLogs, reminders)
        } else {
            billDao.mergeFromBackup(bills, logs, expenses, expenseLogs, reminders)
        }
    }
}
