package com.example.ui

import com.example.util.AppLanguage

class UiStrings(val lang: AppLanguage) {
    private fun t(bn: String, en: String): String =
        if (lang == AppLanguage.BANGLA) bn else en

    // Brand & Navigation
    val appName get() = "Bill Collect"
    val appSubtitle get() = t("ওয়াইফাই ও আইএসপি বিল সংগ্রহ", "WiFi & ISP Bill Collection")
    val menuDashboard get() = t("ড্যাশবোর্ড", "Dashboard")
    val menuNewBill get() = t("নতুন বিল সংগ্রহ", "New Bill Collection")
    val menuAllBills get() = t("সকল বিল", "All Bills")
    val menuDailyReport get() = t("দৈনিক রিপোর্ট", "Daily Report")
    val menuMonthlyReport get() = t("মাসিক রিপোর্ট", "Monthly Report")
    val menuCustomerHistory get() = t("গ্রাহক ইতিহাস", "Customer History")
    val menuYearlyHistory get() = t("বার্ষিক ইতিহাস", "Yearly History")
    val menuOfficeHandover get() = t("অফিস হ্যান্ডওভার", "Office Handover")
    val menuPdfReports get() = t("পিডিএফ রিপোর্ট", "PDF Reports")
    val menuSettings get() = t("সেটিংস", "Settings")
    val menuAuditHistory get() = t("এডিট ও ডিলিট ইতিহাস", "Edit & Delete History")

    // Bottom bar short labels
    val navHome get() = t("হোম", "Home")
    val navNew get() = t("নতুন বিল", "New Bill")
    val navBills get() = t("বিল", "Bills")
    val navHandover get() = t("জমা", "Handover")
    val navReports get() = t("রিপোর্ট", "Reports")

    // Common
    val save get() = t("সংরক্ষণ করুন", "Save")
    val cancel get() = t("বাতিল", "Cancel")
    val continueBtn get() = t("চালিয়ে যান", "Continue")
    val confirmDelete get() = t("নিশ্চিত মুছুন", "Confirm Delete")
    val edit get() = t("এডিট", "Edit")
    val delete get() = t("মুছুন", "Delete")
    val close get() = t("বন্ধ করুন", "Close")
    val search get() = t("খুঁজুন...", "Search...")
    val all get() = t("সব", "All")
    val today get() = t("আজ", "Today")
    val date get() = t("তারিখ", "Date")
    val month get() = t("মাস", "Month")
    val year get() = t("বছর", "Year")
    val amount get() = t("বিলের পরিমাণ", "Bill Amount")
    val address get() = t("ঠিকানা", "Address")
    val customerId get() = t("গ্রাহক আইডি", "Customer ID")
    val customerName get() = t("গ্রাহকের নাম", "Customer Name")
    val status get() = t("অবস্থা", "Status")
    val handedOver get() = t("হিসাব বুঝিয়ে দেওয়া হয়েছে", "Handed Over to Office")
    val handedOverShort get() = t("অফিসে জমা", "Handed Over")
    val pendingHandover get() = t("বাকি আছে", "Pending")
    val duplicateTag get() = t("ডুপ্লিকেট এন্ট্রি", "Duplicate Entry")
    val offlineBadge get() = t("অফলাইন নিরাপদ", "Offline Ready")
    val noRecords get() = t("কোনো রেকর্ড পাওয়া যায়নি", "No records found")
    val billsUnit get() = t("টি বিল", "bills")
    val customersUnit get() = t("জন গ্রাহক", "customers")

    // Dashboard (All 8 metrics)
    val dashGreeting get() = t("বিল সংগ্রহ ড্যাশবোর্ড", "Collection Dashboard")
    val dashTodayTotal get() = t("আজকের মোট বিল সংগ্রহ", "Today's Total Collection")
    val dashMonthTotal get() = t("চলতি মাসের মোট সংগ্রহ", "This Month's Total Collection")
    val dashTodayCustomers get() = t("আজ বিল দিয়েছেন", "Customers Paid Today")
    val dashMonthBills get() = t("চলতি মাসে মোট বিল", "Total Bills This Month")
    val dashTodayHandedOver get() = t("আজ অফিসে জমা", "Handed Over Today")
    val dashPendingAmount get() = t("অফিসে এখনো বাকি", "Pending Handover")
    val dashTodayBillCount get() = t("আজকের মোট বিলের সংখ্যা", "Today's Bill Count")
    val dashMonthlyCollection get() = t("মাসিক মোট সংগ্রহ", "Monthly Total Collection")
    val dashQuickActions get() = t("দ্রুত কাজ", "Quick Actions")
    val dashRecentBills get() = t("সাম্প্রতিক বিলসমূহ", "Recent Collections")
    val dashViewAll get() = t("সব দেখুন", "View All")
    val dashMonthTrend get() = t("গত ৭ দিনের সংগ্রহ", "Last 7 Days Trend")
    val dashSecurityTip get() = t("নিরাপত্তার জন্য ৪ ডিজিটের PIN চালু করুন", "Enable a 4-digit PIN lock for security")
    val dashSetupPin get() = t("PIN সেট", "Set PIN")

