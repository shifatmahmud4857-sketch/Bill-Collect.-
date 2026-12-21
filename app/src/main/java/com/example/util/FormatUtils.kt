package com.example.util

import java.text.SimpleDateFormat
import java.util.Calendar
import java.util.Date
import java.util.Locale

enum class AppLanguage(val code: String) {
    BANGLA("bn"),
    ENGLISH("en");

    companion object {
        fun fromCode(code: String?): AppLanguage =
            if (code == "en") ENGLISH else BANGLA
    }
}

object FormatUtils {
    private val isoDateFormat: SimpleDateFormat
        get() = SimpleDateFormat("yyyy-MM-dd", Locale.US)

    private val timeFormat: SimpleDateFormat
        get() = SimpleDateFormat("hh:mm a", Locale.US)

    private val banglaDigits = charArrayOf('০', '১', '২', '৩', '৪', '৫', '৬', '৭', '৮', '৯')

    private val banglaMonths = listOf(
        "জানুয়ারি", "ফেব্রুয়ারি", "মার্চ", "এপ্রিল", "মে", "জুন",
        "জুলাই", "আগস্ট", "সেপ্টেম্বর", "অক্টোবর", "নভেম্বর", "ডিসেম্বর"
    )

    private val englishMonths = listOf(
        "January", "February", "March", "April", "May", "June",
        "July", "August", "September", "October", "November", "December"
    )

