package com.example.ui

import com.example.util.AppLanguage

class UiStrings(val lang: AppLanguage) {
    private fun t(bn: String, en: String): String =
        if (lang == AppLanguage.BANGLA) bn else en

    // Brand & All 15 Menu Items
    val appName get() = "Bill Collect"
    val appSubtitle get() = t("ওয়াইফাই ও আইএসপি বিল সংগ্রহ", "WiFi & ISP Bill Collection")
    val menuDashboard get() = t("ড্যাশবোর্ড", "Dashboard")
    val menuNewBill get() = t("নতুন বিল", "New Bill")
    val menuAllBills get() = t("সকল বিল", "All Bills")
    val menuDailyReport get() = t("দৈনিক হিসাব", "Daily Report")
    val menuMonthlyReport get() = t("মাসিক হিসাব", "Monthly Report")
    val menuCustomerHistory get() = t("গ্রাহক ইতিহাস", "Customer History")
    val menuYearlyHistory get() = t("বার্ষিক ইতিহাস", "Yearly History")
    val menuOfficeHandover get() = t("অফিসে টাকা জমা", "Office Handover")
    val menuExpenses get() = t("খরচ / Expenses", "Expenses")
    val menuDailyExpense get() = t("দৈনিক খরচ", "Daily Expense")
    val menuMonthlyExpense get() = t("মাসিক খরচ", "Monthly Expense")
    val menuYearlyExpense get() = t("বার্ষিক খরচ", "Yearly Expense")
    val menuIncomeExpenseSummary get() = t("আয় ও খরচের সারসংক্ষেপ", "Income & Expense Summary")
    val menuPdfReports get() = t("পিডিএফ রিপোর্ট", "PDF Reports")
    val menuSettings get() = t("সেটিংস", "Settings")
    val menuAuditHistory get() = t("এডিট ও ডিলিট ইতিহাস", "Edit & Delete History")

    // Bottom bar short labels
    val navHome get() = t("হোম", "Home")
    val navNew get() = t("নতুন বিল", "New Bill")
    val navExpense get() = t("খরচ", "Expense")
    val navHandover get() = t("জমা", "Handover")
    val navSummary get() = t("হিসাব", "Summary")

    // Common
    val save get() = t("সংরক্ষণ করুন", "Save")
    val cancel get() = t("বাতিল", "Cancel")
    val continueBtn get() = t("চালিয়ে যান", "Continue")
    val confirmDelete get() = t("নিশ্চিত মুছুন", "Confirm Delete")
    val edit get() = t("এডিট", "Edit")
    val delete get() = t("মুছুন", "Delete")
    val search get() = t("খুঁজুন...", "Search...")
    val all get() = t("সব", "All")
    val today get() = t("আজ", "Today")
    val date get() = t("তারিখ", "Date")
    val time get() = t("সময়", "Time")
    val month get() = t("মাস", "Month")
    val year get() = t("বছর", "Year")
    val amount get() = t("বিলের পরিমাণ", "Bill Amount")
    val address get() = t("ঠিকানা", "Address")
    val customerId get() = t("গ্রাহক আইডি", "Customer ID")
    val customerName get() = t("গ্রাহকের নাম", "Customer Name")
    val handedOver get() = t("অফিসে জমা দেওয়া হয়েছে", "Handed Over to Office")
    val handedOverShort get() = t("অফিসে জমা", "Handed Over")
    val pendingHandover get() = t("বাকি আছে", "Pending")
    val duplicateTag get() = t("ডুপ্লিকেট", "Duplicate")
    val offlineBadge get() = t("অফলাইন নিরাপদ", "Offline Ready")
    val noRecords get() = t("কোনো রেকর্ড পাওয়া যায়নি", "No records found")
    val billsUnit get() = t("টি বিল", "bills")
    val customersUnit get() = t("জন গ্রাহক", "customers")
    val yesLabel get() = t("হ্যাঁ", "Yes")
    val noLabel get() = t("না", "No")

