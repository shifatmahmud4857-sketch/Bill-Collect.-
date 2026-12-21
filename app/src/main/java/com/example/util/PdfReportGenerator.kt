package com.example.util

import android.content.Context
import android.graphics.Canvas
import android.graphics.Color
import android.graphics.Paint
import android.graphics.RectF
import android.graphics.Typeface
import android.graphics.pdf.PdfDocument
import androidx.core.content.res.ResourcesCompat
import com.example.R
import com.example.data.AppConstants
import com.example.data.BillEntity
import com.example.data.ExpenseEntity
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfReportGenerator {
    private const val PAGE_WIDTH = 595
    private const val PAGE_HEIGHT = 842
    private const val MARGIN = 30f

    private const val NAVY = 0xFF0B2545.toInt()
    private const val ROYAL = 0xFF134074.toInt()
    private const val SKY = 0xFF0EA5E9.toInt()
    private const val ICE_BG = 0xFFEFF6FF.toInt()
    private const val BORDER = 0xFFCBD5E1.toInt()
    private const val TEXT_DARK = 0xFF0F172A.toInt()
    private const val TEXT_MUTED = 0xFF475569.toInt()
    private const val GREEN = 0xFF0F766E.toInt()
    private const val AMBER = 0xFFB45309.toInt()
    private const val ROSE = 0xFFBE123C.toInt()

    data class ReportPayload(
        val title: String,
        val periodLabel: String,
        val fileName: String,
        val bills: List<BillEntity>,
        val expenses: List<ExpenseEntity> = emptyList(),
        val language: AppLanguage,
        val isExpenseOnly: Boolean = false
    )

    fun writeReportToStream(context: Context, payload: ReportPayload, out: OutputStream) {
        val doc = buildDocument(context, payload)
        try {
            doc.writeTo(out)
        } finally {
            doc.close()
        }
    }

    fun writeReportToCacheFile(context: Context, payload: ReportPayload): File {
        val dir = File(context.cacheDir, "reports").apply { mkdirs() }
        val file = File(dir, payload.fileName)
        FileOutputStream(file).use { out -> writeReportToStream(context, payload, out) }
        return file
    }

    private fun buildDocument(context: Context, payload: ReportPayload): PdfDocument {
        val base = ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT
        val bold = Typeface.create(base, Typeface.BOLD)
        val lang = payload.language
        val generated = "${FormatUtils.formatDateReadable(FormatUtils.todayIso(), lang)} • ${FormatUtils.formatTimeDisplay(System.currentTimeMillis())}"

        val pdf = PdfDocument()
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = drawHeader(canvas, payload, bold, base, generated, pageNum)

        val footerReserve = 54f
        val linePaint = Paint().apply { color = BORDER; strokeWidth = 0.7f }
        val zebraPaint = Paint().apply { color = ICE_BG }
        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = base; textSize = 8.8f; color = TEXT_DARK }
        val boldPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 8.8f; color = TEXT_DARK }

        fun nextPage() {
            drawFooter(canvas, base, generated, pageNum)
            pdf.finishPage(page)
            pageNum++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            y = drawCompactHeader(canvas, payload, bold, base, pageNum) + 12f
        }

        val totalBillsAmount = payload.bills.sumOf { it.amount }
        val handedOverAmount = payload.bills.filter { it.isHandedOver }.sumOf { it.amount }
        val pendingHandover = totalBillsAmount - handedOverAmount
        val totalExpenseAmount = payload.expenses.sumOf { it.amount }
        val netBalance = totalBillsAmount - totalExpenseAmount

        if (payload.isExpenseOnly) {
            y = drawSummaryRow(
                canvas, y + 12f, bold, base,
                listOf(
                    Triple(if (lang == AppLanguage.BANGLA) "মোট খরচ এন্ট্রি" else "Expense Entries", FormatUtils.formatCount(payload.expenses.size, lang), ROYAL),
                    Triple(if (lang == AppLanguage.BANGLA) "মোট খরচ" else "Total Expense", FormatUtils.formatTaka(totalExpenseAmount, lang), ROSE),
                    Triple(if (lang == AppLanguage.BANGLA) "ক্যাটাগরি সংখ্যা" else "Categories", FormatUtils.formatCount(payload.expenses.map { it.category }.distinct().size, lang), NAVY),
                    Triple(if (lang == AppLanguage.BANGLA) "রিপোর্ট সময়" else "Period", truncate(payload.periodLabel, 14), SKY)
                )
            )
            y = drawExpenseSectionHeader(canvas, y + 14f, bold, lang)
            val rowH = 23f
            payload.expenses.sortedBy { it.expenseDate }.forEachIndexed { idx, exp ->
                if (y + rowH > PAGE_HEIGHT - footerReserve) {
                    nextPage()
                    y = drawExpenseSectionHeader(canvas, y, bold, lang)
                }
                if (idx % 2 == 1) canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, zebraPaint)
                val ty = y + 15f
                var cx = MARGIN + 4f
                textPaint.color = TEXT_MUTED
                canvas.drawText(FormatUtils.formatCount(idx + 1, lang), cx, ty, textPaint); cx += 26f
                boldPaint.color = NAVY
                canvas.drawText(truncate(exp.category, 18), cx, ty, boldPaint); cx += 112f
                textPaint.color = TEXT_DARK
                canvas.drawText(truncate(exp.description, 26), cx, ty, textPaint); cx += 170f
                textPaint.color = TEXT_MUTED
                canvas.drawText(FormatUtils.formatDateSlash(exp.expenseDate, lang), cx, ty, textPaint); cx += 72f
                boldPaint.color = ROSE
                canvas.drawText(FormatUtils.formatTaka(exp.amount, lang), cx, ty, boldPaint)
                y += rowH
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            }
            if (y + 38f > PAGE_HEIGHT - footerReserve) nextPage()
            drawTotalStrip(
                canvas, y + 10f, bold,
                if (lang == AppLanguage.BANGLA) "সর্বমোট খরচ" else "Total Expense",
                FormatUtils.formatTaka(totalExpenseAmount, lang),
                ROSE
            )
        } else {
            // Combined Bill + Expense + Income/Expense Summary PDF
            y = drawSummaryRow(
                canvas, y + 12f, bold, base,
                listOf(
                    Triple(if (lang == AppLanguage.BANGLA) "মোট বিল আদায়" else "Total Collection", FormatUtils.formatTaka(totalBillsAmount, lang), NAVY),
                    Triple(if (lang == AppLanguage.BANGLA) "অফিসে জমা" else "Handed Over", FormatUtils.formatTaka(handedOverAmount, lang), GREEN),
                    Triple(if (lang == AppLanguage.BANGLA) "মোট খরচ" else "Total Expense", FormatUtils.formatTaka(totalExpenseAmount, lang), ROSE),
                    Triple(if (lang == AppLanguage.BANGLA) "অবশিষ্ট (আয়−খরচ)" else "Net Remaining", FormatUtils.formatTaka(netBalance, lang), ROYAL)
                )
            )
            y = drawBillTableHeader(canvas, y + 14f, bold, lang)
            val rowH = 22f
            val sortedBills = payload.bills.sortedWith(compareBy<BillEntity> { it.collectionDate }.thenBy { it.customerId })
            if (sortedBills.isEmpty()) {
                val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                    typeface = base; textSize = 10f; color = TEXT_MUTED; textAlign = Paint.Align.CENTER
                }
                canvas.drawText(
                    if (lang == AppLanguage.BANGLA) "কোনো বিল রেকর্ড নেই।" else "No bill records found.",
                    PAGE_WIDTH / 2f, y + 28f, emptyPaint
                )
                y += 42f
            } else {
                sortedBills.forEachIndexed { idx, bill ->
                    if (y + rowH > PAGE_HEIGHT - footerReserve) {
                        nextPage()
                        y = drawBillTableHeader(canvas, y, bold, lang)
                    }
                    if (idx % 2 == 1) canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, zebraPaint)
                    val ty = y + 14.5f
                    var cx = MARGIN + 4f
                    textPaint.color = TEXT_MUTED
                    canvas.drawText(FormatUtils.formatCount(idx + 1, lang), cx, ty, textPaint); cx += 22f
                    boldPaint.color = NAVY
                    canvas.drawText(truncate(bill.customerId, 9), cx, ty, boldPaint); cx += 52f
                    textPaint.color = TEXT_DARK
                    canvas.drawText(truncate(bill.customerName, 17), cx, ty, textPaint); cx += 102f
                    textPaint.color = TEXT_MUTED
                    canvas.drawText(truncate(bill.address, 16), cx, ty, textPaint); cx += 102f
                    boldPaint.color = TEXT_DARK
                    canvas.drawText(FormatUtils.formatTaka(bill.amount, lang), cx, ty, boldPaint); cx += 62f
                    textPaint.color = if (bill.previousPaymentStatus) GREEN else AMBER
                    canvas.drawText(if (bill.previousPaymentStatus) (if (lang == AppLanguage.BANGLA) "হ্যাঁ" else "Yes") else (if (lang == AppLanguage.BANGLA) "না" else "No"), cx, ty, textPaint); cx += 40f
                    textPaint.color = TEXT_MUTED
                    canvas.drawText(FormatUtils.formatDateSlash(bill.collectionDate, lang), cx, ty, textPaint); cx += 68f
                    boldPaint.color = if (bill.isHandedOver) GREEN else AMBER
                    canvas.drawText(if (bill.isHandedOver) (if (lang == AppLanguage.BANGLA) "জমা" else "Paid") else (if (lang == AppLanguage.BANGLA) "বাকি" else "Due"), cx, ty, boldPaint)
                    y += rowH
                    canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                }
            }

            // Expenses section inside combined PDF
            if (payload.expenses.isNotEmpty()) {
                if (y + 68f > PAGE_HEIGHT - footerReserve) nextPage() else y += 14f
                val secTitle = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 11f; color = ROSE }
                canvas.drawText(
                    if (lang == AppLanguage.BANGLA) "খরচের বিস্তারিত তালিকা (Expense Details)" else "Expense Details",
                    MARGIN, y + 10f, secTitle
                )
                y = drawExpenseSectionHeader(canvas, y + 16f, bold, lang)
                payload.expenses.sortedBy { it.expenseDate }.forEachIndexed { idx, exp ->
                    if (y + rowH > PAGE_HEIGHT - footerReserve) {
                        nextPage()
                        y = drawExpenseSectionHeader(canvas, y, bold, lang)
                    }
                    if (idx % 2 == 1) canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowH, zebraPaint)
                    val ty = y + 14.5f
                    var cx = MARGIN + 4f
                    textPaint.color = TEXT_MUTED
                    canvas.drawText(FormatUtils.formatCount(idx + 1, lang), cx, ty, textPaint); cx += 26f
                    boldPaint.color = NAVY
                    canvas.drawText(truncate(exp.category, 18), cx, ty, boldPaint); cx += 112f
                    textPaint.color = TEXT_DARK
                    canvas.drawText(truncate(exp.description, 26), cx, ty, textPaint); cx += 170f
                    textPaint.color = TEXT_MUTED
                    canvas.drawText(FormatUtils.formatDateSlash(exp.expenseDate, lang), cx, ty, textPaint); cx += 72f
                    boldPaint.color = ROSE
                    canvas.drawText(FormatUtils.formatTaka(exp.amount, lang), cx, ty, boldPaint)
                    y += rowH
                    canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
                }
            }

            // Final Income & Expense Summary Box
            if (y + 92f > PAGE_HEIGHT - footerReserve) nextPage() else y += 14f
            val boxRect = RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 78f)
            canvas.drawRoundRect(boxRect, 8f, 8f, Paint().apply { color = NAVY })
            val whiteBold = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 10f; color = Color.WHITE }
            val lightReg = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = base; textSize = 9.2f; color = 0xFFBAE6FD.toInt() }
            canvas.drawText(
                if (lang == AppLanguage.BANGLA) "আয় ও খরচের সারসংক্ষেপ (Income & Expense Summary)" else "Income & Expense Summary",
                MARGIN + 12f, y + 18f, whiteBold
            )
            canvas.drawText(
                "${if (lang == AppLanguage.BANGLA) "মোট বিল আদায়" else "Total Collection"}: ${FormatUtils.formatTaka(totalBillsAmount, lang)}",
                MARGIN + 12f, y + 36f, lightReg
            )
            canvas.drawText(
                "${if (lang == AppLanguage.BANGLA) "মোট খরচ" else "Total Expense"}: ${FormatUtils.formatTaka(totalExpenseAmount, lang)}",
                MARGIN + 200f, y + 36f, lightReg
            )
            canvas.drawText(
                "${if (lang == AppLanguage.BANGLA) "অবশিষ্ট টাকা (আয় − খরচ)" else "Remaining (Income − Expense)"}: ${FormatUtils.formatTaka(netBalance, lang)}",
                MARGIN + 360f, y + 36f, whiteBold
            )
            canvas.drawText(
                "${if (lang == AppLanguage.BANGLA) "অফিসে জমা" else "Office Handed Over"}: ${FormatUtils.formatTaka(handedOverAmount, lang)}",
                MARGIN + 12f, y + 58f, lightReg
            )
            canvas.drawText(
                "${if (lang == AppLanguage.BANGLA) "অফিসে বাকি" else "Pending Handover"}: ${FormatUtils.formatTaka(pendingHandover, lang)}",
                MARGIN + 200f, y + 58f, lightReg
            )
        }

        drawFooter(canvas, base, generated, pageNum)
        pdf.finishPage(page)
        return pdf
    }

    private fun drawHeader(
        canvas: Canvas, payload: ReportPayload, bold: Typeface, regular: Typeface, generated: String, pageNum: Int
    ): Float {
        val h = 78f
        canvas.drawRoundRect(RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + h), 10f, 10f, Paint().apply { color = NAVY })
        canvas.drawRect(MARGIN, MARGIN + h - 5f, PAGE_WIDTH - MARGIN, MARGIN + h, Paint().apply { color = SKY })

        val title = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 17.5f; color = Color.WHITE }
        canvas.drawText("${AppConstants.APP_NAME} — ${payload.title}", MARGIN + 14f, MARGIN + 30f, title)

        val sub = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = regular; textSize = 10f; color = 0xFFBAE6FD.toInt() }
        canvas.drawText(payload.periodLabel, MARGIN + 14f, MARGIN + 49f, sub)

        val meta = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = regular; textSize = 8.4f; color = 0xFFE2E8F0.toInt() }
        canvas.drawText("${AppConstants.DEVELOPER_LOCATION}  •  Contact: ${AppConstants.DEVELOPER_CONTACT}", MARGIN + 14f, MARGIN + 65f, meta)

        val right = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = regular; textSize = 8.2f; color = 0xFFCBD5E1.toInt(); textAlign = Paint.Align.RIGHT }
        canvas.drawText(generated, PAGE_WIDTH - MARGIN - 12f, MARGIN + 49f, right)
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN - 12f, MARGIN + 65f, right)
        return MARGIN + h
    }

    private fun drawCompactHeader(
        canvas: Canvas, payload: ReportPayload, bold: Typeface, regular: Typeface, pageNum: Int
    ): Float {
        canvas.drawRect(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 26f, Paint().apply { color = NAVY })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 10.5f; color = Color.WHITE }
        canvas.drawText("${AppConstants.APP_NAME} • ${payload.title} (${payload.periodLabel})", MARGIN + 10f, MARGIN + 17f, p)
        p.typeface = regular; p.textAlign = Paint.Align.RIGHT
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN - 10f, MARGIN + 17f, p)
        return MARGIN + 26f
    }

    private fun drawSummaryRow(
        canvas: Canvas, startY: Float, bold: Typeface, regular: Typeface, items: List<Triple<String, String, Int>>
    ): Float {
        val gap = 7f
        val cw = (PAGE_WIDTH - 2 * MARGIN - gap * 3) / 4f
        val ch = 48f
        val bg = Paint().apply { color = ICE_BG }
        val stroke = Paint().apply { color = BORDER; style = Paint.Style.STROKE; strokeWidth = 0.8f }
        val lbl = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = regular; textSize = 8f; color = TEXT_MUTED }
        val valP = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 11.2f }
        items.forEachIndexed { i, (label, value, color) ->
            val left = MARGIN + i * (cw + gap)
            val rect = RectF(left, startY, left + cw, startY + ch)
            canvas.drawRoundRect(rect, 6f, 6f, bg)
            canvas.drawRoundRect(rect, 6f, 6f, stroke)
            canvas.drawText(label, left + 7f, startY + 17f, lbl)
            valP.color = color
            canvas.drawText(value, left + 7f, startY + 36f, valP)
        }
        return startY + ch
    }

    private fun drawBillTableHeader(canvas: Canvas, startY: Float, bold: Typeface, lang: AppLanguage): Float {
        val h = 23f
        canvas.drawRect(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + h, Paint().apply { color = ROYAL })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 8.4f; color = Color.WHITE }
        val ty = startY + 15f
        var cx = MARGIN + 4f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "নং" else "#", cx, ty, p); cx += 22f
        canvas.drawText("ID", cx, ty, p); cx += 52f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "নাম" else "Name", cx, ty, p); cx += 102f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "ঠিকানা" else "Address", cx, ty, p); cx += 102f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "বিল" else "Amount", cx, ty, p); cx += 62f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "আগের" else "Prev", cx, ty, p); cx += 40f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "তারিখ" else "Date", cx, ty, p); cx += 68f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "জমা" else "Status", cx, ty, p)
        return startY + h
    }

    private fun drawExpenseSectionHeader(canvas: Canvas, startY: Float, bold: Typeface, lang: AppLanguage): Float {
        val h = 22f
        canvas.drawRect(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + h, Paint().apply { color = ROSE })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 8.5f; color = Color.WHITE }
        val ty = startY + 14.5f
        var cx = MARGIN + 4f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "নং" else "#", cx, ty, p); cx += 26f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "ক্যাটাগরি" else "Category", cx, ty, p); cx += 112f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "বিবরণ" else "Description", cx, ty, p); cx += 170f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "তারিখ" else "Date", cx, ty, p); cx += 72f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "পরিমাণ" else "Amount", cx, ty, p)
        return startY + h
    }

    private fun drawTotalStrip(canvas: Canvas, y: Float, bold: Typeface, label: String, value: String, color: Int) {
        canvas.drawRoundRect(RectF(MARGIN, y, PAGE_WIDTH - MARGIN, y + 28f), 6f, 6f, Paint().apply { this.color = color })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = bold; textSize = 10.5f; this.color = Color.WHITE }
        canvas.drawText(label, MARGIN + 12f, y + 18f, p)
        p.textAlign = Paint.Align.RIGHT
        canvas.drawText(value, PAGE_WIDTH - MARGIN - 12f, y + 18f, p)
    }

    private fun drawFooter(canvas: Canvas, regular: Typeface, generated: String, pageNum: Int) {
        val fy = PAGE_HEIGHT - 22f
        canvas.drawLine(MARGIN, fy - 14f, PAGE_WIDTH - MARGIN, fy - 14f, Paint().apply { color = BORDER; strokeWidth = 0.7f })
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply { typeface = regular; textSize = 8f; color = TEXT_MUTED }
        canvas.drawText("${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME} • ${AppConstants.DEVELOPER_LOCATION} • Contact: ${AppConstants.DEVELOPER_CONTACT}", MARGIN, fy, p)
        p.textAlign = Paint.Align.RIGHT
        canvas.drawText("$generated • P.$pageNum", PAGE_WIDTH - MARGIN, fy, p)
    }

    private fun truncate(text: String, max: Int): String = if (text.length <= max) text else text.take(max - 1) + "…"
}
