package com.band8nav.data

import android.content.Context
import android.content.SharedPreferences
import com.band8nav.model.AppSettings
import com.band8nav.model.BandDisplayStyle
import com.band8nav.model.DeliveryMode
import com.band8nav.model.KeepLitDuration
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.asStateFlow

/**
 * Persists user settings in SharedPreferences and exposes them via StateFlow.
 */
class SettingsRepository(context: Context) {

    private val prefs: SharedPreferences =
        context.applicationContext.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    private val _settings = MutableStateFlow(loadSettings())
    val settings: StateFlow<AppSettings> = _settings.asStateFlow()

    fun update(transform: (AppSettings) -> AppSettings) {
        val updated = transform(_settings.value)
        _settings.value = updated
        saveSettings(updated)
    }

    private fun loadSettings(): AppSettings {
        val deliveryMode = runCatching {
            DeliveryMode.valueOf(
                prefs.getString(KEY_DELIVERY_MODE, DeliveryMode.MI_FITNESS_NOTIFICATION.name)
                    ?: DeliveryMode.MI_FITNESS_NOTIFICATION.name
            )
        }.getOrDefault(DeliveryMode.MI_FITNESS_NOTIFICATION)

        val displayStyle = runCatching {
            BandDisplayStyle.valueOf(
                prefs.getString(KEY_DISPLAY_STYLE, BandDisplayStyle.DETAILED.name)
                    ?: BandDisplayStyle.DETAILED.name
            )
        }.getOrDefault(BandDisplayStyle.DETAILED)

        val keepLitDuration = runCatching {
            KeepLitDuration.valueOf(
                prefs.getString(KEY_KEEP_LIT_DURATION, KeepLitDuration.SEC_30.name)
                    ?: KeepLitDuration.SEC_30.name
            )
        }.getOrDefault(KeepLitDuration.SEC_30)

        val milestoneStrings = prefs.getStringSet(
            KEY_MILESTONES,
            setOf("300", "200", "100", "50")
        ) ?: setOf("300", "200", "100", "50")

        val milestones = milestoneStrings.mapNotNull { it.toIntOrNull() }.toSet()
            .ifEmpty { setOf(200, 100, 50) }

        return AppSettings(
            enabled = prefs.getBoolean(KEY_ENABLED, true),
            deliveryMode = deliveryMode,
            displayStyle = displayStyle,
            showEta = prefs.getBoolean(KEY_SHOW_ETA, true),
            stripDiacritics = prefs.getBoolean(KEY_STRIP_DIACRITICS, false),
            approachingTurnOnly = prefs.getBoolean(KEY_APPROACHING_TURN_ONLY, true),
            milestonesMeters = milestones,
            keepLitDuration = keepLitDuration,
            keepLitIntervalSec = prefs.getInt(KEY_KEEP_LIT_INTERVAL_SEC, 8).coerceIn(4, 15),
            autoClearOnFinish = prefs.getBoolean(KEY_AUTO_CLEAR, true),
            minAlertCooldownMs = prefs.getLong(KEY_MIN_COOLDOWN_MS, 3000L).coerceIn(1000L, 10000L)
        )
    }

    private fun saveSettings(settings: AppSettings) {
        prefs.edit()
            .putBoolean(KEY_ENABLED, settings.enabled)
            .putString(KEY_DELIVERY_MODE, settings.deliveryMode.name)
            .putString(KEY_DISPLAY_STYLE, settings.displayStyle.name)
            .putBoolean(KEY_SHOW_ETA, settings.showEta)
            .putBoolean(KEY_STRIP_DIACRITICS, settings.stripDiacritics)
            .putBoolean(KEY_APPROACHING_TURN_ONLY, settings.approachingTurnOnly)
            .putStringSet(KEY_MILESTONES, settings.milestonesMeters.map { it.toString() }.toSet())
            .putString(KEY_KEEP_LIT_DURATION, settings.keepLitDuration.name)
            .putInt(KEY_KEEP_LIT_INTERVAL_SEC, settings.keepLitIntervalSec)
            .putBoolean(KEY_AUTO_CLEAR, settings.autoClearOnFinish)
            .putLong(KEY_MIN_COOLDOWN_MS, settings.minAlertCooldownMs)
            .apply()
    }

    companion object {
        private const val PREFS_NAME = "band8nav_settings"
        private const val KEY_ENABLED = "enabled"
        private const val KEY_DELIVERY_MODE = "delivery_mode"
        private const val KEY_DISPLAY_STYLE = "display_style"
        private const val KEY_SHOW_ETA = "show_eta"
        private const val KEY_STRIP_DIACRITICS = "strip_diacritics"
        private const val KEY_APPROACHING_TURN_ONLY = "approaching_turn_only"
        private const val KEY_MILESTONES = "milestones"
        private const val KEY_KEEP_LIT_DURATION = "keep_lit_duration"
        private const val KEY_KEEP_LIT_INTERVAL_SEC = "keep_lit_interval_sec"
        private const val KEY_AUTO_CLEAR = "auto_clear"
        private const val KEY_MIN_COOLDOWN_MS = "min_cooldown_ms"

        @Volatile
        private var instance: SettingsRepository? = null

        fun getInstance(context: Context): SettingsRepository {
            return instance ?: synchronized(this) {
                instance ?: SettingsRepository(context).also { instance = it }
            }
        }
    }
}