    // Dashboard
    val dashGreeting get() = t("বিল সংগ্রহ ড্যাশবোর্ড", "Collection Dashboard")
    val dashTodayTotal get() = t("আজকের মোট বিল আদায়", "Today's Collection")
    val dashMonthTotal get() = t("চলতি মাসের মোট আদায়", "This Month's Collection")
    val dashTodayCustomers get() = t("আজ বিল নেওয়া গ্রাহক", "Customers Paid Today")
    val dashMonthBills get() = t("চলতি মাসের মোট বিল", "Bills This Month")
    val dashTodayExpense get() = t("আজকের মোট খরচ", "Today's Expense")
    val dashMonthExpense get() = t("চলতি মাসের মোট খরচ", "This Month's Expense")
    val dashTotalIncome get() = t("মোট আয় (বিল আদায়)", "Total Income")
    val dashTotalExpense get() = t("মোট খরচ", "Total Expense")
    val dashNetBalance get() = t("অবশিষ্ট টাকা (আয় − খরচ)", "Remaining (Income − Expense)")
    val dashHandedOver get() = t("অফিসে জমা দেওয়া টাকা", "Handed Over to Office")
    val dashPendingAmount get() = t("অফিসে জমা বাকি টাকা", "Pending Handover")
    val dashTotalCustomers get() = t("মোট গ্রাহক সংখ্যা", "Total Customers")
    val dashUpcomingReminders get() = t("পরবর্তী বিল আদায়ের রিমাইন্ডার", "Upcoming Bill Reminders")
    val dashRecentBills get() = t("সাম্প্রতিক বিল আদায়", "Recent Collections")
    val dashRecentExpenses get() = t("সাম্প্রতিক খরচ", "Recent Expenses")
    val dashQuickActions get() = t("দ্রুত কাজ", "Quick Actions")
    val dashViewAll get() = t("সব দেখুন", "View All")
    val dashMonthTrend get() = t("গত ৭ দিনের বিল আদায়", "Last 7 Days Collection")
    val dashSecurityTip get() = t("নিরাপত্তার জন্য ৪-৬ ডিজিটের PIN চালু করুন", "Enable a 4–6 digit PIN lock for security")
    val dashSetupPin get() = t("PIN সেট", "Set PIN")

    // New Bill Form
    val formTitle get() = t("নতুন বিল এন্ট্রি ফর্ম", "New Bill Entry Form")
    val formIdHelper get() = t("শুধু সংখ্যা লিখুন (DI- স্বয়ংক্রিয়ভাবে থাকবে)", "Enter digits only (DI- is fixed)")
    val formIdPlaceholder get() = t("001", "001")
    val formNamePlaceholder get() = t("গ্রাহকের সম্পূর্ণ নাম লিখুন", "Enter full customer name")
    val formSelectAddress get() = t("গ্রাহকের ঠিকানা নির্বাচন করুন", "Select Customer Address")
    val formPreviousBill get() = t("আগের বিলের পরিমাণ (Previous Bill)", "Previous Bill Amount")
    val formCurrentBill get() = t("বর্তমান বিলের পরিমাণ (Current Bill)", "Current Bill Amount")
    val formPrevPayStatus get() = t("আগের পেমেন্ট স্ট্যাটাস", "Previous Payment Status")
    val formAutoFilled get() = t("পুরোনো গ্রাহকের নাম, ঠিকানা ও আগের বিল স্বয়ংক্রিয়ভাবে পূরণ হয়েছে", "Customer name, address & previous bill auto-filled")
    val formCustomAmountOption get() = t("কাস্টম পরিমাণ (নিজে লিখুন)", "Custom Amount")
    val formCustomAmountLabel get() = t("টাকার পরিমাণ লিখুন", "Enter Custom Amount (BDT)")
    val formCollectionDate get() = t("বিল আদায়ের তারিখ", "Bill Collection Date")
    val formCollectionTime get() = t("বিল আদায়ের সময়", "Bill Collection Time")
    val formPickDate get() = t("তারিখ পরিবর্তন", "Change Date")
    val formPickTime get() = t("সময় পরিবর্তন", "Change Time")
    val saveBillButton get() = t("বিল সংরক্ষণ করুন", "Save Bill")
    val billSavedSuccess get() = t("বিল ও রিমাইন্ডার সফলভাবে সংরক্ষিত হয়েছে", "Bill and reminder saved successfully")
    val validationIdRequired get() = t("অনুগ্রহ করে গ্রাহক আইডি সংখ্যা লিখুন", "Please enter Customer ID digits")
    val validationNameRequired get() = t("অনুগ্রহ করে গ্রাহকের নাম লিখুন", "Please enter Customer Name")
    val validationAddressRequired get() = t("অনুগ্রহ করে ঠিকানা নির্বাচন করুন", "Please select an address")
    val validationAmountInvalid get() = t("সঠিক বিলের পরিমাণ দিন", "Please enter a valid bill amount")

