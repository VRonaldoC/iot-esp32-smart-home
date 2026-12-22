package com.smarthome.iot

import android.os.Bundle
import androidx.activity.ComponentActivity
import androidx.activity.compose.BackHandler
import androidx.activity.compose.setContent
import androidx.compose.animation.AnimatedContent
import androidx.compose.animation.fadeIn
import androidx.compose.animation.fadeOut
import androidx.compose.animation.togetherWith
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.padding
import androidx.compose.material3.Scaffold
import androidx.compose.material3.SnackbarHost
import androidx.compose.material3.SnackbarHostState
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateListOf
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Modifier
import androidx.lifecycle.lifecycleScope
import com.smarthome.iot.data.AppScreen
import com.smarthome.iot.data.ConnectionState
import com.smarthome.iot.data.Esp32ApiClient
import com.smarthome.iot.data.PreferencesManager
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.data.SensorEvent
import com.smarthome.iot.data.currentTimeString
import com.smarthome.iot.ui.components.IpConfigDialog
import com.smarthome.iot.ui.components.SimulationControlPanel
import com.smarthome.iot.ui.components.SmartHomeTopBar
import com.smarthome.iot.ui.screens.AguaDetailScreen
import com.smarthome.iot.ui.screens.ClimaDetailScreen
import com.smarthome.iot.ui.screens.LluviaDetailScreen
import com.smarthome.iot.ui.screens.OverviewScreen
import com.smarthome.iot.ui.screens.PirDetailScreen
import com.smarthome.iot.ui.theme.AppColors
import com.smarthome.iot.ui.theme.SmartHomeIoTTheme
import kotlinx.coroutines.Job
import kotlinx.coroutines.delay
import kotlinx.coroutines.isActive
import kotlinx.coroutines.launch
import kotlin.random.Random

class MainActivity : ComponentActivity() {

    private lateinit var prefs: PreferencesManager
    private var pollingJob: Job? = null

    private var espIpState = mutableStateOf(PreferencesManager.DEFAULT_IP)
    private var simulationModeState = mutableStateOf(true)
    private var connectionState = mutableStateOf(ConnectionState.SIMULATION)
    private var sensorDataState = mutableStateOf(SensorData())
    private var simDataState = mutableStateOf(SensorData())
    private var lastUpdateTimeState = mutableStateOf("--:--:--")
    private var lastRainTimeState = mutableStateOf<String?>(null)
    private var lastPirTimeState = mutableStateOf<String?>(null)

    private val rainEvents = mutableStateListOf<SensorEvent>()
    private val pirEvents = mutableStateListOf<SensorEvent>()

    private var prevLluvia = false
    private var prevPir = false

    override fun onCreate(savedInstanceState: Bundle?) {
        super.onCreate(savedInstanceState)
        prefs = PreferencesManager(this)

        espIpState.value = prefs.espIp
        simulationModeState.value = prefs.simulationMode
        lastRainTimeState.value = prefs.lastRainTime
        lastPirTimeState.value = prefs.lastPirTime
        connectionState.value = if (prefs.simulationMode) {
            ConnectionState.SIMULATION
        } else {
            ConnectionState.DISCONNECTED
        }

        setContent {
            SmartHomeIoTTheme {
                var currentScreen by remember { mutableStateOf(AppScreen.OVERVIEW) }
                var showIpDialog by remember { mutableStateOf(false) }
                val snackbarHostState = remember { SnackbarHostState() }

                fun showMessage(msg: String) {
                    lifecycleScope.launch {
                        snackbarHostState.showSnackbar(msg)
                    }
                }

                // Maneja el botón atrás del sistema para regresar al menú principal
                BackHandler(enabled = currentScreen != AppScreen.OVERVIEW) {
                    currentScreen = AppScreen.OVERVIEW
                }

                Scaffold(
                    modifier = Modifier.fillMaxSize(),
                    containerColor = AppColors.BgBase,
                    snackbarHost = { SnackbarHost(snackbarHostState) }
                ) { innerPadding ->
                    Column(
                        modifier = Modifier
                            .fillMaxSize()
                            .background(AppColors.BgBase)
                            .padding(innerPadding)
                    ) {
                        SmartHomeTopBar(
                            currentScreen = currentScreen,
                            connectionState = connectionState.value,
                            espIp = espIpState.value,
                            simulationMode = simulationModeState.value,
                            alarmaActiva = sensorDataState.value.alarmaActiva,
                            onBackClick = { currentScreen = AppScreen.OVERVIEW },
                            onToggleSimulation = { enabled ->
                                simulationModeState.value = enabled
                                prefs.simulationMode = enabled
                                if (enabled) {
                                    connectionState.value = ConnectionState.SIMULATION
                                    ingestReading(simDataState.value)
                                    showMessage("Modo Simulación activado")
                                } else {
                                    connectionState.value = ConnectionState.DISCONNECTED
                                    showMessage("Conectando a http://${espIpState.value}/api/sensores")
                                    lifecycleScope.launch { pollOnce() }
                                }
                            },
                            onOpenSettings = { showIpDialog = true },
                            onBuzzerCommand = { mode ->
                                handleBuzzerCommand(mode) { msg -> showMessage(msg) }
                            }
                        )

                        if (simulationModeState.value) {
                            SimulationControlPanel(
                                simData = simDataState.value,
                                onUpdateSimData = { updated ->
                                    simDataState.value = updated
                                    ingestReading(updated)
                                },
                                onTriggerPirEvent = {
                                    val current = simDataState.value
                                    val nextPir = !current.pir
                                    val updated = current.copy(
                                        pir = nextPir,
                                        contadorPir = if (nextPir) current.contadorPir + 1 else current.contadorPir
                                    )
                                    simDataState.value = updated
                                    ingestReading(updated)
                                }
                            )
                        }

                        Box(modifier = Modifier.weight(1f)) {
                            AnimatedContent(
                                targetState = currentScreen,
                                transitionSpec = { fadeIn() togetherWith fadeOut() },
                                label = "screenTransition"
                            ) { screen ->
                                when (screen) {
                                    AppScreen.OVERVIEW -> OverviewScreen(
                                        data = sensorDataState.value,
                                        lastUpdateTime = lastUpdateTimeState.value,
                                        lastRainTime = lastRainTimeState.value,
                                        lastPirTime = lastPirTimeState.value,
                                        onSelectScreen = { currentScreen = it }
                                    )

                                    AppScreen.CLIMA -> ClimaDetailScreen(
                                        data = sensorDataState.value
                                    )

                                    AppScreen.LLUVIA -> LluviaDetailScreen(
                                        data = sensorDataState.value,
                                        lastRainTime = lastRainTimeState.value,
                                        rainEvents = rainEvents
                                    )

                                    AppScreen.AGUA -> AguaDetailScreen(
                                        data = sensorDataState.value
                                    )

                                    AppScreen.PIR -> PirDetailScreen(
                                        data = sensorDataState.value,
                                        lastPirTime = lastPirTimeState.value,
                                        pirEvents = pirEvents
                                    )
                                }
                            }
                        }
                    }
                }

                if (showIpDialog) {
                    IpConfigDialog(
                        currentIp = espIpState.value,
                        onDismiss = { showIpDialog = false },
                        onSave = { newIp ->
                            prefs.espIp = newIp
                            espIpState.value = prefs.espIp
                            showIpDialog = false
                            showMessage("IP guardada: ${prefs.espIp}")
                            if (!simulationModeState.value) {
                                lifecycleScope.launch { pollOnce() }
                            }
                        }
                    )
                }
            }
        }
    }

