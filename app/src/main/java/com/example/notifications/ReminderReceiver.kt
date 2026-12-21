package com.example.notifications

import android.Manifest
import android.app.PendingIntent
import android.content.BroadcastReceiver
import android.content.Context
import android.content.Intent
import android.content.pm.PackageManager
import android.os.Build
import androidx.core.app.NotificationCompat
import androidx.core.app.NotificationManagerCompat
import androidx.core.content.ContextCompat
import com.example.MainActivity
import com.example.R
import com.example.data.AppConstants
import com.example.util.AppLanguage
import com.example.util.FormatUtils

class ReminderReceiver : BroadcastReceiver() {
    override fun onReceive(context: Context, intent: Intent) {
        val customerId = intent.getStringExtra(ReminderScheduler.EXTRA_CUSTOMER_ID) ?: return
        val customerName = intent.getStringExtra(ReminderScheduler.EXTRA_CUSTOMER_NAME).orEmpty()
        val address = intent.getStringExtra(ReminderScheduler.EXTRA_ADDRESS).orEmpty()
        val amount = intent.getIntExtra(ReminderScheduler.EXTRA_AMOUNT, 0)
        val nextDateIso = intent.getStringExtra(ReminderScheduler.EXTRA_NEXT_DATE).orEmpty()
        val notificationId = intent.getIntExtra(
            ReminderScheduler.EXTRA_NOTIFICATION_ID,
            ReminderScheduler.notificationIdForCustomer(customerId)
        )

        showReminderNotification(
            context = context,
            notificationId = notificationId,
            customerId = customerId,
            customerName = customerName,
            address = address,
            amount = amount,
            nextDateIso = nextDateIso
        )
    }

    companion object {
        fun showReminderNotification(
            context: Context,
            notificationId: Int,
            customerId: String,
            customerName: String,
            address: String,
            amount: Int,
            nextDateIso: String
        ) {
            ReminderScheduler.ensureNotificationChannel(context)

            if (Build.VERSION.SDK_INT >= Build.VERSION_CODES.TIRAMISU) {
                val granted = ContextCompat.checkSelfPermission(
                    context,
                    Manifest.permission.POST_NOTIFICATIONS
                ) == PackageManager.PERMISSION_GRANTED
                if (!granted) return
            }

            val readableNextDate = if (nextDateIso.isNotBlank()) {
                FormatUtils.formatDateReadable(nextDateIso, AppLanguage.ENGLISH)
            } else {
                ""
            }

            val shortText = "$customerName ($customerId) • $amount Tk • Next: $readableNextDate"
            val bigText = buildString {
                appendLine("Customer: $customerName")
                appendLine("Customer ID: $customerId")
                if (address.isNotBlank()) appendLine("Address: $address")
                appendLine("Amount: $amount Tk")
                if (readableNextDate.isNotBlank()) appendLine("Next Collection Date: $readableNextDate")
                append("আগামীকাল এই গ্রাহকের বিল আদায়ের নির্ধারিত তারিখ।")
            }

            val openIntent = Intent(context, MainActivity::class.java).apply {
                flags = Intent.FLAG_ACTIVITY_NEW_TASK or Intent.FLAG_ACTIVITY_CLEAR_TOP
            }
            val openPending = PendingIntent.getActivity(
                context,
                notificationId,
                openIntent,
                PendingIntent.FLAG_UPDATE_CURRENT or PendingIntent.FLAG_IMMUTABLE
            )

            val notification = NotificationCompat.Builder(context, AppConstants.REMINDER_CHANNEL_ID)
                .setSmallIcon(R.mipmap.ic_launcher)
                .setContentTitle("Bill Collect Reminder")
                .setContentText(shortText)
                .setStyle(NotificationCompat.BigTextStyle().bigText(bigText))
                .setPriority(NotificationCompat.PRIORITY_HIGH)
                .setAutoCancel(true)
                .setContentIntent(openPending)
                .build()

            runCatching {
                NotificationManagerCompat.from(context).notify(notificationId, notification)
            }
        }
    }
}
