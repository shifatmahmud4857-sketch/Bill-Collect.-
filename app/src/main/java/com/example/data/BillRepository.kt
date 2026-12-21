package com.example.data

import com.example.util.FormatUtils
import kotlinx.coroutines.flow.Flow

class BillRepository(private val billDao: BillDao) {
    val allBills: Flow<List<BillEntity>> = billDao.observeAllBills()
    val auditLogs: Flow<List<BillAuditLogEntity>> = billDao.observeAuditLogs()

    suspend fun getAllBillsOnce(): List<BillEntity> = billDao.getAllBillsOnce()
    suspend fun getAllAuditLogsOnce(): List<BillAuditLogEntity> = billDao.getAllAuditLogsOnce()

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

    suspend fun findLatestBillForCustomer(customerId: String): BillEntity? {
        return billDao.getLatestBillForCustomer(customerId)
    }

    suspend fun saveNewBill(
        customerId: String,
        customerName: String,
        address: String,
        amount: Int,
        collectionDate: String,
        isDuplicate: Boolean
    ): Long {
        val (year, month, _) = FormatUtils.parseDateParts(collectionDate)
        val now = System.currentTimeMillis()
        val bill = BillEntity(
            customerId = customerId.trim().uppercase(),
            customerName = customerName.trim(),
            address = address.trim(),
            amount = amount,
            collectionDate = collectionDate,
            collectionYear = year,
            collectionMonth = month,
            collectionTimeMillis = now,
            isHandedOver = false,
            handedOverAtMillis = null,
            isDuplicate = isDuplicate,
            createdAtMillis = now,
            updatedAtMillis = now
        )
        return billDao.insertBill(bill)
    }

    suspend fun editBill(
        original: BillEntity,
        newCustomerId: String,
        newCustomerName: String,
        newAddress: String,
        newAmount: Int,
        newDate: String
    ) {
        val now = System.currentTimeMillis()
        val (newYear, newMonth, _) = FormatUtils.parseDateParts(newDate)
        val normalizedId = newCustomerId.trim().uppercase()
        val normalizedName = newCustomerName.trim()
        val normalizedAddress = newAddress.trim()

        val hasOtherInMonth = billDao.countBillsForCustomerInMonthExcluding(
            customerId = normalizedId,
            year = newYear,
            month = newMonth,
            excludeId = original.id
        ) > 0

        val updated = original.copy(
            customerId = normalizedId,
            customerName = normalizedName,
            address = normalizedAddress,
            amount = newAmount,
            collectionDate = newDate,
            collectionYear = newYear,
            collectionMonth = newMonth,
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
    }

    suspend fun deleteBill(bill: BillEntity) {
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

    suspend fun restoreBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>,
        replaceExisting: Boolean
    ) {
        if (replaceExisting) {
            billDao.replaceAllFromBackup(bills, logs)
        } else {
            billDao.mergeFromBackup(bills, logs)
        }
    }
}
