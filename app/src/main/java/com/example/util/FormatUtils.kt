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
            if (ch in '0'..'9') sb.append(banglaDigits[ch - '0']) else sb.append(ch)
        }
        return sb.toString()
    }

    fun formatNumber(value: Int, language: AppLanguage): String =
        toLocalizedDigits(formatIndianGrouping(value.toLong()), language)

    fun formatCount(value: Int, language: AppLanguage): String =
        toLocalizedDigits(value.toString(), language)

    fun formatTaka(amount: Int, language: AppLanguage, includeSymbol: Boolean = true): String {
        val grouped = toLocalizedDigits(formatIndianGrouping(amount.toLong()), language)
        return when {
            includeSymbol -> "৳ $grouped"
            language == AppLanguage.BANGLA -> "$grouped টাকা"
            else -> "$grouped BDT"
        }
    }

    fun formatTakaWord(amount: Int, language: AppLanguage): String {
        val grouped = toLocalizedDigits(formatIndianGrouping(amount.toLong()), language)
        return if (language == AppLanguage.BANGLA) "$grouped টাকা" else "৳ $grouped"
    }

    private fun formatIndianGrouping(number: Long): String {
        val isNegative = number < 0
        val digits = kotlin.math.abs(number).toString()
        if (digits.length <= 3) return if (isNegative) "-$digits" else digits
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
        val result = "${sb.reverse()},$lastThree"
        return if (isNegative) "-$result" else result
    }

    fun todayIso(): String = formatDateIso(System.currentTimeMillis())

    fun formatDateIso(millis: Long): String = isoDateFormat.format(Date(millis))

    fun formatTimeDisplay(millis: Long): String = timeFormat.format(Date(millis))

    fun formatHourMinute(hour24: Int, minute: Int): String {
        val cal = Calendar.getInstance()
        cal.set(Calendar.HOUR_OF_DAY, hour24)
        cal.set(Calendar.MINUTE, minute)
        return timeFormat.format(cal.time)
    }

    fun currentHourMinute(): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        return Pair(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

    fun combineDateAndTimeMillis(isoDate: String, hour24: Int, minute: Int): Long {
        val (y, m, d) = parseDateParts(isoDate)
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(y, m - 1, d, hour24, minute, 0)
        return cal.timeInMillis
    }

    fun hourMinuteFromMillis(millis: Long): Pair<Int, Int> {
        val cal = Calendar.getInstance().apply { timeInMillis = millis }
        return Pair(cal.get(Calendar.HOUR_OF_DAY), cal.get(Calendar.MINUTE))
    }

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

    fun makeIsoDate(year: Int, month: Int, day: Int): String =
        String.format(Locale.US, "%04d-%02d-%02d", year, month, day)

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
        return toLocalizedDigits("$dayStr ${monthName(m, language)} $y", language)
    }

    fun formatDayMonth(isoDate: String, language: AppLanguage): String {
        val (_, m, d) = parseDateParts(isoDate)
        val dayStr = String.format(Locale.US, "%02d", d)
        return toLocalizedDigits("$dayStr ${monthName(m, language)}", language)
    }

    fun formatDateSlash(isoDate: String, language: AppLanguage): String {
        val (y, m, d) = parseDateParts(isoDate)
        return toLocalizedDigits(String.format(Locale.US, "%02d/%02d/%04d", d, m, y), language)
    }

    fun formatMonthYear(year: Int, month: Int, language: AppLanguage): String =
        toLocalizedDigits("${monthName(month, language)} $year", language)

    fun shiftDateByDays(isoDate: String, deltaDays: Int): String {
        val (y, m, d) = parseDateParts(isoDate)
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(y, m - 1, d)
        cal.add(Calendar.DAY_OF_MONTH, deltaDays)
        return formatDateIso(cal.timeInMillis)
    }

    fun shiftMonth(year: Int, month: Int, deltaMonths: Int): Pair<Int, Int> {
        val cal = Calendar.getInstance()
        cal.clear()
        cal.set(year, month - 1, 1)
        cal.add(Calendar.MONTH, deltaMonths)
        return Pair(cal.get(Calendar.YEAR), cal.get(Calendar.MONTH) + 1)
    }

    /**
     * Exact Next Collection Date (+1 month clamped safely to end of target month).
     * Example: 2026-12-21 -> 2027-01-21
     * Example: 2027-01-10 -> 2027-02-10
     * Example: 2027-03-05 -> 2027-04-05
     */
    fun computeNextCollectionDate(collectionDateIso: String): String {
        val (y, m, d) = parseDateParts(collectionDateIso)
        val (ny, nm) = shiftMonth(y, m, 1)
        val maxDay = daysInMonth(ny, nm)
        return makeIsoDate(ny, nm, d.coerceAtMost(maxDay))
    }

    /**
     * Reminder date is strictly 1 day before next collection date.
     * Example: 2027-01-21 -> 2027-01-20
     * Example: 2027-02-10 -> 2027-02-09
     * Example: 2027-04-05 -> 2027-04-04
     */
    fun computeReminderDate(nextCollectionDateIso: String): String {
        return shiftDateByDays(nextCollectionDateIso, -1)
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

    fun sanitizeCustomerIdDigits(raw: String): String = raw.filter { it.isDigit() }

    fun buildCustomerId(digits: String): String = "DI-${digits.trim()}"

    fun extractDigitsFromCustomerId(customerId: String): String =
        customerId.removePrefix("DI-").removePrefix("di-").filter { it.isDigit() }
}
