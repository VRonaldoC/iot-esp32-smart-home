package com.smarthome.iot.ui.components

import androidx.compose.animation.AnimatedVisibility
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ArrowBack
import androidx.compose.material.icons.rounded.Home
import androidx.compose.material.icons.rounded.NotificationsActive
import androidx.compose.material.icons.rounded.Settings
import androidx.compose.material.icons.rounded.Tune
import androidx.compose.material.icons.rounded.VolumeOff
import androidx.compose.material.icons.rounded.VolumeUp
import androidx.compose.material3.AlertDialog
import androidx.compose.material3.Button
import androidx.compose.material3.ButtonDefaults
import androidx.compose.material3.Icon
import androidx.compose.material3.IconButton
import androidx.compose.material3.OutlinedButton
import androidx.compose.material3.OutlinedTextField
import androidx.compose.material3.Slider
import androidx.compose.material3.SliderDefaults
import androidx.compose.material3.Surface
import androidx.compose.material3.Switch
import androidx.compose.material3.SwitchDefaults
import androidx.compose.material3.Text
import androidx.compose.material3.TextButton
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.text.style.TextOverflow
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.iot.data.AppScreen
import com.smarthome.iot.data.ConnectionState
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.data.adcToPercent
import com.smarthome.iot.ui.theme.AppColors

@Composable
fun SmartHomeTopBar(
    currentScreen: AppScreen,
    connectionState: ConnectionState,
    espIp: String,
    simulationMode: Boolean,
    alarmaActiva: Boolean,
    onBackClick: () -> Unit,
    onToggleSimulation: (Boolean) -> Unit,
    onOpenSettings: () -> Unit,
    onBuzzerCommand: (String) -> Unit
) {
    val infiniteTransition = rememberInfiniteTransition(label = "statusPulse")
    val pulseAlpha by infiniteTransition.animateFloat(
        initialValue = 0.45f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(
            animation = tween(900),
            repeatMode = RepeatMode.Reverse
        ),
        label = "pulseAlpha"
    )

    val (statusLabel, statusColor) = when (connectionState) {
        ConnectionState.CONNECTED -> "Conectado" to AppColors.Emerald
        ConnectionState.SIMULATION -> "Simulación" to AppColors.Cyan
        ConnectionState.DISCONNECTED -> "Sin conexión" to AppColors.Red
    }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 10.dp),
        shape = RoundedCornerShape(20.dp),
        color = AppColors.BgElevated.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(horizontal = 14.dp, vertical = 12.dp)) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                verticalAlignment = Alignment.CenterVertically,
                horizontalArrangement = Arrangement.SpaceBetween
            ) {
                Row(
                    verticalAlignment = Alignment.CenterVertically,
                    modifier = Modifier.weight(1f)
                ) {
                    if (currentScreen != AppScreen.OVERVIEW) {
                        IconButton(
                            onClick = onBackClick,
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.CardSurface)
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.ArrowBack,
                                contentDescription = "Volver",
                                tint = AppColors.TextPrimary
                            )
                        }
                    } else {
                        Box(
                            modifier = Modifier
                                .size(38.dp)
                                .clip(RoundedCornerShape(12.dp))
                                .background(AppColors.Cyan.copy(alpha = 0.16f)),
                            contentAlignment = Alignment.Center
                        ) {
                            Icon(
                                imageVector = Icons.Rounded.Home,
                                contentDescription = null,
                                tint = AppColors.Cyan,
                                modifier = Modifier.size(22.dp)
                            )
                        }
                    }

                    Spacer(Modifier.width(10.dp))

                    Column {
                        Text(
                            text = "SmartHome IoT",
                            color = AppColors.TextPrimary,
                            fontWeight = FontWeight.Bold,
                            fontSize = 16.sp,
                            maxLines = 1,
                            overflow = TextOverflow.Ellipsis
                        )
                        Row(verticalAlignment = Alignment.CenterVertically) {
                            Box(
                                modifier = Modifier
                                    .size(8.dp)
                                    .alpha(if (connectionState != ConnectionState.DISCONNECTED) pulseAlpha else 1f)
                                    .clip(CircleShape)
                                    .background(statusColor)
                            )
                            Spacer(Modifier.width(6.dp))
                            Text(
                                text = if (simulationMode) statusLabel else "$statusLabel · $espIp",
                                color = statusColor,
                                fontSize = 11.sp,
                                fontFamily = FontFamily.Monospace,
                                maxLines = 1,
                                overflow = TextOverflow.Ellipsis
                            )
                        }
                    }
                }

                Row(verticalAlignment = Alignment.CenterVertically) {
                    Text(
                        text = "Sim",
                        color = AppColors.TextSecondary,
                        fontSize = 11.sp,
                        fontWeight = FontWeight.SemiBold
                    )
                    Spacer(Modifier.width(4.dp))
                    Switch(
                        checked = simulationMode,
                        onCheckedChange = onToggleSimulation,
                        colors = SwitchDefaults.colors(
                            checkedThumbColor = Color(0xFF06202A),
                            checkedTrackColor = AppColors.Cyan,
                            uncheckedThumbColor = AppColors.TextSecondary,
                            uncheckedTrackColor = AppColors.CardSurface
                        )
                    )
                    IconButton(onClick = onOpenSettings) {
                        Icon(
                            imageVector = Icons.Rounded.Settings,
                            contentDescription = "Configurar IP ESP32",
                            tint = AppColors.TextPrimary
                        )
                    }
                }
            }

            Spacer(Modifier.height(10.dp))

            // Fila de botones para el Buzzer Pasivo
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.spacedBy(8.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                BuzzerChipButton(
                    modifier = Modifier.weight(1f),
                    label = "Armar",
                    icon = Icons.Rounded.VolumeUp,
                    accent = AppColors.Emerald,
                    highlighted = alarmaActiva,
                    onClick = { onBuzzerCommand("on") }
                )
                BuzzerChipButton(
                    modifier = Modifier.weight(1f),
                    label = "Silenciar",
                    icon = Icons.Rounded.VolumeOff,
                    accent = AppColors.Amber,
                    highlighted = !alarmaActiva,
                    onClick = { onBuzzerCommand("off") }
                )
                BuzzerChipButton(
                    modifier = Modifier.weight(1f),
                    label = "Probar",
                    icon = Icons.Rounded.NotificationsActive,
                    accent = AppColors.Sky,
                    highlighted = false,
                    onClick = { onBuzzerCommand("test") }
                )
            }
        }
    }
}

