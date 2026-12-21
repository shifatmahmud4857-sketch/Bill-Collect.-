package com.example.util

import android.content.Context
import android.content.SharedPreferences
import com.example.data.AppConstants
import java.security.MessageDigest
import java.security.SecureRandom

class SecurityPreferences(context: Context) {
    private val prefs: SharedPreferences =
        context.getSharedPreferences("bill_collect_security_prefs", Context.MODE_PRIVATE)

    companion object {
        private const val KEY_PIN_ENABLED = "pin_enabled"
        private const val KEY_PIN_HASH = "pin_hash"
        private const val KEY_PIN_SALT = "pin_salt"
        private const val KEY_PIN_LENGTH = "pin_length"
        private const val KEY_LAST_ACTIVE_MS = "last_active_wall_ms"
        private const val KEY_IS_LOCKED = "is_locked"
        private const val KEY_AUTO_LOCK_MS = "auto_lock_duration_ms"
        private const val KEY_LOCK_ON_BACKGROUND = "lock_on_background"
        private const val KEY_LANGUAGE = "app_language"
        private const val KEY_REMINDERS_ENABLED = "reminders_enabled"
        private const val KEY_REMINDER_HOUR = "reminder_hour"
        private const val KEY_REMINDER_MINUTE = "reminder_minute"
        private const val KEY_CUSTOM_CATEGORIES = "custom_expense_categories"
    }

    fun getLanguage(): AppLanguage = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, "bn"))

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    // --- PIN & Auto-Lock (4 to 6 digits) ---
    fun isPinEnabled(): Boolean =
        prefs.getBoolean(KEY_PIN_ENABLED, false) && hasPinConfigured()

    fun hasPinConfigured(): Boolean =
        !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_PIN_SALT, null).isNullOrBlank()

    fun getPinLength(): Int = prefs.getInt(KEY_PIN_LENGTH, 4).coerceIn(4, 6)

    fun setPin(newPin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = sha256(salt + newPin)
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
            .putInt(KEY_PIN_LENGTH, newPin.length.coerceIn(4, 6))
            .putBoolean(KEY_PIN_ENABLED, true)
            .putLong(KEY_LAST_ACTIVE_MS, System.currentTimeMillis())
            .putBoolean(KEY_IS_LOCKED, false)
            .apply()
    }

    fun disablePin() {
        prefs.edit()
            .putBoolean(KEY_PIN_ENABLED, false)
            .putBoolean(KEY_IS_LOCKED, false)
            .remove(KEY_PIN_HASH)
            .remove(KEY_PIN_SALT)
            .apply()
    }

    fun verifyPin(candidate: String): Boolean {
        val salt = prefs.getString(KEY_PIN_SALT, null) ?: return false
        val expectedHash = prefs.getString(KEY_PIN_HASH, null) ?: return false
        val actualHash = sha256(salt + candidate)
        return MessageDigest.isEqual(
            expectedHash.toByteArray(Charsets.UTF_8),
            actualHash.toByteArray(Charsets.UTF_8)
        )
    }

    fun getAutoLockDurationMs(): Long =
        prefs.getLong(KEY_AUTO_LOCK_MS, AppConstants.DEFAULT_AUTO_LOCK_MS)

    fun setAutoLockDurationMs(durationMs: Long) {
        prefs.edit().putLong(KEY_AUTO_LOCK_MS, durationMs.coerceAtLeast(60_000L)).apply()
    }

    fun isLockOnBackground(): Boolean = prefs.getBoolean(KEY_LOCK_ON_BACKGROUND, false)

    fun setLockOnBackground(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_LOCK_ON_BACKGROUND, enabled).apply()
    }

    fun recordUserActivity() {
        prefs.edit().putLong(KEY_LAST_ACTIVE_MS, System.currentTimeMillis()).apply()
    }

    fun setLocked(locked: Boolean) {
        val editor = prefs.edit().putBoolean(KEY_IS_LOCKED, locked)
        if (!locked) editor.putLong(KEY_LAST_ACTIVE_MS, System.currentTimeMillis())
        editor.apply()
    }

    fun shouldBeLockedNow(): Boolean {
        if (!isPinEnabled()) return false
        if (prefs.getBoolean(KEY_IS_LOCKED, false)) return true
        val lastActive = prefs.getLong(KEY_LAST_ACTIVE_MS, 0L)
        if (lastActive <= 0L) return true
        val elapsed = System.currentTimeMillis() - lastActive
        return elapsed < 0L || elapsed >= getAutoLockDurationMs()
    }

    // --- Reminder Notification Settings ---
    fun areRemindersEnabled(): Boolean = prefs.getBoolean(KEY_REMINDERS_ENABLED, true)

    fun setRemindersEnabled(enabled: Boolean) {
        prefs.edit().putBoolean(KEY_REMINDERS_ENABLED, enabled).apply()
    }

    fun getReminderHour(): Int = prefs.getInt(KEY_REMINDER_HOUR, AppConstants.DEFAULT_REMINDER_HOUR)

    fun getReminderMinute(): Int = prefs.getInt(KEY_REMINDER_MINUTE, AppConstants.DEFAULT_REMINDER_MINUTE)

    fun setReminderTime(hour24: Int, minute: Int) {
        prefs.edit()
            .putInt(KEY_REMINDER_HOUR, hour24.coerceIn(0, 23))
            .putInt(KEY_REMINDER_MINUTE, minute.coerceIn(0, 59))
            .apply()
    }

    // --- Custom Expense Categories ---
    fun getCustomExpenseCategories(): List<String> {
        val raw = prefs.getStringSet(KEY_CUSTOM_CATEGORIES, emptySet()) ?: emptySet()
        return raw.toList().sorted()
    }

    fun addCustomExpenseCategory(category: String) {
        val trimmed = category.trim()
        if (trimmed.isEmpty()) return
        val current = (prefs.getStringSet(KEY_CUSTOM_CATEGORIES, emptySet()) ?: emptySet()).toMutableSet()
        current.add(trimmed)
        prefs.edit().putStringSet(KEY_CUSTOM_CATEGORIES, current).apply()
    }

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
