package com.wave.app.data

import android.content.Context
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

enum class ThemeMode(val label: String) {
    SYSTEM("Sistem"),
    LIGHT("Açık"),
    DARK("Koyu")
}

data class AppSettings(
    val onboardingDone: Boolean = false,
    val pin: String? = null,
    val themeMode: ThemeMode = ThemeMode.SYSTEM,
    val reminderEnabled: Boolean = false,
    val nickname: String? = null
)

class SettingsStore(context: Context) {
    private val prefs = context.getSharedPreferences("wave_settings", Context.MODE_PRIVATE)
    private val mutableState = MutableStateFlow(readFromDisk())
    val state: StateFlow<AppSettings> = mutableState.asStateFlow()

    private fun readFromDisk() = AppSettings(
        onboardingDone = prefs.getBoolean(KEY_ONBOARDING, false),
        pin = prefs.getString(KEY_PIN, null),
        themeMode = ThemeMode.entries.firstOrNull { it.name == prefs.getString(KEY_THEME, null) } ?: ThemeMode.SYSTEM,
        reminderEnabled = prefs.getBoolean(KEY_REMINDER, false),
        nickname = prefs.getString(KEY_NICKNAME, null)
    )

    private fun update(change: (AppSettings) -> AppSettings) {
        val newSettings = change(mutableState.value)
        prefs.edit()
            .putBoolean(KEY_ONBOARDING, newSettings.onboardingDone)
            .putString(KEY_PIN, newSettings.pin)
            .putString(KEY_THEME, newSettings.themeMode.name)
            .putBoolean(KEY_REMINDER, newSettings.reminderEnabled)
            .putString(KEY_NICKNAME, newSettings.nickname)
            .apply()
        mutableState.value = newSettings
    }

    fun setOnboardingDone() = update { it.copy(onboardingDone = true) }
    fun setPin(pin: String?) = update { it.copy(pin = pin) }
    fun setThemeMode(mode: ThemeMode) = update { it.copy(themeMode = mode) }
    fun setReminderEnabled(enabled: Boolean) = update { it.copy(reminderEnabled = enabled) }
    fun setNickname(nickname: String) = update { it.copy(nickname = nickname) }

    private companion object {
        const val KEY_ONBOARDING = "onboarding_done"
        const val KEY_PIN = "pin"
        const val KEY_THEME = "theme_mode"
        const val KEY_REMINDER = "reminder_enabled"
        const val KEY_NICKNAME = "nickname"
    }
}