@Composable
private fun BuzzerChipButton(
    modifier: Modifier = Modifier,
    label: String,
    icon: androidx.compose.ui.graphics.vector.ImageVector,
    accent: Color,
    highlighted: Boolean,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(36.dp)
            .clip(RoundedCornerShape(10.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(10.dp),
        color = accent.copy(alpha = if (highlighted) 0.24f else 0.12f),
        border = BorderStroke(1.dp, accent.copy(alpha = if (highlighted) 0.65f else 0.30f))
    ) {
        Row(
            modifier = Modifier.padding(horizontal = 8.dp),
            horizontalArrangement = Arrangement.Center,
            verticalAlignment = Alignment.CenterVertically
        ) {
            Icon(
                imageVector = icon,
                contentDescription = label,
                tint = accent,
                modifier = Modifier.size(16.dp)
            )
            Spacer(Modifier.width(5.dp))
            Text(
                text = label,
                color = accent,
                fontSize = 12.sp,
                fontWeight = FontWeight.SemiBold,
                maxLines = 1
            )
        }
    }
}

@Composable
fun IpConfigDialog(
    currentIp: String,
    onDismiss: () -> Unit,
    onSave: (String) -> Unit
) {
    var ipText by remember(currentIp) { mutableStateOf(currentIp) }

    AlertDialog(
        onDismissRequest = onDismiss,
        containerColor = AppColors.BgElevated,
        titleContentColor = AppColors.TextPrimary,
        textContentColor = AppColors.TextSecondary,
        title = { Text("Configurar IP del ESP32", fontWeight = FontWeight.Bold) },
        text = {
            Column(verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Ingresa la dirección IP local de tu ESP32. La app consultará /api/sensores cada 2 segundos.",
                    fontSize = 13.sp
                )
                OutlinedTextField(
                    value = ipText,
                    onValueChange = { ipText = it },
                    label = { Text("IP del ESP32") },
                    placeholder = { Text("192.168.1.50") },
                    prefix = { Text("http://", fontFamily = FontFamily.Monospace) },
                    singleLine = true,
                    modifier = Modifier.fillMaxWidth()
                )
                Text(
                    text = "Endpoint: http://${ipText.trim().ifEmpty { "192.168.1.50" }}/api/sensores",
                    fontFamily = FontFamily.Monospace,
                    fontSize = 11.sp,
                    color = AppColors.Cyan
                )
            }
        },
        confirmButton = {
            Button(
                onClick = { onSave(ipText) },
                colors = ButtonDefaults.buttonColors(containerColor = AppColors.Cyan)
            ) {
                Text("Guardar", color = Color(0xFF06202A), fontWeight = FontWeight.Bold)
            }
        },
        dismissButton = {
            TextButton(onClick = onDismiss) {
                Text("Cancelar", color = AppColors.TextSecondary)
            }
        }
    )
}

