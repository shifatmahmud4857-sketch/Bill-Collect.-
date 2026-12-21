package com.example.notifications

import android.app.AlarmManager
import android.app.NotificationChannel
import android.app.NotificationManager
import android.app.PendingIntent
import android.content.Context
import android.content.Intent
import android.os.Build
import com.example.data.AppConstants
import com.example.data.BillReminderEntity
import com.example.util.FormatUtils
import com.example.util.SecurityPreferences
import java.util.Calendar

object ReminderScheduler {
    const val EXTRA_CUSTOMER_ID = "extra_customer_id"
    const val EXTRA_CUSTOMER_NAME = "extra_customer_name"
    const val EXTRA_ADDRESS = "extra_address"
    const val EXTRA_AMOUNT = "extra_amount"
    const val EXTRA_NEXT_DATE = "extra_next_date"
    const val EXTRA_NOTIFICATION_ID = "extra_notification_id"

    fun ensureNotificationChannel(context: Context) {
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.O) {
            val manager = context.getSystemService(Context.NOTIFICATION_SERVICE) as NotificationManager
            val existing = manager.getNotificationChannel(AppConstants.REMINDER_CHANNEL_ID)
            if (existing == null) {
                val channel = NotificationChannel(
                    AppConstants.REMINDER_CHANNEL_ID,
                    "Bill Collection Reminders",
                    NotificationManager.IMPORTANCE_HIGH
                ).apply {
                    description = "Notifies one day before a customer's next monthly bill collection date"
                    enableVibration(true)
                }
                manager.createNotificationChannel(channel)
            }
        }
    }

    fun notificationIdForCustomer(customerId: String): Int {
        return kotlin.math.abs(customerId.uppercase().hashCode()).coerceAtLeast(1001)
    }

    fun scheduleReminder(context: Context, reminder: BillReminderEntity) {
        val prefs = SecurityPreferences(context)
        if (!prefs.areRemindersEnabled()) {
            cancelReminder(context, reminder.customerId)
            return
        }

        ensureNotificationChannel(context)
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager

        // Cancel any previous reminder for this customer first so zero duplicates exist
        val pendingIntent = buildPendingIntent(context, reminder)
        alarmManager.cancel(pendingIntent)

        val (year, month, day) = FormatUtils.parseDateParts(reminder.reminderDate)
        val cal = Calendar.getInstance().apply {
            clear()
            set(
                year,
                month - 1,
                day,
                prefs.getReminderHour(),
                prefs.getReminderMinute(),
                0
            )
        }

        // Only schedule if target reminder time is in the future (skip past historical bills)
        if (cal.timeInMillis <= System.currentTimeMillis() - 60_000L) {
            return
        }

        val triggerAtMillis = cal.timeInMillis.coerceAtLeast(System.currentTimeMillis() + 5_000L)
        if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.M) {
            alarmManager.setAndAllowWhileIdle(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        } else {
            alarmManager.set(
                AlarmManager.RTC_WAKEUP,
                triggerAtMillis,
                pendingIntent
            )
        }
    }

    fun cancelReminder(context: Context, customerId: String) {
        val alarmManager = context.getSystemService(Context.ALARM_SERVICE) as AlarmManager
        val intent = Intent(context, ReminderReceiver::class.java)
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        val pendingIntent = PendingIntent.getBroadcast(
            context,
            notificationIdForCustomer(customerId),
            intent,
            flags
        )
        alarmManager.cancel(pendingIntent)
        pendingIntent.cancel()
    }

    fun rescheduleAll(context: Context, reminders: List<BillReminderEntity>) {
        val prefs = SecurityPreferences(context)
        if (!prefs.areRemindersEnabled()) {
            reminders.forEach { cancelReminder(context, it.customerId) }
            return
        }
        reminders.forEach { scheduleReminder(context, it) }
    }

    private fun buildPendingIntent(context: Context, reminder: BillReminderEntity): PendingIntent {
        val intent = Intent(context, ReminderReceiver::class.java).apply {
            putExtra(EXTRA_CUSTOMER_ID, reminder.customerId)
            putExtra(EXTRA_CUSTOMER_NAME, reminder.customerName)
            putExtra(EXTRA_ADDRESS, reminder.address)
            putExtra(EXTRA_AMOUNT, reminder.previousAmount)
            putExtra(EXTRA_NEXT_DATE, reminder.nextCollectionDate)
            putExtra(EXTRA_NOTIFICATION_ID, reminder.notificationId)
        }
        val flags = PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
        return PendingIntent.getBroadcast(context, reminder.notificationId, intent, flags)
    }
}
