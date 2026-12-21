package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.BillAuditLogEntity
import com.example.data.BillEntity
import com.example.data.BillReminderEntity
import com.example.data.ExpenseAuditLogEntity
import com.example.data.ExpenseEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object BackupExportManager {
    private const val BACKUP_VERSION = 2

    data class ParsedBackup(
        val bills: List<BillEntity>,
        val logs: List<BillAuditLogEntity>,
        val expenses: List<ExpenseEntity>,
        val expenseLogs: List<ExpenseAuditLogEntity>,
        val reminders: List<BillReminderEntity>,
        val exportedAtMillis: Long
    )

    fun buildJsonBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>,
        expenses: List<ExpenseEntity>,
        expenseLogs: List<ExpenseAuditLogEntity>,
        reminders: List<BillReminderEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "Bill Collect")
        root.put("version", BACKUP_VERSION)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val billsArray = JSONArray()
        bills.forEach { b ->
            billsArray.put(JSONObject().apply {
                put("id", b.id)
                put("customerId", b.customerId)
                put("customerName", b.customerName)
                put("address", b.address)
                put("amount", b.amount)
                put("previousBillAmount", b.previousBillAmount)
                put("previousPaymentStatus", b.previousPaymentStatus)
                put("collectionDate", b.collectionDate)
                put("collectionYear", b.collectionYear)
                put("collectionMonth", b.collectionMonth)
                put("collectionTimeMillis", b.collectionTimeMillis)
                put("isHandedOver", b.isHandedOver)
                b.handedOverAtMillis?.let { put("handedOverAtMillis", it) }
                put("isDuplicate", b.isDuplicate)
                put("createdAtMillis", b.createdAtMillis)
                put("updatedAtMillis", b.updatedAtMillis)
            })
        }
        root.put("bills", billsArray)

        val logsArray = JSONArray()
        logs.forEach { l ->
            logsArray.put(JSONObject().apply {
                put("id", l.id)
                put("billId", l.billId)
                put("action", l.action)
                put("oldCustomerId", l.oldCustomerId)
                put("oldCustomerName", l.oldCustomerName)
                put("oldAddress", l.oldAddress)
                put("oldAmount", l.oldAmount)
                put("oldDate", l.oldDate)
                l.newCustomerId?.let { put("newCustomerId", it) }
                l.newCustomerName?.let { put("newCustomerName", it) }
                l.newAddress?.let { put("newAddress", it) }
                l.newAmount?.let { put("newAmount", it) }
                l.newDate?.let { put("newDate", it) }
                put("changedAtMillis", l.changedAtMillis)
                put("changeDate", l.changeDate)
                put("changeTime", l.changeTime)
            })
        }
        root.put("auditLogs", logsArray)

        val expArray = JSONArray()
        expenses.forEach { e ->
            expArray.put(JSONObject().apply {
                put("id", e.id)
                put("category", e.category)
                put("description", e.description)
                put("amount", e.amount)
                put("expenseDate", e.expenseDate)
                put("expenseYear", e.expenseYear)
                put("expenseMonth", e.expenseMonth)
                put("expenseTimeMillis", e.expenseTimeMillis)
                put("note", e.note)
                put("createdAtMillis", e.createdAtMillis)
                put("updatedAtMillis", e.updatedAtMillis)
            })
        }
        root.put("expenses", expArray)

        val expLogArray = JSONArray()
        expenseLogs.forEach { l ->
            expLogArray.put(JSONObject().apply {
                put("id", l.id)
                put("expenseId", l.expenseId)
                put("action", l.action)
                put("oldCategory", l.oldCategory)
                put("oldDescription", l.oldDescription)
                put("oldAmount", l.oldAmount)
                put("oldDate", l.oldDate)
                put("oldNote", l.oldNote)
                l.newCategory?.let { put("newCategory", it) }
                l.newDescription?.let { put("newDescription", it) }
                l.newAmount?.let { put("newAmount", it) }
                l.newDate?.let { put("newDate", it) }
                l.newNote?.let { put("newNote", it) }
                put("changedAtMillis", l.changedAtMillis)
                put("changeDate", l.changeDate)
                put("changeTime", l.changeTime)
            })
        }
        root.put("expenseAuditLogs", expLogArray)

        val remArray = JSONArray()
        reminders.forEach { r ->
            remArray.put(JSONObject().apply {
                put("customerId", r.customerId)
                put("customerName", r.customerName)
                put("address", r.address)
                put("previousAmount", r.previousAmount)
                put("lastCollectionDate", r.lastCollectionDate)
                put("nextCollectionDate", r.nextCollectionDate)
                put("reminderDate", r.reminderDate)
                put("notificationId", r.notificationId)
                put("updatedAtMillis", r.updatedAtMillis)
            })
        }
        root.put("reminders", remArray)
        return root.toString(2)
    }

    fun parseJsonBackup(jsonString: String): ParsedBackup {
        val root = JSONObject(jsonString)

        val bills = mutableListOf<BillEntity>()
        val billsArr = root.optJSONArray("bills") ?: JSONArray()
        for (i in 0 until billsArr.length()) {
            val o = billsArr.getJSONObject(i)
            val date = o.getString("collectionDate")
            val (y, m, _) = FormatUtils.parseDateParts(date)
            bills.add(
                BillEntity(
                    id = o.optLong("id", 0L),
                    customerId = o.getString("customerId"),
                    customerName = o.getString("customerName"),
                    address = o.getString("address"),
                    amount = o.getInt("amount"),
                    previousBillAmount = o.optInt("previousBillAmount", 0),
                    previousPaymentStatus = o.optBoolean("previousPaymentStatus", true),
                    collectionDate = date,
                    collectionYear = o.optInt("collectionYear", y),
                    collectionMonth = o.optInt("collectionMonth", m),
                    collectionTimeMillis = o.optLong("collectionTimeMillis", System.currentTimeMillis()),
                    isHandedOver = o.optBoolean("isHandedOver", false),
                    handedOverAtMillis = if (o.has("handedOverAtMillis") && !o.isNull("handedOverAtMillis")) o.optLong("handedOverAtMillis") else null,
                    isDuplicate = o.optBoolean("isDuplicate", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val logs = mutableListOf<BillAuditLogEntity>()
        val logsArr = root.optJSONArray("auditLogs") ?: JSONArray()
        for (i in 0 until logsArr.length()) {
            val o = logsArr.getJSONObject(i)
            logs.add(
                BillAuditLogEntity(
                    id = o.optLong("id", 0L),
                    billId = o.optLong("billId", 0L),
                    action = o.getString("action"),
                    oldCustomerId = o.getString("oldCustomerId"),
                    oldCustomerName = o.getString("oldCustomerName"),
                    oldAddress = o.getString("oldAddress"),
                    oldAmount = o.getInt("oldAmount"),
                    oldDate = o.getString("oldDate"),
                    newCustomerId = o.optString("newCustomerId").takeIf { it.isNotBlank() && !o.isNull("newCustomerId") },
                    newCustomerName = o.optString("newCustomerName").takeIf { it.isNotBlank() && !o.isNull("newCustomerName") },
                    newAddress = o.optString("newAddress").takeIf { it.isNotBlank() && !o.isNull("newAddress") },
                    newAmount = if (o.has("newAmount") && !o.isNull("newAmount")) o.optInt("newAmount") else null,
                    newDate = o.optString("newDate").takeIf { it.isNotBlank() && !o.isNull("newDate") },
                    changedAtMillis = o.optLong("changedAtMillis", System.currentTimeMillis()),
                    changeDate = o.optString("changeDate", FormatUtils.todayIso()),
                    changeTime = o.optString("changeTime", "")
                )
            )
        }

        val expenses = mutableListOf<ExpenseEntity>()
        val expArr = root.optJSONArray("expenses") ?: JSONArray()
        for (i in 0 until expArr.length()) {
            val o = expArr.getJSONObject(i)
            val date = o.getString("expenseDate")
            val (y, m, _) = FormatUtils.parseDateParts(date)
            expenses.add(
                ExpenseEntity(
                    id = o.optLong("id", 0L),
                    category = o.getString("category"),
                    description = o.optString("description", ""),
                    amount = o.getInt("amount"),
                    expenseDate = date,
                    expenseYear = o.optInt("expenseYear", y),
                    expenseMonth = o.optInt("expenseMonth", m),
                    expenseTimeMillis = o.optLong("expenseTimeMillis", System.currentTimeMillis()),
                    note = o.optString("note", ""),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val expLogs = mutableListOf<ExpenseAuditLogEntity>()
        val expLogArr = root.optJSONArray("expenseAuditLogs") ?: JSONArray()
        for (i in 0 until expLogArr.length()) {
            val o = expLogArr.getJSONObject(i)
            expLogs.add(
                ExpenseAuditLogEntity(
                    id = o.optLong("id", 0L),
                    expenseId = o.optLong("expenseId", 0L),
                    action = o.getString("action"),
                    oldCategory = o.getString("oldCategory"),
                    oldDescription = o.optString("oldDescription", ""),
                    oldAmount = o.getInt("oldAmount"),
                    oldDate = o.getString("oldDate"),
                    oldNote = o.optString("oldNote", ""),
                    newCategory = o.optString("newCategory").takeIf { it.isNotBlank() && !o.isNull("newCategory") },
                    newDescription = o.optString("newDescription").takeIf { it.isNotBlank() && !o.isNull("newDescription") },
                    newAmount = if (o.has("newAmount") && !o.isNull("newAmount")) o.optInt("newAmount") else null,
                    newDate = o.optString("newDate").takeIf { it.isNotBlank() && !o.isNull("newDate") },
                    newNote = o.optString("newNote").takeIf { !o.isNull("newNote") },
                    changedAtMillis = o.optLong("changedAtMillis", System.currentTimeMillis()),
                    changeDate = o.optString("changeDate", FormatUtils.todayIso()),
                    changeTime = o.optString("changeTime", "")
                )
            )
        }

        val reminders = mutableListOf<BillReminderEntity>()
        val remArr = root.optJSONArray("reminders") ?: JSONArray()
        for (i in 0 until remArr.length()) {
            val o = remArr.getJSONObject(i)
            reminders.add(
                BillReminderEntity(
                    customerId = o.getString("customerId"),
                    customerName = o.getString("customerName"),
                    address = o.getString("address"),
                    previousAmount = o.getInt("previousAmount"),
                    lastCollectionDate = o.getString("lastCollectionDate"),
                    nextCollectionDate = o.getString("nextCollectionDate"),
                    reminderDate = o.getString("reminderDate"),
                    notificationId = o.optInt("notificationId", 1001),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        return ParsedBackup(
            bills = bills,
            logs = logs,
            expenses = expenses,
            expenseLogs = expLogs,
            reminders = reminders,
            exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis())
        )
    }

    fun buildCombinedCsvExport(bills: List<BillEntity>, expenses: List<ExpenseEntity>): ByteArray {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("=== BILLS ===")
        sb.appendLine("Customer ID,Customer Name,Address,Previous Bill (BDT),Current Bill (BDT),Previous Payment Status,Collection Date,Collection Time,Office Handover Status,Duplicate Entry")
        bills.sortedWith(compareByDescending<BillEntity> { it.collectionDate }.thenBy { it.customerId }).forEach { bill ->
            sb.appendLine(
                listOf(
                    csvEscape(bill.customerId),
                    csvEscape(bill.customerName),
                    csvEscape(bill.address),
                    bill.previousBillAmount.toString(),
                    bill.amount.toString(),
                    csvEscape(if (bill.previousPaymentStatus) "Yes" else "No"),
                    csvEscape(bill.collectionDate),
                    csvEscape(FormatUtils.formatTimeDisplay(bill.collectionTimeMillis)),
                    csvEscape(if (bill.isHandedOver) "Handed Over" else "Pending"),
                    csvEscape(if (bill.isDuplicate) "Yes" else "No")
                ).joinToString(",")
            )
        }
        sb.appendLine()
        sb.appendLine("=== EXPENSES ===")
        sb.appendLine("Category,Description,Amount (BDT),Date,Time,Note")
        expenses.sortedByDescending { it.expenseDate }.forEach { exp ->
            sb.appendLine(
                listOf(
                    csvEscape(exp.category),
                    csvEscape(exp.description),
                    exp.amount.toString(),
                    csvEscape(exp.expenseDate),
                    csvEscape(FormatUtils.formatTimeDisplay(exp.expenseTimeMillis)),
                    csvEscape(exp.note)
                ).joinToString(",")
            )
        }
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    private fun csvEscape(value: String): String = "\"${value.replace("\"", "\"\"")}\""

    fun writeBytesToCacheFile(context: Context, fileName: String, bytes: ByteArray): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val uri = FileProvider.getUriForFile(context, "${context.packageName}.fileprovider", file)
        val intent = Intent(Intent.ACTION_SEND).apply {
            type = mimeType
            putExtra(Intent.EXTRA_STREAM, uri)
            addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION)
        }
        val chooser = Intent.createChooser(intent, chooserTitle).apply {
            addFlags(Intent.FLAG_ACTIVITY_NEW_TASK)
        }
        context.startActivity(chooser)
    }
}