@Composable
fun SimulationControlPanel(
    simData: SensorData,
    onUpdateSimData: (SensorData) -> Unit,
    onTriggerPirEvent: () -> Unit
) {
    var expanded by remember { mutableStateOf(false) }

    Surface(
        modifier = Modifier
            .fillMaxWidth()
            .padding(horizontal = 14.dp, vertical = 6.dp),
        shape = RoundedCornerShape(16.dp),
        color = AppColors.CardSurfaceAlt.copy(alpha = 0.94f),
        border = BorderStroke(1.dp, AppColors.Cyan.copy(alpha = 0.35f))
    ) {
        Column(modifier = Modifier.padding(12.dp)) {
            Row(
                modifier = Modifier
                    .fillMaxWidth()
                    .clickable { expanded = !expanded },
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Row(verticalAlignment = Alignment.CenterVertically) {
                    Icon(
                        imageVector = Icons.Rounded.Tune,
                        contentDescription = null,
                        tint = AppColors.Cyan,
                        modifier = Modifier.size(18.dp)
                    )
                    Spacer(Modifier.width(8.dp))
                    Text(
                        text = "Panel de Simulación (toca para ${if (expanded) "ocultar" else "probar"})",
                        color = AppColors.Cyan,
                        fontSize = 12.sp,
                        fontWeight = FontWeight.Bold
                    )
                }
                Text(
                    text = if (expanded) "▲" else "▼",
                    color = AppColors.Cyan,
                    fontSize = 12.sp
                )
            }

            AnimatedVisibility(visible = expanded) {
                Column(
                    modifier = Modifier.padding(top = 12.dp),
                    verticalArrangement = Arrangement.spacedBy(8.dp)
                ) {
                    Text(
                        text = "Temperatura: ${"%.1f".format(simData.temperatura)} °C",
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(
                        value = simData.temperatura.toFloat(),
                        onValueChange = { onUpdateSimData(simData.copy(temperatura = it.toDouble())) },
                        valueRange = 5f..40f,
                        colors = SliderDefaults.colors(
                            thumbColor = AppColors.Cyan,
                            activeTrackColor = AppColors.Cyan
                        )
                    )

                    Text(
                        text = "Humedad: ${"%.0f".format(simData.humedad)} %",
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(
                        value = simData.humedad.toFloat(),
                        onValueChange = { onUpdateSimData(simData.copy(humedad = it.toDouble())) },
                        valueRange = 15f..95f,
                        colors = SliderDefaults.colors(
                            thumbColor = AppColors.Sky,
                            activeTrackColor = AppColors.Sky
                        )
                    )

                    Text(
                        text = "Nivel Agua ADC: ${simData.aguaAdc} (${simData.aguaPorcentaje}%)",
                        color = AppColors.TextSecondary,
                        fontSize = 12.sp,
                        fontFamily = FontFamily.Monospace
                    )
                    Slider(
                        value = simData.aguaAdc.toFloat(),
                        onValueChange = {
                            val adc = it.toInt()
                            onUpdateSimData(simData.copy(aguaAdc = adc, aguaPorcentaje = adcToPercent(adc)))
                        },
                        valueRange = 0f..3200f,
                        colors = SliderDefaults.colors(
                            thumbColor = if (simData.aguaAdc > 1000) AppColors.Red else AppColors.Teal,
                            activeTrackColor = if (simData.aguaAdc > 1000) AppColors.Red else AppColors.Teal
                        )
                    )

                    Row(
                        modifier = Modifier.fillMaxWidth(),
                        horizontalArrangement = Arrangement.spacedBy(8.dp)
                    ) {
                        OutlinedButton(
                            onClick = { onUpdateSimData(simData.copy(lluvia = !simData.lluvia)) },
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(
                                1.dp,
                                if (simData.lluvia) AppColors.Amber else AppColors.CardBorder
                            )
                        ) {
                            Text(
                                text = if (simData.lluvia) "Lluvia: SÍ" else "Lluvia: NO",
                                color = if (simData.lluvia) AppColors.Amber else AppColors.TextPrimary,
                                fontSize = 11.sp
                            )
                        }
                        OutlinedButton(
                            onClick = onTriggerPirEvent,
                            modifier = Modifier.weight(1f),
                            border = BorderStroke(
                                1.dp,
                                if (simData.pir) AppColors.Red else AppColors.CardBorder
                            )
                        ) {
                            Text(
                                text = if (simData.pir) "PIR: ALERTA" else "PIR: Libre",
                                color = if (simData.pir) AppColors.Red else AppColors.TextPrimary,
                                fontSize = 11.sp
                            )
                        }
                    }
                }
            }
        }
    }
}
