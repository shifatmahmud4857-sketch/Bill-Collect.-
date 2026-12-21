package com.example.data

import androidx.room.Entity
import androidx.room.Index
import androidx.room.PrimaryKey

@Entity(
    tableName = "bills",
    indices = [
        Index(value = ["customerId"]),
        Index(value = ["collectionDate"]),
        Index(value = ["collectionYear", "collectionMonth"]),
        Index(value = ["address"])
    ]
)
data class BillEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val customerId: String,
    val customerName: String,
    val address: String,
    val amount: Int,
    val collectionDate: String, // yyyy-MM-dd
    val collectionYear: Int,
    val collectionMonth: Int, // 1..12
    val collectionTimeMillis: Long,
    val isHandedOver: Boolean = false,
    val handedOverAtMillis: Long? = null,
    val isDuplicate: Boolean = false,
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "bill_audit_logs",
    indices = [
        Index(value = ["billId"]),
        Index(value = ["changedAtMillis"])
    ]
)
data class BillAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val billId: Long,
    val action: String, // EDIT or DELETE
    val oldCustomerId: String,
    val oldCustomerName: String,
    val oldAddress: String,
    val oldAmount: Int,
    val oldDate: String,
    val newCustomerId: String? = null,
    val newCustomerName: String? = null,
    val newAddress: String? = null,
    val newAmount: Int? = null,
    val newDate: String? = null,
    val changedAtMillis: Long,
    val changeDate: String, // yyyy-MM-dd
    val changeTime: String  // hh:mm a
)

data class CustomerSummary(
    val customerId: String,
    val customerName: String,
    val latestAddress: String,
    val totalAmount: Int,
    val totalBills: Int,
    val lastPaymentDate: String,
    val monthsPaidCount: Int
)

data class DailySummaryRow(
    val dayOfMonth: Int,
    val dateStr: String,
    val totalAmount: Int,
    val billCount: Int,
    val customerCount: Int,
    val handedOverAmount: Int,
    val pendingAmount: Int
)

data class HandoverSummary(
    val totalBills: Int,
    val handedOverBills: Int,
    val pendingBills: Int,
    val totalAmount: Int,
    val handedOverAmount: Int,
    val pendingAmount: Int,
    val customerCount: Int
)
