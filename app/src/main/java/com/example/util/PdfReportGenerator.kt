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
import java.io.File
import java.io.FileOutputStream
import java.io.OutputStream

object PdfReportGenerator {
    private const val PAGE_WIDTH = 595 // A4 width in PostScript points
    private const val PAGE_HEIGHT = 842 // A4 height
    private const val MARGIN = 32f

    private const val NAVY = 0xFF0B2545.toInt()
    private const val ROYAL = 0xFF134074.toInt()
    private const val SKY = 0xFF0EA5E9.toInt()
    private const val ICE_BG = 0xFFEFF6FF.toInt()
    private const val BORDER = 0xFFCBD5E1.toInt()
    private const val TEXT_DARK = 0xFF0F172A.toInt()
    private const val TEXT_MUTED = 0xFF475569.toInt()
    private const val GREEN = 0xFF0F766E.toInt()
    private const val AMBER = 0xFFB45309.toInt()

    data class ReportPayload(
        val title: String,
        val periodLabel: String,
        val fileName: String,
        val bills: List<BillEntity>,
        val language: AppLanguage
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
        FileOutputStream(file).use { out ->
            writeReportToStream(context, payload, out)
        }
        return file
    }

    private fun buildDocument(context: Context, payload: ReportPayload): PdfDocument {
        val baseTypeface = ResourcesCompat.getFont(context, R.font.hind_siliguri) ?: Typeface.DEFAULT
        val boldTypeface = Typeface.create(baseTypeface, Typeface.BOLD)
        val lang = payload.language

        val totalBills = payload.bills.size
        val uniqueCustomers = payload.bills.map { it.customerId.uppercase() }.distinct().size
        val totalAmount = payload.bills.sumOf { it.amount }
        val handedOverAmount = payload.bills.filter { it.isHandedOver }.sumOf { it.amount }
        val pendingAmount = totalAmount - handedOverAmount
        val generatedDate = "${FormatUtils.formatDateReadable(FormatUtils.todayIso(), lang)} • ${FormatUtils.formatTimeDisplay(System.currentTimeMillis())}"

        val pdf = PdfDocument()
        var pageNum = 1
        var page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
        var canvas = page.canvas
        var y = drawHeader(canvas, payload, boldTypeface, baseTypeface, generatedDate, pageNum)
        y = drawSummaryCards(
            canvas = canvas,
            startY = y + 14f,
            bold = boldTypeface,
            regular = baseTypeface,
            totalCustomers = uniqueCustomers,
            totalBills = totalBills,
            totalAmount = totalAmount,
            handedOverAmount = handedOverAmount,
            pendingAmount = pendingAmount,
            lang = lang
        )
        y = drawTableHeader(canvas, y + 16f, boldTypeface, lang)

        val rowHeight = 24f
        val footerReserve = 52f

        val textPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = baseTypeface
            textSize = 9.2f
            color = TEXT_DARK
        }
        val boldRowPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 9.2f
            color = TEXT_DARK
        }
        val linePaint = Paint().apply {
            color = BORDER
            strokeWidth = 0.7f
        }
        val zebraPaint = Paint().apply {
            color = ICE_BG
        }

        val sortedBills = payload.bills.sortedWith(
            compareBy<BillEntity> { it.collectionDate }.thenBy { it.customerId }
        )

        if (sortedBills.isEmpty()) {
            val emptyPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
                typeface = baseTypeface
                textSize = 11f
                color = TEXT_MUTED
                textAlign = Paint.Align.CENTER
            }
            canvas.drawText(
                if (lang == AppLanguage.BANGLA) "এই সময়ের কোনো বিল রেকর্ড নেই।" else "No bill records found for this period.",
                PAGE_WIDTH / 2f,
                y + 36f,
                emptyPaint
            )
            y += 56f
        } else {
            sortedBills.forEachIndexed { index, bill ->
                if (y + rowHeight > PAGE_HEIGHT - footerReserve) {
                    drawFooter(canvas, baseTypeface, generatedDate, pageNum)
                    pdf.finishPage(page)
                    pageNum++
                    page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
                    canvas = page.canvas
                    y = drawCompactPageHeader(canvas, payload, boldTypeface, baseTypeface, pageNum)
                    y = drawTableHeader(canvas, y + 10f, boldTypeface, lang)
                }

                if (index % 2 == 1) {
                    canvas.drawRect(MARGIN, y, PAGE_WIDTH - MARGIN, y + rowHeight, zebraPaint)
                }
                val textY = y + 15.5f

                // Columns: SL(30) | ID(62) | Name(125) | Address(125) | Amount(68) | Date(64) | Status(57)
                var cx = MARGIN + 4f
                textPaint.color = TEXT_MUTED
                canvas.drawText(FormatUtils.formatCount(index + 1, lang), cx, textY, textPaint)
                cx += 28f

                boldRowPaint.color = NAVY
                canvas.drawText(truncateText(bill.customerId, 11), cx, textY, boldRowPaint)
                cx += 62f

                textPaint.color = TEXT_DARK
                canvas.drawText(truncateText(bill.customerName, 20), cx, textY, textPaint)
                cx += 122f

                textPaint.color = TEXT_MUTED
                canvas.drawText(truncateText(bill.address, 20), cx, textY, textPaint)
                cx += 124f

                boldRowPaint.color = TEXT_DARK
                canvas.drawText(FormatUtils.formatTaka(bill.amount, lang), cx, textY, boldRowPaint)
                cx += 68f

                textPaint.color = TEXT_MUTED
                canvas.drawText(FormatUtils.formatDateSlash(bill.collectionDate, lang), cx, textY, textPaint)
                cx += 68f

                val statusText = if (bill.isHandedOver) {
                    if (lang == AppLanguage.BANGLA) "জমা" else "Paid"
                } else {
                    if (lang == AppLanguage.BANGLA) "বাকি" else "Due"
                }
                boldRowPaint.color = if (bill.isHandedOver) GREEN else AMBER
                canvas.drawText(statusText, cx, textY, boldRowPaint)

                y += rowHeight
                canvas.drawLine(MARGIN, y, PAGE_WIDTH - MARGIN, y, linePaint)
            }
        }

        // Totals Row
        if (y + 34f > PAGE_HEIGHT - footerReserve) {
            drawFooter(canvas, baseTypeface, generatedDate, pageNum)
            pdf.finishPage(page)
            pageNum++
            page = pdf.startPage(PdfDocument.PageInfo.Builder(PAGE_WIDTH, PAGE_HEIGHT, pageNum).create())
            canvas = page.canvas
            y = drawCompactPageHeader(canvas, payload, boldTypeface, baseTypeface, pageNum) + 12f
        }
        val totalBoxPaint = Paint().apply { color = NAVY }
        canvas.drawRoundRect(RectF(MARGIN, y + 8f, PAGE_WIDTH - MARGIN, y + 36f), 6f, 6f, totalBoxPaint)
        val totalTextPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = boldTypeface
            textSize = 10.5f
            color = Color.WHITE
        }
        val totalLabel = if (lang == AppLanguage.BANGLA) {
            "সর্বমোট বিল সংগ্রহ (${FormatUtils.formatCount(totalBills, lang)} টি বিল)"
        } else {
            "Total Bill Collection ($totalBills Bills)"
        }
        canvas.drawText(totalLabel, MARGIN + 12f, y + 26f, totalTextPaint)
        totalTextPaint.textAlign = Paint.Align.RIGHT
        canvas.drawText(
            FormatUtils.formatTaka(totalAmount, lang),
            PAGE_WIDTH - MARGIN - 12f,
            y + 26f,
            totalTextPaint
        )

        drawFooter(canvas, baseTypeface, generatedDate, pageNum)
        pdf.finishPage(page)
        return pdf
    }

    private fun drawHeader(
        canvas: Canvas,
        payload: ReportPayload,
        bold: Typeface,
        regular: Typeface,
        generatedDate: String,
        pageNum: Int
    ): Float {
        val headerHeight = 82f
        val bg = Paint().apply { color = NAVY }
        canvas.drawRoundRect(RectF(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + headerHeight), 10f, 10f, bg)

        val accent = Paint().apply { color = SKY }
        canvas.drawRect(MARGIN, MARGIN + headerHeight - 5f, PAGE_WIDTH - MARGIN, MARGIN + headerHeight, accent)

        val titlePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = 19f
            color = Color.WHITE
        }
        canvas.drawText("${AppConstants.APP_NAME} — ${payload.title}", MARGIN + 16f, MARGIN + 34f, titlePaint)

        val subPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regular
            textSize = 10.5f
            color = 0xFFBAE6FD.toInt()
        }
        canvas.drawText(payload.periodLabel, MARGIN + 16f, MARGIN + 55f, subPaint)

        val metaPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regular
            textSize = 8.5f
            color = 0xFFE2E8F0.toInt()
        }
        canvas.drawText(AppConstants.DEVELOPER_LOCATION, MARGIN + 16f, MARGIN + 70f, metaPaint)

        val rightPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regular
            textSize = 8.5f
            color = 0xFFCBD5E1.toInt()
            textAlign = Paint.Align.RIGHT
        }
        canvas.drawText(generatedDate, PAGE_WIDTH - MARGIN - 14f, MARGIN + 55f, rightPaint)
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN - 14f, MARGIN + 70f, rightPaint)

        return MARGIN + headerHeight
    }

    private fun drawCompactPageHeader(
        canvas: Canvas,
        payload: ReportPayload,
        bold: Typeface,
        regular: Typeface,
        pageNum: Int
    ): Float {
        val bg = Paint().apply { color = NAVY }
        canvas.drawRect(MARGIN, MARGIN, PAGE_WIDTH - MARGIN, MARGIN + 28f, bg)
        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = 11f
            color = Color.WHITE
        }
        canvas.drawText("${AppConstants.APP_NAME} • ${payload.title} (${payload.periodLabel})", MARGIN + 10f, MARGIN + 18f, p)
        p.typeface = regular
        p.textAlign = Paint.Align.RIGHT
        canvas.drawText("Page $pageNum", PAGE_WIDTH - MARGIN - 10f, MARGIN + 18f, p)
        return MARGIN + 28f
    }

    private fun drawSummaryCards(
        canvas: Canvas,
        startY: Float,
        bold: Typeface,
        regular: Typeface,
        totalCustomers: Int,
        totalBills: Int,
        totalAmount: Int,
        handedOverAmount: Int,
        pendingAmount: Int,
        lang: AppLanguage
    ): Float {
        val gap = 8f
        val available = PAGE_WIDTH - 2 * MARGIN
        val cardW = (available - gap * 3) / 4f
        val cardH = 52f

        val items = listOf(
            Triple(
                if (lang == AppLanguage.BANGLA) "মোট গ্রাহক / বিল" else "Customers / Bills",
                "${FormatUtils.formatCount(totalCustomers, lang)} / ${FormatUtils.formatCount(totalBills, lang)}",
                ROYAL
            ),
            Triple(
                if (lang == AppLanguage.BANGLA) "সর্বমোট বিল সংগ্রহ" else "Total Collection",
                FormatUtils.formatTaka(totalAmount, lang),
                NAVY
            ),
            Triple(
                if (lang == AppLanguage.BANGLA) "অফিসে জমা" else "Handed Over",
                FormatUtils.formatTaka(handedOverAmount, lang),
                GREEN
            ),
            Triple(
                if (lang == AppLanguage.BANGLA) "অফিসে বাকি" else "Pending Handover",
                FormatUtils.formatTaka(pendingAmount, lang),
                AMBER
            )
        )

        val bgPaint = Paint().apply { color = ICE_BG }
        val strokePaint = Paint().apply {
            color = BORDER
            style = Paint.Style.STROKE
            strokeWidth = 0.8f
        }
        val labelPaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regular
            textSize = 8.2f
            color = TEXT_MUTED
        }
        val valuePaint = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = 12f
        }

        items.forEachIndexed { idx, (label, value, color) ->
            val left = MARGIN + idx * (cardW + gap)
            val rect = RectF(left, startY, left + cardW, startY + cardH)
            canvas.drawRoundRect(rect, 6f, 6f, bgPaint)
            canvas.drawRoundRect(rect, 6f, 6f, strokePaint)
            canvas.drawText(label, left + 8f, startY + 18f, labelPaint)
            valuePaint.color = color
            canvas.drawText(value, left + 8f, startY + 38f, valuePaint)
        }
        return startY + cardH
    }

    private fun drawTableHeader(
        canvas: Canvas,
        startY: Float,
        bold: Typeface,
        lang: AppLanguage
    ): Float {
        val h = 24f
        val bg = Paint().apply { color = ROYAL }
        canvas.drawRect(MARGIN, startY, PAGE_WIDTH - MARGIN, startY + h, bg)

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = bold
            textSize = 9f
            color = Color.WHITE
        }
        val textY = startY + 15.5f
        var cx = MARGIN + 4f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "নং" else "#", cx, textY, p)
        cx += 28f
        canvas.drawText("ID", cx, textY, p)
        cx += 62f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "গ্রাহকের নাম" else "Customer Name", cx, textY, p)
        cx += 122f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "ঠিকানা" else "Address", cx, textY, p)
        cx += 124f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "বিল" else "Amount", cx, textY, p)
        cx += 68f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "তারিখ" else "Date", cx, textY, p)
        cx += 68f
        canvas.drawText(if (lang == AppLanguage.BANGLA) "অবস্থা" else "Status", cx, textY, p)

        return startY + h
    }

    private fun drawFooter(
        canvas: Canvas,
        regular: Typeface,
        generatedDate: String,
        pageNum: Int
    ) {
        val fy = PAGE_HEIGHT - 24f
        val line = Paint().apply {
            color = BORDER
            strokeWidth = 0.7f
        }
        canvas.drawLine(MARGIN, fy - 14f, PAGE_WIDTH - MARGIN, fy - 14f, line)

        val p = Paint(Paint.ANTI_ALIAS_FLAG).apply {
            typeface = regular
            textSize = 8.2f
            color = TEXT_MUTED
        }
        canvas.drawText(
            "${AppConstants.DEVELOPER_BY} ${AppConstants.DEVELOPER_NAME} • Contact: ${AppConstants.DEVELOPER_CONTACT}",
            MARGIN,
            fy,
            p
        )
        p.textAlign = Paint.Align.RIGHT
        canvas.drawText("Generated: $generatedDate • Page $pageNum", PAGE_WIDTH - MARGIN, fy, p)
    }

    private fun truncateText(text: String, maxChars: Int): String {
        return if (text.length <= maxChars) text else text.take(maxChars - 1) + "…"
    }
}
