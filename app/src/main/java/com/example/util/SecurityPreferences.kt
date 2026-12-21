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
        private const val KEY_LAST_ACTIVE_MS = "last_active_wall_ms"
        private const val KEY_IS_LOCKED = "is_locked"
        private const val KEY_AUTO_LOCK_MS = "auto_lock_duration_ms"
        private const val KEY_LANGUAGE = "app_language"
    }

    fun getLanguage(): AppLanguage = AppLanguage.fromCode(prefs.getString(KEY_LANGUAGE, "bn"))

    fun setLanguage(language: AppLanguage) {
        prefs.edit().putString(KEY_LANGUAGE, language.code).apply()
    }

    fun isPinEnabled(): Boolean {
        return prefs.getBoolean(KEY_PIN_ENABLED, false) && hasPinConfigured()
    }

    fun hasPinConfigured(): Boolean {
        return !prefs.getString(KEY_PIN_HASH, null).isNullOrBlank() &&
            !prefs.getString(KEY_PIN_SALT, null).isNullOrBlank()
    }

    fun setPin(newPin: String) {
        val saltBytes = ByteArray(16)
        SecureRandom().nextBytes(saltBytes)
        val salt = saltBytes.joinToString("") { "%02x".format(it) }
        val hash = sha256(salt + newPin)
        prefs.edit()
            .putString(KEY_PIN_SALT, salt)
            .putString(KEY_PIN_HASH, hash)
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

    fun getAutoLockDurationMs(): Long {
        return prefs.getLong(KEY_AUTO_LOCK_MS, AppConstants.DEFAULT_AUTO_LOCK_MS)
    }

    fun setAutoLockDurationMs(durationMs: Long) {
        prefs.edit().putLong(KEY_AUTO_LOCK_MS, durationMs).apply()
    }

    fun recordUserActivity() {
        prefs.edit().putLong(KEY_LAST_ACTIVE_MS, System.currentTimeMillis()).apply()
    }

    fun setLocked(locked: Boolean) {
        val editor = prefs.edit().putBoolean(KEY_IS_LOCKED, locked)
        if (!locked) {
            editor.putLong(KEY_LAST_ACTIVE_MS, System.currentTimeMillis())
        }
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

    private fun sha256(input: String): String {
        val digest = MessageDigest.getInstance("SHA-256").digest(input.toByteArray(Charsets.UTF_8))
        return digest.joinToString("") { "%02x".format(it) }
    }
}