    fun toLocalizedDigits(input: String, language: AppLanguage): String {
        if (language != AppLanguage.BANGLA) return input
        val sb = StringBuilder(input.length)
        for (ch in input) {
            if (ch in '0'..'9') {
                sb.append(banglaDigits[ch - '0'])
            } else {
                sb.append(ch)
            }
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, language: AppLanguage): String {
        return toLocalizedDigits(formatIndianGrouping(value.toLong()), language)
    }

    fun formatCount(value: Int, language: AppLanguage): String {
        return toLocalizedDigits(value.toString(), language)
    }

    fun formatTaka(amount: Int, language: AppLanguage, includeSymbol: Boolean = true): String {
        val grouped = toLocalizedDigits(formatIndianGrouping(amount.toLong()), language)
        return when {
            includeSymbol && language == AppLanguage.BANGLA -> "৳ $grouped"
            includeSymbol -> "৳ $grouped"
            language == AppLanguage.BANGLA -> "$grouped টাকা"
            else -> "$grouped BDT"
        }
    }

    fun formatTakaWord(amount: Int, language: AppLanguage): String {
        val grouped = toLocalizedDigits(formatIndianGrouping(amount.toLong()), language)
        return if (language == AppLanguage.BANGLA) "$grouped টাকা" else "৳ $grouped"
    }

    /**
     * Bangladeshi / South Asian comma grouping: 1,23,45,678
     */
    private fun formatIndianGrouping(number: Long): String {
        val isNegative = number < 0
        val digits = kotlin.math.abs(number).toString()
        if (digits.length <= 3) {
            return if (isNegative) "-$digits" else digits
        }
        val lastThree = digits.takeLast(3)
        val remaining = digits.dropLast(3)
        val sb = StringBuilder()
        var count = 0
        for (i in remaining.length - 1 downTo 0) {
            sb.append(remaining[i])
            count++
            if (count == 2 && i != 0) {
                sb.append(',')
                count = 0
            }
        }
        val prefix = sb.reverse().toString()
        val result = "$prefix,$lastThree"
        return if (isNegative) "-$result" else result
    }

    fun todayIso(): String = formatDateIso(System.currentTimeMillis())

    fun formatDateIso(millis: Long): String = isoDateFormat.format(Date(millis))

    fun formatTimeDisplay(millis: Long): String = timeFormat.format(Date(millis))

    fun parseDateParts(isoDate: String): Triple<Int, Int, Int> {
        val parts = isoDate.split("-")
        return if (parts.size == 3) {
            val y = parts[0].toIntOrNull() ?: currentYear()
            val m = (parts[1].toIntOrNull() ?: currentMonth()).coerceIn(1, 12)
            val d = (parts[2].toIntOrNull() ?: 1).coerceIn(1, 31)
            Triple(y, m, d)
        } else {
            val cal = Calendar.getInstance()
            Triple(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1, cal.get(Calendar.DAY_OF_MONTH))
        }
    }

    fun makeIsoDate(year: Int, month: Int, day: Int): String {
        return String.format(Locale.US, "%04d-%02d-%02d", year, month, day)
    }

    fun currentYear(): Int = Calendar.getInstance().get(Calendar.YEAR)

    fun currentMonth(): Int = Calendar.getInstance().get(Calendar.MONTH) + 1

    fun daysInMonth(year: Int, month: Int): Int {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(Calendar.YEAR, year)
        cal.set(Calendar.MONTH, (month - 1).coerceIn(0, 11))
        cal.set(Calendar.DAY_OF_MONTH, 1)
        return cal.getActualMaximum(Calendar.DAY_OF_MONTH)
    }

    fun monthName(month: Int, language: AppLanguage): String {
        val idx = (month - 1).coerceIn(0, 11)
        return if (language == AppLanguage.BANGLA) banglaMonths[idx] else englishMonths[idx]
    }

    fun formatDateReadable(isoDate: String, language: AppLanguage): String {
        val (y, m, d) = parseDateParts(isoDate)
        val dayStr = String.format(Locale.US, "%02d", d)
        val monthStr = monthName(m, language)
        val raw = "$dayStr $monthStr $y"
        return toLocalizedDigits(raw, language)
    }

    fun formatDayMonth(isoDate: String, language: AppLanguage): String {
        val (_, m, d) = parseDateParts(isoDate)
        val dayStr = String.format(Locale.US, "%02d", d)
        val raw = "$dayStr ${monthName(m, language)}"
        return toLocalizedDigits(raw, language)
    }

    fun formatDateSlash(isoDate: String, language: AppLanguage): String {
        val (y, m, d) = parseDateParts(isoDate)
        val raw = String.format(Locale.US, "%02d/%02d/%04d", d, m, y)
        return toLocalizedDigits(raw, language)
    }

    fun formatMonthYear(year: Int, month: Int, language: AppLanguage): String {
        val raw = "${monthName(month, language)} $year"
        return toLocalizedDigits(raw, language)
    }

    fun shiftDateByDays(isoDate: String, deltaDays: Int): String {
        val (y, m, d) = parseDateParts(isoDate)
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year = y, month = m - 1, date = d)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return formatDateIso(cal.timeInMillis)
    }

    fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year = year, month = month - 1, date = 1)
        cal.add(Calendar.MONTH, deltaMonths)
        return Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    private fun Calendar.set(year: Int, month: Int, date: Int) {
        this.set(Calendar.YEAR, year)
        this.set(Calendar.MONTH, month)
        this.set(Calendar.DAY_OF_MONTH, date)
    }

    fun isoDateFromPickerUtcMillis(utcMillis: Long): String {
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.timeInMillis = utcMillis
        return makeIsoDate(
            cal.get(Calendar.YEAR),
            cal.get(Calendar.MONTH) + 1,
            cal.get(Calendar.DAY_OF_MONTH)
        )
    }

    fun pickerUtcMillisFromIsoDate(isoDate: String): Long {
        val (y, m, d) = parseDateParts(isoDate)
        val cal = Calendar.getInstance(java.util.TimeZone.getTimeZone("UTC"))
        cal.clear()
        cal.set(y, m - 1, d)
        return cal.timeInMillis
    }

    fun sanitizeCustomerIdDigits(raw: String): String {
        return raw.filter { it.isDigit() }
    }

    fun buildCustomerId(digits: String): String {
        return "DI-${digits.trim()}"
    }

    fun extractDigitsFromCustomerId(customerId: String): String {
        return customerId.removePrefix("DI-").removePrefix("di-").filter { it.isDigit() }
    }
}
