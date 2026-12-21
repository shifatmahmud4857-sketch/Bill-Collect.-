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
    suspend fun countBillsForCustomerInMonth(
        customerId: String,
        year: Int,
        month: Int
    ): Int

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

    @Transaction
    suspend fun replaceAllFromBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>
    ) {
        clearAllBills()
        clearAllAuditLogs()
        if (bills.isNotEmpty()) insertBills(bills)
        if (logs.isNotEmpty()) insertAuditLogs(logs)
    }

    @Transaction
    suspend fun mergeFromBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>
    ) {
        if (bills.isNotEmpty()) {
            insertBills(bills.map { it.copy(id = 0L) })
        }
        if (logs.isNotEmpty()) {
            insertAuditLogs(logs.map { it.copy(id = 0L) })
        }
    }
}
