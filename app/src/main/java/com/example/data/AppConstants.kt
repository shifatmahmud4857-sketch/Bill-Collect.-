package com.example.data

object AppConstants {
    const val APP_NAME = "Bill Collect"
    const val CUSTOMER_ID_PREFIX = "DI-"

    const val DEVELOPER_BY = "Developer By"
    const val DEVELOPER_NAME = "Shifat Mahmud"
    const val DEVELOPER_CONTACT = "01859214857"
    const val DEVELOPER_LOCATION = "Banskhali, Chittagong, Bangladesh"

    const val DEFAULT_AUTO_LOCK_MS = 60L * 60L * 1000L // 60 minutes

    // Exact 9 predefined addresses
    val PREDEFINED_ADDRESSES: List<String> = listOf(
        "চিন্নি পুকুর",
        "মিয়ার বাজার",
        "পাইরাং",
        "বণিক পাড়া / লস্কর পাড়া",
        "নেয়াজর পাড়া",
        "চুম্মা পাড়া",
        "নোয়া পাড়া",
        "ফকিরা মুড়া / বালুর চর",
        "বাহার উল্লাহ"
    )

    val PRESET_AMOUNTS: List<Int> = listOf(
        500, 600, 700, 800, 900, 1000, 1100, 1200, 1300, 1400, 1500
    )

    // Exact 10 predefined expense categories
    val PREDEFINED_EXPENSE_CATEGORIES: List<String> = listOf(
        "অফিস ভাড়া",
        "ইন্টারনেট ব্যান্ডউইথ বিল",
        "বিদ্যুৎ বিল",
        "কর্মচারীর বেতন",
        "যাতায়াত খরচ",
        "খাবার খরচ",
        "যন্ত্রপাতি কেনা",
        "রাউটার / ONU / ক্যাবল খরচ",
        "মেরামত খরচ",
        "অন্যান্য খরচ"
    )

    const val ACTION_EDIT = "EDIT"
    const val ACTION_DELETE = "DELETE"

    const val REMINDER_CHANNEL_ID = "bill_collect_reminders"
    const val DEFAULT_REMINDER_HOUR = 9
    const val DEFAULT_REMINDER_MINUTE = 0
}