    // Duplicate Alert
    val duplicateTitle get() = t("সতর্কবার্তা: ডুপ্লিকেট বিল", "Duplicate Bill Alert")
    val duplicateMessage get() = t(
        "এই গ্রাহকের বিল ইতিমধ্যে এন্ট্রি করা হয়েছে। আপনি কি অনুমতি দিয়ে দ্বিতীয়বার এন্ট্রি করতে চান?",
        "This customer's bill has already been entered this month. Continue to save as a Duplicate?"
    )

    // Delete Confirmation
    val deleteTitle get() = t("বিল মুছে ফেলার নিশ্চিতকরণ", "Delete Confirmation")
    val deleteMessage get() = t(
        "আপনি কি নিশ্চিতভাবে এই বিলটি মুছে ফেলতে চান?",
        "Are you sure you want to delete this bill?"
    )
    val deleteExpenseTitle get() = t("খরচ মুছে ফেলার নিশ্চিতকরণ", "Delete Expense")
    val deleteExpenseMessage get() = t(
        "আপনি কি নিশ্চিতভাবে এই খরচটি মুছে ফেলতে চান?",
        "Are you sure you want to delete this expense?"
    )
    val billDeletedSuccess get() = t("বিল মুছে ফেলা হয়েছে (অডিট ইতিহাসে সংরক্ষিত)", "Bill deleted (saved in audit history)")
    val billUpdatedSuccess get() = t("বিল আপডেট করা হয়েছে (এডিট ইতিহাসে সংরক্ষিত)", "Bill updated (saved in edit history)")
    val expenseSavedSuccess get() = t("খরচ সফলভাবে সংরক্ষিত হয়েছে", "Expense saved successfully")
    val expenseUpdatedSuccess get() = t("খরচ আপডেট করা হয়েছে", "Expense updated")
    val expenseDeletedSuccess get() = t("খরচ মুছে ফেলা হয়েছে (ইতিহাসে সংরক্ষিত)", "Expense deleted (saved in history)")

    // Expense Form
    val expFormTitle get() = t("নতুন খরচ যোগ করুন", "Add New Expense")
    val expCategory get() = t("খরচের ধরন (Category)", "Expense Category")
    val expCustomCategory get() = t("কাস্টম ক্যাটাগরি যোগ করুন", "Add Custom Category")
    val expCustomCategoryHint get() = t("নতুন ক্যাটাগরির নাম লিখুন", "Enter category name")
    val expDescription get() = t("খরচের বিবরণ", "Description")
    val expAmount get() = t("খরচের পরিমাণ (টাকা)", "Amount (BDT)")
    val expDate get() = t("খরচের তারিখ", "Expense Date")
    val expTime get() = t("খরচের সময়", "Expense Time")
    val expNote get() = t("অতিরিক্ত নোট (ঐচ্ছিক)", "Optional Note")
    val expSaveButton get() = t("খরচ সংরক্ষণ করুন", "Save Expense")
    val expCategoryBreakdown get() = t("ক্যাটাগরি অনুযায়ী খরচ", "Category Breakdown")
    val expDailyList get() = t("প্রতিদিনের খরচের তালিকা", "Daily Expense Breakdown")

    // Daily / Monthly / Yearly Reports
    val dailyClosingTitle get() = t("দৈনিক ক্লোজিং সামারি", "Daily Closing Summary")
    val dailyTotalCollection get() = t("মোট বিল আদায়", "Total Collection")
    val dailyTotalCustomers get() = t("মোট গ্রাহক সংখ্যা", "Total Customers")
    val dailyHandedBills get() = t("অফিসে জমা বিল", "Handed Over Bills")
    val dailyHandedAmount get() = t("অফিসে জমা টাকা", "Handed Over Amount")
    val dailyPendingBills get() = t("বাকি বিলের সংখ্যা", "Pending Bills")
    val dailyPendingAmount get() = t("বাকি টাকার পরিমাণ", "Pending Amount")
    val monthlyGrandTotal get() = t("মাসের সর্বমোট আদায়", "Monthly Total Collection")
    val prevMonth get() = t("আগের মাস", "Prev Month")
    val nextMonth get() = t("পরের মাস", "Next Month")

