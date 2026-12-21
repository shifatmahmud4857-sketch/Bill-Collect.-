package com.example.util

import android.content.Context
import android.content.Intent
import androidx.core.content.FileProvider
import com.example.data.BillAuditLogEntity
import com.example.data.BillEntity
import org.json.JSONArray
import org.json.JSONObject
import java.io.File
import java.io.FileOutputStream

object BackupExportManager {
    private const val BACKUP_VERSION = 1

    data class ParsedBackup(
        val bills: List<BillEntity>,
        val logs: List<BillAuditLogEntity>,
        val exportedAtMillis: Long
    )

    fun buildJsonBackup(
        bills: List<BillEntity>,
        logs: List<BillAuditLogEntity>
    ): String {
        val root = JSONObject()
        root.put("app", "Bill Collect")
        root.put("version", BACKUP_VERSION)
        root.put("exportedAtMillis", System.currentTimeMillis())

        val billsArray = JSONArray()
        bills.forEach { b ->
            val obj = JSONObject()
            obj.put("id", b.id)
            obj.put("customerId", b.customerId)
            obj.put("customerName", b.customerName)
            obj.put("address", b.address)
            obj.put("amount", b.amount)
            obj.put("collectionDate", b.collectionDate)
            obj.put("collectionYear", b.collectionYear)
            obj.put("collectionMonth", b.collectionMonth)
            obj.put("collectionTimeMillis", b.collectionTimeMillis)
            obj.put("isHandedOver", b.isHandedOver)
            if (b.handedOverAtMillis != null) {
                obj.put("handedOverAtMillis", b.handedOverAtMillis)
            }
            obj.put("isDuplicate", b.isDuplicate)
            obj.put("createdAtMillis", b.createdAtMillis)
            obj.put("updatedAtMillis", b.updatedAtMillis)
            billsArray.put(obj)
        }
        root.put("bills", billsArray)

        val logsArray = JSONArray()
        logs.forEach { l ->
            val obj = JSONObject()
            obj.put("id", l.id)
            obj.put("billId", l.billId)
            obj.put("action", l.action)
            obj.put("oldCustomerId", l.oldCustomerId)
            obj.put("oldCustomerName", l.oldCustomerName)
            obj.put("oldAddress", l.oldAddress)
            obj.put("oldAmount", l.oldAmount)
            obj.put("oldDate", l.oldDate)
            l.newCustomerId?.let { obj.put("newCustomerId", it) }
            l.newCustomerName?.let { obj.put("newCustomerName", it) }
            l.newAddress?.let { obj.put("newAddress", it) }
            l.newAmount?.let { obj.put("newAmount", it) }
            l.newDate?.let { obj.put("newDate", it) }
            obj.put("changedAtMillis", l.changedAtMillis)
            obj.put("changeDate", l.changeDate)
            obj.put("changeTime", l.changeTime)
            logsArray.put(obj)
        }
        root.put("auditLogs", logsArray)
        return root.toString(2)
    }

    fun parseJsonBackup(jsonString: String): ParsedBackup {
        val root = JSONObject(jsonString)
        val billsArray = root.optJSONArray("bills") ?: JSONArray()
        val bills = mutableListOf<BillEntity>()
        for (i in 0 until billsArray.length()) {
            val o = billsArray.getJSONObject(i)
            val date = o.getString("collectionDate")
            val (y, m, _) = FormatUtils.parseDateParts(date)
            bills.add(
                BillEntity(
                    id = o.optLong("id", 0L),
                    customerId = o.getString("customerId"),
                    customerName = o.getString("customerName"),
                    address = o.getString("address"),
                    amount = o.getInt("amount"),
                    collectionDate = date,
                    collectionYear = o.optInt("collectionYear", y),
                    collectionMonth = o.optInt("collectionMonth", m),
                    collectionTimeMillis = o.optLong("collectionTimeMillis", System.currentTimeMillis()),
                    isHandedOver = o.optBoolean("isHandedOver", false),
                    handedOverAtMillis = if (o.has("handedOverAtMillis") && !o.isNull("handedOverAtMillis")) {
                        o.optLong("handedOverAtMillis")
                    } else null,
                    isDuplicate = o.optBoolean("isDuplicate", false),
                    createdAtMillis = o.optLong("createdAtMillis", System.currentTimeMillis()),
                    updatedAtMillis = o.optLong("updatedAtMillis", System.currentTimeMillis())
                )
            )
        }

        val logsArray = root.optJSONArray("auditLogs") ?: JSONArray()
        val logs = mutableListOf<BillAuditLogEntity>()
        for (i in 0 until logsArray.length()) {
            val o = logsArray.getJSONObject(i)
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

        return ParsedBackup(
            bills = bills,
            logs = logs,
            exportedAtMillis = root.optLong("exportedAtMillis", System.currentTimeMillis())
        )
    }

    /**
     * Generates UTF-8 with BOM CSV so Microsoft Excel opens Bengali text cleanly.
     */
    fun buildCsvExport(bills: List<BillEntity>): ByteArray {
        val sb = StringBuilder()
        sb.append('\uFEFF')
        sb.appendLine("Customer ID,Customer Name,Address,Amount (BDT),Collection Date,Year,Month,Office Handover Status,Duplicate Entry")
        bills.sortedWith(compareByDescending<BillEntity> { it.collectionDate }.thenBy { it.customerId })
            .forEach { bill ->
                val status = if (bill.isHandedOver) "Handed Over" else "Pending"
                val dup = if (bill.isDuplicate) "Yes" else "No"
                sb.appendLine(
                    listOf(
                        csvEscape(bill.customerId),
                        csvEscape(bill.customerName),
                        csvEscape(bill.address),
                        bill.amount.toString(),
                        csvEscape(bill.collectionDate),
                        bill.collectionYear.toString(),
                        bill.collectionMonth.toString(),
                        csvEscape(status),
                        csvEscape(dup)
                    ).joinToString(",")
                )
            }
        return sb.toString().toByteArray(Charsets.UTF_8)
    }

    private fun csvEscape(value: String): String {
        val escaped = value.replace("\"", "\"\"")
        return "\"$escaped\""
    }

    fun writeBytesToCacheFile(context: Context, fileName: String, bytes: ByteArray): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, fileName)
        FileOutputStream(file).use { it.write(bytes) }
        return file
    }

    fun shareFile(context: Context, file: File, mimeType: String, chooserTitle: String) {
        val authority = "${context.packageName}.fileprovider"
        val uri = FileProvider.getUriForFile(context, authority, file)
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
