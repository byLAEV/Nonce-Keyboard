package bylaev.nonce.app

import android.content.Context
import android.content.SharedPreferences

/**
 * Stores only keyboard preferences. It deliberately has no API for typed text,
 * key events, passwords, or input history.
 */
class NonceSettingsStore(context: Context) {
    private val preferences: SharedPreferences =
        context.getSharedPreferences(PREFERENCES_FILE, Context.MODE_PRIVATE)

    fun isNonceEnabled(): Boolean = preferences.getBoolean(KEY_NONCE_ENABLED, false)

    fun setNonceEnabled(enabled: Boolean) {
        preferences.edit().putBoolean(KEY_NONCE_ENABLED, enabled).apply()
    }

    /** Restore the conventional mode and persist Nonce as disabled. */
    fun resetToNormal() {
        preferences.edit().putBoolean(KEY_NONCE_ENABLED, false).apply()
    }

    companion object {
        private const val PREFERENCES_FILE = "nonce_keyboard_preferences"
        private const val KEY_NONCE_ENABLED = "nonce_enabled"
    }
}