    // Search & Filters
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
    val auditEmpty get() = t("এখনও কোনো এডিট বা ডিলিট রেকর্ড নেই", "No edits or deletions recorded yet")
    val actionEditBadge get() = t("এডিট", "EDITED")
    val actionDeleteBadge get() = t("ডিলিট", "DELETED")

    // PDF Reports
    val pdfDailyTitle get() = t("দৈনিক রিপোর্ট", "Daily Report")
    val pdfMonthlyTitle get() = t("মাসিক রিপোর্ট", "Monthly Report")
    val pdfYearlyTitle get() = t("বার্ষিক রিপোর্ট", "Yearly Report")
    val pdfExpenseDailyTitle get() = t("দৈনিক খরচের PDF রিপোর্ট", "Daily Expense PDF")
    val pdfExpenseMonthlyTitle get() = t("মাসিক খরচের PDF রিপোর্ট", "Monthly Expense PDF")
    val pdfExpenseYearlyTitle get() = t("বার্ষিক খরচের PDF রিপোর্ট", "Yearly Expense PDF")
    val pdfSave get() = t("PDF সেভ", "Save PDF")
    val pdfShare get() = t("শেয়ার", "Share")
    val pdfSavedSuccess get() = t("PDF রিপোর্ট সফলভাবে সেভ হয়েছে", "PDF report saved successfully")

    // Settings, Security & Notifications
    val settingsLanguage get() = t("ভাষা নির্বাচন (Language)", "Language")
    val settingsSecurity get() = t("অ্যাপ লক ও অটো লক নিরাপত্তা", "App Lock & Auto-Lock")
    val settingsPinStatusOn get() = t("PIN লক চালু আছে", "PIN lock is enabled")
    val settingsPinStatusOff get() = t("PIN লক বন্ধ আছে", "PIN lock is disabled")
    val settingsSetPin get() = t("PIN সেট করুন (৪-৬ ডিজিট)", "Set PIN (4–6 digits)")
    val settingsChangePin get() = t("PIN পরিবর্তন করুন", "Change PIN")
    val settingsDisablePin get() = t("PIN বন্ধ করুন", "Disable PIN")
    val settingsLockNow get() = t("এখনই লক করুন", "Lock Now")
    val settingsAutoLockTime get() = t("অটো লক সময়", "Auto-Lock Timeout")
    val settingsLockOnBg get() = t("অ্যাপ Background-এ গেলে লক করুন", "Lock when app goes to Background")
    val settingsReminders get() = t("বিল আদায়ের রিমাইন্ডার নোটিফিকেশন", "Bill Reminder Notifications")
    val settingsReminderEnable get() = t("পরবর্তী মাসের রিমাইন্ডার চালু রাখুন", "Enable next-month bill reminders")
    val settingsReminderTime get() = t("নোটিফিকেশনের সময়", "Notification Time")
    val settingsPermissionGrant get() = t("নোটিফিকেশন অনুমতি দিন", "Allow Notifications")
    val settingsTestNotification get() = t("টেস্ট নোটিফিকেশন পাঠান", "Send Test Notification")
    val settingsBackup get() = t("ডাটাবেস ব্যাকআপ ও এক্সপোর্ট", "Database Backup & Export")
    val settingsExportJson get() = t("সম্পূর্ণ ব্যাকআপ সেভ (JSON)", "Backup Database (JSON)")
    val settingsRestoreJson get() = t("ব্যাকআপ রিস্টোর করুন (JSON)", "Restore Backup (JSON)")
    val settingsExportCsv get() = t("Excel / CSV এক্সপোর্ট", "Export CSV (Excel)")
    val settingsShareCsv get() = t("CSV শেয়ার করুন", "Share CSV")
    val settingsAuditButton get() = t("বিল ও খরচের এডিট/ডিলিট ইতিহাস দেখুন", "View Edit & Delete Audit History")
    val settingsDevInfo get() = t("ডেভেলপার তথ্য", "Developer Information")
    val pinLockTitle get() = t("Bill Collect লক করা আছে", "Bill Collect is Locked")
    val pinLockSubtitle get() = t("হিসাব দেখতে আপনার ৪-৬ ডিজিটের PIN দিন", "Enter your 4–6 digit PIN to unlock")
    val pinWrongError get() = t("ভুল PIN দিয়েছেন, আবার চেষ্টা করুন", "Incorrect PIN, please try again")
    val pinMismatchError get() = t("দুটি PIN মিলেনি", "PINs do not match")
}
