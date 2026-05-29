package com.example.data

import android.content.Context
import android.content.SharedPreferences
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow

class SettingsManager(context: Context) {
    private val prefs: SharedPreferences = context.getSharedPreferences(
        "smart_expense_settings",
        Context.MODE_PRIVATE
    )

    private val _currency = MutableStateFlow(getCurrencyString())
    val currency: StateFlow<String> = _currency

    private val _language = MutableStateFlow(getLanguageString())
    val language: StateFlow<String> = _language

    private val _theme = MutableStateFlow(getThemeModeString())
    val theme: StateFlow<String> = _theme

    private val _pinEnabled = MutableStateFlow(isPinEnabledPref())
    val pinEnabled: StateFlow<Boolean> = _pinEnabled

    private val _isLoggedIn = MutableStateFlow(isLoggedInPref())
    val isLoggedIn: StateFlow<Boolean> = _isLoggedIn

    private val _currentUserEmail = MutableStateFlow(getCurrentUserEmailPref())
    val currentUserEmail: StateFlow<String> = _currentUserEmail

    private val _currentUserName = MutableStateFlow(getCurrentUserNamePref())
    val currentUserName: StateFlow<String> = _currentUserName

    companion object {
        private const val KEY_CURRENCY = "currency"
        private const val KEY_LANGUAGE = "language"
        private const val KEY_THEME = "theme" // "system", "light", "dark"
        private const val KEY_PIN_ENABLED = "pin_enabled"
        private const val KEY_PIN_CODE = "pin_code"
        private const val KEY_IS_LOGGED_IN = "is_logged_in"
        private const val KEY_USER_EMAIL = "user_email"
        private const val KEY_USER_NAME = "user_name"
    }

    private fun getCurrencyString(): String = prefs.getString(KEY_CURRENCY, "৳") ?: "৳"
    private fun getLanguageString(): String = prefs.getString(KEY_LANGUAGE, "en") ?: "en"
    private fun getThemeModeString(): String = prefs.getString(KEY_THEME, "system") ?: "system"
    private fun isPinEnabledPref(): Boolean = prefs.getBoolean(KEY_PIN_ENABLED, false)
    fun getPinCode(): String = prefs.getString(KEY_PIN_CODE, "") ?: ""
    private fun isLoggedInPref(): Boolean = prefs.getBoolean(KEY_IS_LOGGED_IN, false)
    private fun getCurrentUserEmailPref(): String = prefs.getString(KEY_USER_EMAIL, "user@example.com") ?: "user@example.com"
    private fun getCurrentUserNamePref(): String = prefs.getString(KEY_USER_NAME, "Guest User") ?: "Guest"

    fun setCurrency(symbol: String) {
        prefs.edit().putString(KEY_CURRENCY, symbol).apply()
        _currency.value = symbol
    }

    fun setLanguage(lang: String) {
        prefs.edit().putString(KEY_LANGUAGE, lang).apply()
        _language.value = lang
    }

    fun setThemeMode(mode: String) {
        prefs.edit().putString(KEY_THEME, mode).apply()
        _theme.value = mode
    }

    fun setPinEnabled(enabled: Boolean, code: String = "") {
        prefs.edit().putBoolean(KEY_PIN_ENABLED, enabled).apply()
        if (code.isNotEmpty() || !enabled) {
            prefs.edit().putString(KEY_PIN_CODE, code).apply()
        }
        _pinEnabled.value = enabled
    }

    fun setLoginState(isLoggedIn: Boolean, email: String = "", name: String = "") {
        val editor = prefs.edit()
        editor.putBoolean(KEY_IS_LOGGED_IN, isLoggedIn)
        if (isLoggedIn) {
            editor.putString(KEY_USER_EMAIL, email)
            editor.putString(KEY_USER_NAME, name.ifEmpty() { "Smart User" })
            _currentUserEmail.value = email
            _currentUserName.value = name.ifEmpty() { "Smart User" }
        } else {
            editor.putString(KEY_USER_EMAIL, "guest@example.com")
            editor.putString(KEY_USER_NAME, "Guest")
            _currentUserEmail.value = "guest@example.com"
            _currentUserName.value = "Guest"
        }
        editor.apply()
        _isLoggedIn.value = isLoggedIn
    }
}
