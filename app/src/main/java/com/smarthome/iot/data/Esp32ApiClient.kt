package com.smarthome.iot.data

import kotlinx.coroutines.Dispatchers
import kotlinx.coroutines.withContext
import org.json.JSONObject
import java.io.BufferedReader
import java.io.InputStreamReader
import java.net.HttpURLConnection
import java.net.URL

object Esp32ApiClient {

    private const val TIMEOUT_MS = 6000

    suspend fun fetchSensors(ip: String): Result<SensorData> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("http://$ip/api/sensores")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
                setRequestProperty("Accept", "application/json")
            }

            val code = connection.responseCode
            if (code !in 200..299) {
                return@withContext Result.failure(Exception("Error HTTP $code desde ESP32"))
            }

            val body = BufferedReader(InputStreamReader(connection.inputStream)).use { it.readText() }
            val json = JSONObject(body)

            val data = SensorData(
                temperatura = json.optDouble("temperatura", 0.0),
                humedad = json.optDouble("humedad", 0.0),
                errorDht = json.optBoolean("errorDht", false),
                pir = json.optBoolean("pir", false),
                contadorPir = json.optInt("contadorPir", 0),
                lluvia = json.optBoolean("lluvia", false),
                aguaAdc = json.optInt("aguaAdc", 0).coerceIn(0, 4095),
                aguaPorcentaje = json.optInt("aguaPorcentaje", 0).coerceIn(0, 100),
                alarmaActiva = json.optBoolean("alarmaActiva", false)
            )
            Result.success(data)
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }

    suspend fun sendBuzzerMode(ip: String, mode: String): Result<Unit> = withContext(Dispatchers.IO) {
        var connection: HttpURLConnection? = null
        try {
            val url = URL("http://$ip/api/buzzer?modo=$mode")
            connection = (url.openConnection() as HttpURLConnection).apply {
                requestMethod = "GET"
                connectTimeout = TIMEOUT_MS
                readTimeout = TIMEOUT_MS
                useCaches = false
            }

            val code = connection.responseCode
            if (code in 200..299) {
                Result.success(Unit)
            } else {
                Result.failure(Exception("Error HTTP $code al controlar buzzer"))
            }
        } catch (e: Exception) {
            Result.failure(e)
        } finally {
            connection?.disconnect()
        }
    }
}