    // New Bill Form
    val formTitle get() = t("নতুন বিল সংগ্রহ ফর্ম", "New Bill Collection Form")
    val formIdHelper get() = t("শুধু সংখ্যা লিখুন (DI- স্বয়ংক্রিয়ভাবে থাকবে)", "Enter digits only (DI- is fixed)")
    val formIdPlaceholder get() = t("001", "001")
    val formNamePlaceholder get() = t("গ্রাহকের সম্পূর্ণ নাম লিখুন", "Enter full customer name")
    val formSelectAddress get() = t("ঠিকানা নির্বাচন করুন", "Select Address")
    val formAutoFilled get() = t("পুরোনো গ্রাহকের তথ্য স্বয়ংক্রিয়ভাবে পূরণ হয়েছে", "Existing customer details auto-filled")
    val formSelectAmount get() = t("বিলের পরিমাণ নির্বাচন করুন", "Select Bill Amount")
    val formCustomAmountOption get() = t("কাস্টম পরিমাণ (নিজে লিখুন)", "Custom Amount")
    val formCustomAmountLabel get() = t("টাকার পরিমাণ লিখুন", "Enter Custom Amount (BDT)")
    val formCollectionDate get() = t("সংগ্রহের তারিখ", "Collection Date")
    val formPickDate get() = t("তারিখ পরিবর্তন করুন", "Change Date")
    val saveBillButton get() = t("বিল সংরক্ষণ করুন", "Save Bill")
    val billSavedSuccess get() = t("বিল সফলভাবে সংরক্ষিত হয়েছে", "Bill saved successfully")
    val validationIdRequired get() = t("অনুগ্রহ করে গ্রাহক আইডি সংখ্যা লিখুন", "Please enter Customer ID digits")
    val validationNameRequired get() = t("অনুগ্রহ করে গ্রাহকের নাম লিখুন", "Please enter Customer Name")
    val validationAddressRequired get() = t("অনুগ্রহ করে ঠিকানা নির্বাচন করুন", "Please select an address")
    val validationAmountInvalid get() = t("সঠিক বিলের পরিমাণ দিন", "Please enter a valid bill amount")

    // Duplicate Alert (Exact Bangla wording required by prompt)
    val duplicateTitle get() = t("সতর্কবার্তা: ডুপ্লিকেট বিল", "Duplicate Bill Alert")
    val duplicateMessage get() = t(
        "এই গ্রাহকের এই মাসের বিল ইতিমধ্যে জমা হয়েছে। আপনি কি দ্বিতীয়বার বিল এন্ট্রি করতে চান?",
        "This customer's bill for this month has already been collected. Do you want to enter a duplicate bill?"
    )

    // Delete Confirmation (Exact Bangla wording required by prompt)
    val deleteTitle get() = t("বিল মুছে ফেলার নিশ্চিতকরণ", "Delete Confirmation")
    val deleteMessage get() = t(
        "আপনি কি নিশ্চিতভাবে এই বিলটি মুছে ফেলতে চান?",
        "Are you sure you want to delete this bill?"
    )
    val billDeletedSuccess get() = t("বিল মুছে ফেলা হয়েছে (অডিট ইতিহাসে সংরক্ষিত)", "Bill deleted (recorded in audit history)")
    val billUpdatedSuccess get() = t("বিল আপডেট করা হয়েছে (এডিট ইতিহাসে সংরক্ষিত)", "Bill updated (recorded in edit history)")

    // Daily Report & Closing
    val dailyClosingTitle get() = t("দৈনিক ক্লোজিং রিপোর্ট", "Daily Closing Report")
    val dailyTotalCollection get() = t("আজকের মোট বিল সংগ্রহ", "Total Collection")
    val dailyTotalCustomers get() = t("মোট গ্রাহক সংখ্যা", "Total Customers")
    val dailyHandedBills get() = t("অফিসে জমা বিল", "Handed Over Bills")
    val dailyHandedAmount get() = t("অফিসে জমা টাকা", "Handed Over Amount")
    val dailyPendingBills get() = t("বাকি বিলের সংখ্যা", "Pending Bills")
    val dailyPendingAmount get() = t("বাকি টাকার পরিমাণ", "Pending Amount")

    // Monthly Report
    val monthlyGrandTotal get() = t("মাসের সর্বমোট সংগ্রহ", "Monthly Grand Total")
    val prevMonth get() = t("আগের মাস", "Prev Month")
    val nextMonth get() = t("পরের মাস", "Next Month")

