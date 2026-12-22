package com.smarthome.iot.data

import android.content.Context

class PreferencesManager(context: Context) {

    private val prefs = context.getSharedPreferences(PREFS_NAME, Context.MODE_PRIVATE)

    var espIp: String
        get() = prefs.getString(KEY_IP, DEFAULT_IP)?.ifBlank { DEFAULT_IP } ?: DEFAULT_IP
        set(value) {
            val clean = value
                .replace(Regex("^https?://", RegexOption.IGNORE_CASE), "")
                .substringBefore("/")
                .trim()
                .ifBlank { DEFAULT_IP }
            prefs.edit().putString(KEY_IP, clean).apply()
        }

    var simulationMode: Boolean
        get() = prefs.getBoolean(KEY_SIMULATION, true)
        set(value) = prefs.edit().putBoolean(KEY_SIMULATION, value).apply()

    var lastRainTime: String?
        get() = prefs.getString(KEY_LAST_RAIN, null)
        set(value) = prefs.edit().putString(KEY_LAST_RAIN, value).apply()

    var lastPirTime: String?
        get() = prefs.getString(KEY_LAST_PIR, null)
        set(value) = prefs.edit().putString(KEY_LAST_PIR, value).apply()

    companion object {
        private const val PREFS_NAME = "smarthome_iot_prefs"
        private const val KEY_IP = "esp32_ip"
        private const val KEY_SIMULATION = "simulation_mode"
        private const val KEY_LAST_RAIN = "last_rain_time"
        private const val KEY_LAST_PIR = "last_pir_time"
        const val DEFAULT_IP = "192.168.1.50"
    }
}
