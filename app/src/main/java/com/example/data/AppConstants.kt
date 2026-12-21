package com.example.data

object AppConstants {
    const val APP_NAME = "Bill Collect"
    const val CUSTOMER_ID_PREFIX = "DI-"

    const val DEVELOPER_BY = "Developer By"
    const val DEVELOPER_NAME = "Shifat Mahmud"
    const val DEVELOPER_CONTACT = "01859214857"
    const val DEVELOPER_LOCATION = "Banskhali, Chittagong, Bangladesh"

    const val DEFAULT_AUTO_LOCK_MS = 60L * 60L * 1000L // 1 hour

    val PREDEFINED_ADDRESSES: List<String> = listOf(
        "চিন্নি পুকুর",
        "মিয়ার বাজার",
        "পাইরাং",
        "বণিক পাড়া / লস্কর পাড়া",
        "নেয়াজর পাড়া",
        "চুম্মা পাড়া",
        "নোয়া পাড়া",
        "ফকিরা মুড়া / বালুর চর"
    )

    val PRESET_AMOUNTS: List<Int> = listOf(
        500, 600, 700, 800, 900, 1000, 1100, 1200, 1300, 1400, 1500
    )

    const val ACTION_EDIT = "EDIT"
    const val ACTION_DELETE = "DELETE"
}