    // Yearly & Search
    val searchHint get() = t("আইডি (DI-001) বা নাম লিখুন...", "Search ID (DI-001) or name...")
    val filterAllMonths get() = t("সব মাস", "All Months")
    val filterAllAddresses get() = t("সব ঠিকানা", "All Addresses")
    val filterAllYears get() = t("সব বছর", "All Years")
    val clearFilters get() = t("ফিল্টার মুছুন", "Clear Filters")

    // Customer History
    val totalPaid get() = t("মোট জমা", "Total Paid")
    val totalMonths get() = t("মাস সংখ্যা", "Months")
    val paymentHistory get() = t("সম্পূর্ণ বিল ইতিহাস", "Complete Payment History")
    val lastPayment get() = t("সর্বশেষ বিল", "Last Payment")

    // Office Handover
    val handoverSummary get() = t("অফিস হ্যান্ডওভার সারাংশ", "Office Handover Summary")
    val handoverMarkAll get() = t("সব জমা দিন", "Mark All Paid")
    val handoverClearAll get() = t("সব আনচেক করুন", "Uncheck All")
    val colCustomerId get() = t("আইডি", "ID")
    val colName get() = t("নাম", "Name")
    val colBill get() = t("বিল", "Bill")
    val colHandover get() = t("অফিসে জমা", "Office")

    // Audit History
    val auditTitle get() = t("এডিট ও ডিলিট ইতিহাস", "Edit & Delete History")
    val auditOldData get() = t("আগের তথ্য", "Previous")
    val auditNewData get() = t("নতুন তথ্য", "Updated")
    val auditEmpty get() = t("এখনও কোনো বিল এডিট বা ডিলিট করা হয়নি", "No edits or deletions recorded yet")
    val actionEditBadge get() = t("এডিট", "EDITED")
    val actionDeleteBadge get() = t("ডিলিট", "DELETED")

    // PDF Reports
    val pdfDailyTitle get() = t("দৈনিক পিডিএফ রিপোর্ট", "Daily PDF Report")
    val pdfMonthlyTitle get() = t("মাসিক পিডিএফ রিপোর্ট", "Monthly PDF Report")
    val pdfSave get() = t("PDF সেভ করুন", "Save PDF")
    val pdfShare get() = t("PDF শেয়ার করুন", "Share PDF")
    val pdfSavedSuccess get() = t("PDF রিপোর্ট সফলভাবে সেভ হয়েছে", "PDF report saved successfully")

    // Settings & Security
    val settingsLanguage get() = t("ভাষা নির্বাচন (Language)", "Language")
    val settingsSecurity get() = t("অটো লক ও PIN নিরাপত্তা", "Auto Lock & PIN Security")
    val settingsPinStatusOn get() = t("৪ ডিজিটের PIN লক চালু আছে", "4-digit PIN lock is enabled")
    val settingsPinStatusOff get() = t("PIN লক বন্ধ আছে", "PIN lock is disabled")
    val settingsSetPin get() = t("PIN সেট করুন", "Set PIN")
    val settingsChangePin get() = t("PIN পরিবর্তন করুন", "Change PIN")
    val settingsDisablePin get() = t("PIN বন্ধ করুন", "Disable PIN")
    val settingsLockNow get() = t("এখনই লক করুন", "Lock Now")
    val settingsAutoLockTime get() = t("অটো লক সময়", "Auto-Lock Timeout")
    val settingsBackup get() = t("ডাটাবেস ব্যাকআপ ও এক্সপোর্ট", "Database Backup & Export")
    val settingsExportJson get() = t("JSON ব্যাকআপ সেভ", "Backup Database (JSON)")
    val settingsRestoreJson get() = t("ব্যাকআপ রিস্টোর করুন", "Restore Backup (JSON)")
    val settingsExportCsv get() = t("Excel / CSV এক্সপোর্ট", "Export CSV (Excel)")
    val settingsShareCsv get() = t("CSV শেয়ার করুন", "Share CSV")
    val settingsAuditButton get() = t("বিল এডিট ও ডিলিট অডিট ইতিহাস দেখুন", "View Edit & Delete Audit History")
    val settingsDevInfo get() = t("ডেভেলপার তথ্য", "Developer Information")
    val pinLockTitle get() = t("Bill Collect লক করা আছে", "Bill Collect is Locked")
    val pinLockSubtitle get() = t("হিসাব দেখতে ৪ ডিজিটের PIN দিন", "Enter your 4-digit PIN to unlock")
    val pinWrongError get() = t("ভুল PIN দিয়েছেন, আবার চেষ্টা করুন", "Incorrect PIN, please try again")
    val pinMismatchError get() = t("দুটি PIN মিলেনি", "PINs do not match")
}
