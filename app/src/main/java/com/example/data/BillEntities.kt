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
    val previousBillAmount: Int = 0,
    val previousPaymentStatus: Boolean = true, // true = হ্যাঁ (Yes), false = না (No)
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

@Entity(
    tableName = "expenses",
    indices = [
        Index(value = ["expenseDate"]),
        Index(value = ["expenseYear", "expenseMonth"]),
        Index(value = ["category"])
    ]
)
data class ExpenseEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val category: String,
    val description: String,
    val amount: Int,
    val expenseDate: String, // yyyy-MM-dd
    val expenseYear: Int,
    val expenseMonth: Int, // 1..12
    val expenseTimeMillis: Long,
    val note: String = "",
    val createdAtMillis: Long = System.currentTimeMillis(),
    val updatedAtMillis: Long = System.currentTimeMillis()
)

@Entity(
    tableName = "expense_audit_logs",
    indices = [
        Index(value = ["expenseId"]),
        Index(value = ["changedAtMillis"])
    ]
)
data class ExpenseAuditLogEntity(
    @PrimaryKey(autoGenerate = true) val id: Long = 0L,
    val expenseId: Long,
    val action: String, // EDIT or DELETE
    val oldCategory: String,
    val oldDescription: String,
    val oldAmount: Int,
    val oldDate: String,
    val oldNote: String = "",
    val newCategory: String? = null,
    val newDescription: String? = null,
    val newAmount: Int? = null,
    val newDate: String? = null,
    val newNote: String? = null,
    val changedAtMillis: Long,
    val changeDate: String,
    val changeTime: String
)

@Entity(
    tableName = "bill_reminders",
    indices = [Index(value = ["reminderDate"])]
)
data class BillReminderEntity(
    @PrimaryKey val customerId: String, // Unique per customer — prevents duplicate reminders
    val customerName: String,
    val address: String,
    val previousAmount: Int,
    val lastCollectionDate: String, // yyyy-MM-dd
    val nextCollectionDate: String, // yyyy-MM-dd (+1 month)
    val reminderDate: String,       // yyyy-MM-dd (1 day before nextCollectionDate)
    val notificationId: Int,
    val updatedAtMillis: Long = System.currentTimeMillis()
)

data class CustomerSummary(
    val customerId: String,
    val customerName: String,
    val latestAddress: String,
    val latestBillAmount: Int,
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
    val pendingAmount: Int,
    val expenseAmount: Int = 0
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

data class CategoryExpenseSummary(
    val category: String,
    val totalAmount: Int,
    val count: Int
)
