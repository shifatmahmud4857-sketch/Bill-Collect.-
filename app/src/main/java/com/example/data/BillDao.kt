package com.example.data

import androidx.room.Dao
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.Query
import androidx.room.Transaction
import androidx.room.Update
import kotlinx.coroutines.flow.Flow

@Dao
interface BillDao {
    // --- Bills ---
    @Query("SELECT * FROM bills ORDER BY collectionDate DESC, collectionTimeMillis DESC, id DESC")
    fun observeAllBills(): Flow<List<BillEntity>>

    @Query("SELECT * FROM bill_audit_logs ORDER BY changedAtMillis DESC, id DESC")
    fun observeAuditLogs(): Flow<List<BillAuditLogEntity>>

    @Query("SELECT * FROM bills ORDER BY collectionDate DESC, id DESC")
    suspend fun getAllBillsOnce(): List<BillEntity>

    @Query("SELECT * FROM bill_audit_logs ORDER BY changedAtMillis DESC, id DESC")
    suspend fun getAllAuditLogsOnce(): List<BillAuditLogEntity>

    @Query(
        "SELECT COUNT(*) FROM bills " +
            "WHERE UPPER(customerId) = UPPER(:customerId) " +
            "AND collectionYear = :year AND collectionMonth = :month"
    )
    suspend fun countBillsForCustomerInMonth(customerId: String, year: Int, month: Int): Int

    @Query(
        "SELECT COUNT(*) FROM bills " +
            "WHERE UPPER(customerId) = UPPER(:customerId) " +
            "AND collectionYear = :year AND collectionMonth = :month " +
            "AND id != :excludeId"
    )
    suspend fun countBillsForCustomerInMonthExcluding(
        customerId: String,
        year: Int,
        month: Int,
        excludeId: Long
    ): Int

