package com.smarthome.iot.data

import java.text.SimpleDateFormat
import java.util.Date
import java.util.Locale

data class SensorData(
    val temperatura: Double = 24.5,
    val humedad: Double = 55.0,
    val errorDht: Boolean = false,
    val pir: Boolean = false,
    val contadorPir: Int = 3,
    val lluvia: Boolean = false,
    val aguaAdc: Int = 0,
    val aguaPorcentaje: Int = 0,
    val alarmaActiva: Boolean = true
)

data class SensorEvent(
    val id: Long,
    val time: String,
    val message: String,
    val isAlert: Boolean = false
)

enum class ConnectionState {
    CONNECTED,
    DISCONNECTED,
    SIMULATION
}

enum class AppScreen {
    OVERVIEW,
    CLIMA,
    LLUVIA,
    AGUA,
    PIR
}

fun currentTimeString(): String {
    val formatter = SimpleDateFormat("HH:mm:ss", Locale.getDefault())
    return formatter.format(Date())
}

fun adcToPercent(adc: Int): Int {
    val clamped = adc.coerceIn(0, 4095)
    return if (clamped <= 1000) {
        ((clamped / 1000.0) * 32.0).toInt()
    } else {
        (32.0 + ((clamped - 1000) / 2200.0) * 68.0).toInt().coerceIn(0, 100)
    }
}