    override fun onStart() {
        super.onStart()
        startPolling()
    }

    override fun onStop() {
        super.onStop()
        pollingJob?.cancel()
        pollingJob = null
    }

    private fun startPolling() {
        pollingJob?.cancel()
        pollingJob = lifecycleScope.launch {
            while (isActive) {
                pollOnce()
                delay(2000L)
            }
        }
    }

    private suspend fun pollOnce() {
        if (simulationModeState.value) {
            val base = simDataState.value
            val jittered = base.copy(
                temperatura = (base.temperatura + Random.nextDouble(-0.15, 0.15)).coerceIn(5.0, 42.0),
                humedad = (base.humedad + Random.nextDouble(-0.3, 0.3)).coerceIn(10.0, 99.0)
            )
            connectionState.value = ConnectionState.SIMULATION
            ingestReading(jittered)
            return
        }

        val result = Esp32ApiClient.fetchSensors(espIpState.value)
        result.onSuccess { data ->
            connectionState.value = ConnectionState.CONNECTED
            ingestReading(data)
        }.onFailure {
            connectionState.value = ConnectionState.DISCONNECTED
        }
    }

    private fun ingestReading(next: SensorData) {
        val now = currentTimeString()
        sensorDataState.value = next
        lastUpdateTimeState.value = now

        if (next.lluvia && !prevLluvia) {
            lastRainTimeState.value = now
            prefs.lastRainTime = now
            rainEvents.add(0, SensorEvent(System.currentTimeMillis(), now, "Lluvia detectada (LM393)", isAlert = true))
            if (rainEvents.size > 5) rainEvents.removeLast()
        }

        if (next.pir && !prevPir) {
            lastPirTimeState.value = now
            prefs.lastPirTime = now
            pirEvents.add(
                0,
                SensorEvent(
                    id = System.currentTimeMillis(),
                    time = now,
                    message = "Movimiento en entrada (#${next.contadorPir})",
                    isAlert = true
                )
            )
            if (pirEvents.size > 6) pirEvents.removeLast()
        }

        prevLluvia = next.lluvia
        prevPir = next.pir
    }

    private fun handleBuzzerCommand(mode: String, onFeedback: (String) -> Unit) {
        if (simulationModeState.value) {
            val updated = when (mode) {
                "on" -> simDataState.value.copy(alarmaActiva = true)
                "off" -> simDataState.value.copy(alarmaActiva = false)
                else -> simDataState.value
            }
            simDataState.value = updated
            sensorDataState.value = updated
            val label = when (mode) {
                "on" -> "Alarma armada (Simulación)"
                "off" -> "Buzzer silenciado (Simulación)"
                else -> "Prueba de sonido enviada (Simulación)"
            }
            onFeedback(label)
            return
        }

        lifecycleScope.launch {
            val result = Esp32ApiClient.sendBuzzerMode(espIpState.value, mode)
            result.onSuccess {
                if (mode == "on") sensorDataState.value = sensorDataState.value.copy(alarmaActiva = true)
                if (mode == "off") sensorDataState.value = sensorDataState.value.copy(alarmaActiva = false)
                val label = when (mode) {
                    "on" -> "Alarma sonora activada (ON)"
                    "off" -> "Buzzer silenciado (OFF)"
                    else -> "Prueba de sonido enviada (TEST)"
                }
                onFeedback(label)
            }.onFailure { err ->
                onFeedback("Error buzzer: ${err.message ?: "sin respuesta"}")
            }
        }
    }
}