    @Query(
        "SELECT * FROM bills " +
            "WHERE UPPER(customerId) = UPPER(:customerId) " +
            "ORDER BY collectionDate DESC, collectionTimeMillis DESC, id DESC " +
            "LIMIT 1"
    )
    suspend fun getLatestBillForCustomer(customerId: String): BillEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBill(bill: BillEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertBills(bills: List<BillEntity>)

    @Update
    suspend fun updateBill(bill: BillEntity)

    @Query("DELETE FROM bills WHERE id = :billId")
    suspend fun deleteBillById(billId: Long)

    @Query("DELETE FROM bills")
    suspend fun clearAllBills()

    @Query("UPDATE bills SET isHandedOver = :handedOver, handedOverAtMillis = :timestamp, updatedAtMillis = :timestamp WHERE id = :billId")
    suspend fun updateHandoverStatus(billId: Long, handedOver: Boolean, timestamp: Long?)

    @Query("UPDATE bills SET isHandedOver = :handedOver, handedOverAtMillis = :timestamp, updatedAtMillis = :now WHERE collectionDate = :date")
    suspend fun updateHandoverForDate(date: String, handedOver: Boolean, timestamp: Long?, now: Long)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLog(log: BillAuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertAuditLogs(logs: List<BillAuditLogEntity>)

    @Query("DELETE FROM bill_audit_logs")
    suspend fun clearAllAuditLogs()

    @Transaction
    suspend fun updateBillWithAudit(updated: BillEntity, auditLog: BillAuditLogEntity) {
        updateBill(updated)
        insertAuditLog(auditLog)
    }

    @Transaction
    suspend fun deleteBillWithAudit(billId: Long, auditLog: BillAuditLogEntity) {
        insertAuditLog(auditLog)
        deleteBillById(billId)
    }

    // --- Expenses ---
    @Query("SELECT * FROM expenses ORDER BY expenseDate DESC, expenseTimeMillis DESC, id DESC")
    fun observeAllExpenses(): Flow<List<ExpenseEntity>>

    @Query("SELECT * FROM expense_audit_logs ORDER BY changedAtMillis DESC, id DESC")
    fun observeExpenseAuditLogs(): Flow<List<ExpenseAuditLogEntity>>

    @Query("SELECT * FROM expenses ORDER BY expenseDate DESC, id DESC")
    suspend fun getAllExpensesOnce(): List<ExpenseEntity>

    @Query("SELECT * FROM expense_audit_logs ORDER BY changedAtMillis DESC, id DESC")
    suspend fun getAllExpenseAuditLogsOnce(): List<ExpenseAuditLogEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpense(expense: ExpenseEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenses(expenses: List<ExpenseEntity>)

    @Update
    suspend fun updateExpense(expense: ExpenseEntity)

    @Query("DELETE FROM expenses WHERE id = :expenseId")
    suspend fun deleteExpenseById(expenseId: Long)

    @Query("DELETE FROM expenses")
    suspend fun clearAllExpenses()

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenseAuditLog(log: ExpenseAuditLogEntity): Long

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertExpenseAuditLogs(logs: List<ExpenseAuditLogEntity>)

    @Query("DELETE FROM expense_audit_logs")
    suspend fun clearAllExpenseAuditLogs()

    @Transaction
    suspend fun updateExpenseWithAudit(updated: ExpenseEntity, auditLog: ExpenseAuditLogEntity) {
        updateExpense(updated)
        insertExpenseAuditLog(auditLog)
    }

    @Transaction
    suspend fun deleteExpenseWithAudit(expenseId: Long, auditLog: ExpenseAuditLogEntity) {
        insertExpenseAuditLog(auditLog)
        deleteExpenseById(expenseId)
    }

    // --- Reminders ---
    @Query("SELECT * FROM bill_reminders ORDER BY reminderDate ASC, customerId ASC")
    fun observeAllReminders(): Flow<List<BillReminderEntity>>

    @Query("SELECT * FROM bill_reminders ORDER BY reminderDate ASC, customerId ASC")
    suspend fun getAllRemindersOnce(): List<BillReminderEntity>

    @Query("SELECT * FROM bill_reminders WHERE UPPER(customerId) = UPPER(:customerId) LIMIT 1")
    suspend fun getReminderForCustomer(customerId: String): BillReminderEntity?

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun upsertReminder(reminder: BillReminderEntity)

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertReminders(reminders: List<BillReminderEntity>)

    @Query("DELETE FROM bill_reminders WHERE UPPER(customerId) = UPPER(:customerId)")
    suspend fun deleteReminderForCustomer(customerId: String)

    @Query("DELETE FROM bill_reminders")
    suspend fun clearAllReminders()

    // --- Full Backup / Restore Transactions ---
    @Transaction
    suspend fun replaceAllFromBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>,
        expenses: List<ExpenseEntity>,
        expenseLogs: List<ExpenseAuditLogEntity>,
        reminders: List<BillReminderEntity>
    ) {
        clearAllBills()
        clearAllAuditLogs()
        clearAllExpenses()
        clearAllExpenseAuditLogs()
        clearAllReminders()
        if (bills.isNotEmpty()) insertBills(bills)
        if (logs.isNotEmpty()) insertAuditLogs(logs)
        if (expenses.isNotEmpty()) insertExpenses(expenses)
        if (expenseLogs.isNotEmpty()) insertExpenseAuditLogs(expenseLogs)
        if (reminders.isNotEmpty()) insertReminders(reminders)
    }

    @Transaction
    suspend fun mergeFromBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>,
        expenses: List<ExpenseEntity>,
        expenseLogs: List<ExpenseAuditLogEntity>,
        reminders: List<BillReminderEntity>
    ) {
        if (bills.isNotEmpty()) insertBills(bills.map { it.copy(id = 0L) })
        if (logs.isNotEmpty()) insertAuditLogs(logs.map { it.copy(id = 0L) })
        if (expenses.isNotEmpty()) insertExpenses(expenses.map { it.copy(id = 0L) })
        if (expenseLogs.isNotEmpty()) insertExpenseAuditLogs(expenseLogs.map { it.copy(id = 0L) })
        if (reminders.isNotEmpty()) insertReminders(reminders)
    }
}
