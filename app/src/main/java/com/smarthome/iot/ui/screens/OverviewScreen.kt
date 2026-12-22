package com.smarthome.iot.ui.screens

import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.background
import androidx.compose.foundation.clickable
import androidx.compose.foundation.layout.Arrangement
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Row
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.ChevronRight
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Grain
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Thermostat
import androidx.compose.material.icons.rounded.Water
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.LinearProgressIndicator
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.vector.ImageVector
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.iot.data.AppScreen
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.ui.theme.AppColors

@Composable
fun OverviewScreen(
    data: SensorData,
    lastUpdateTime: String,
    lastRainTime: String?,
    lastPirTime: String?,
    onSelectScreen: (AppScreen) -> Unit
) {
    val tempColor = when {
        data.errorDht -> AppColors.Rose
        data.temperatura < 18.0 -> AppColors.Sky
        data.temperatura <= 26.0 -> AppColors.Emerald
        else -> AppColors.Red
    }
    val waterAlert = data.aguaAdc > 1000

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Column {
            Text(
                text = "PANEL DOMÓTICO EN TIEMPO REAL",
                color = AppColors.Cyan,
                fontSize = 11.sp,
                fontWeight = FontWeight.Bold,
                letterSpacing = 1.2.sp
            )
            Spacer(Modifier.height(2.dp))
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Bottom
            ) {
                Text(
                    text = "Resumen de Sensores",
                    color = AppColors.TextPrimary,
                    fontSize = 22.sp,
                    fontWeight = FontWeight.ExtraBold
                )
                Text(
                    text = lastUpdateTime,
                    color = AppColors.TextMuted,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace
                )
            }
        }

        // Cuadrícula 2x2 con las 4 tarjetas grandes
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SensorMenuCard(
                modifier = Modifier.weight(1f),
                title = "Clima Interior",
                subtitle = "Sensor DHT22",
                primaryValue = if (data.errorDht) "--°C" else "${"%.1f".format(data.temperatura)}°C",
                secondaryValue = if (data.errorDht) "Error DHT" else "${"%.0f".format(data.humedad)}% Humedad",
                badgeText = when {
                    data.errorDht -> "ERROR"
                    data.temperatura < 18.0 -> "FRÍO"
                    data.temperatura <= 26.0 -> "ÓPTIMO"
                    else -> "CALOR"
                },
                accent = tempColor,
                icon = Icons.Rounded.Thermostat,
                isAlert = data.errorDht,
                onClick = { onSelectScreen(AppScreen.CLIMA) }
            )

            SensorMenuCard(
                modifier = Modifier.weight(1f),
                title = "Lluvia Exterior",
                subtitle = "Módulo LM393",
                primaryValue = if (data.lluvia) "Lluvia" else "Seco",
                secondaryValue = "Últ.: ${lastRainTime ?: "Sin reg."}",
                badgeText = if (data.lluvia) "ALERTA" else "SECO",
                accent = if (data.lluvia) AppColors.Amber else AppColors.Sky,
                icon = if (data.lluvia) Icons.Rounded.Grain else Icons.Rounded.CloudQueue,
                isAlert = data.lluvia,
                onClick = { onSelectScreen(AppScreen.LLUVIA) }
            )
        }

        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            SensorMenuCard(
                modifier = Modifier.weight(1f),
                title = "Nivel de Agua",
                subtitle = "Superficie ADC",
                primaryValue = "${data.aguaPorcentaje}%",
                secondaryValue = "ADC ${data.aguaAdc} / 4095",
                badgeText = if (waterAlert) "DESBORDE" else "SEGURO",
                accent = if (waterAlert) AppColors.Red else AppColors.Teal,
                icon = Icons.Rounded.Water,
                isAlert = waterAlert,
                progress = (data.aguaPorcentaje / 100f).coerceIn(0f, 1f),
                onClick = { onSelectScreen(AppScreen.AGUA) }
            )

            SensorMenuCard(
                modifier = Modifier.weight(1f),
                title = "Seguridad PIR",
                subtitle = "HC-SR501",
                primaryValue = "${data.contadorPir}",
                secondaryValue = if (data.pir) "¡Movimiento!" else "Últ.: ${lastPirTime ?: "Sin reg."}",
                badgeText = if (data.pir) "ALERTA" else "SEGURA",
                accent = if (data.pir) AppColors.Red else AppColors.Emerald,
                icon = if (data.pir) Icons.Rounded.Warning else Icons.Rounded.Security,
                isAlert = data.pir,
                onClick = { onSelectScreen(AppScreen.PIR) }
            )
        }

        Spacer(Modifier.height(12.dp))
    }
}

@Composable
private fun SensorMenuCard(
    modifier: Modifier = Modifier,
    title: String,
    subtitle: String,
    primaryValue: String,
    secondaryValue: String,
    badgeText: String,
    accent: Color,
    icon: ImageVector,
    isAlert: Boolean,
    progress: Float? = null,
    onClick: () -> Unit
) {
    Surface(
        modifier = modifier
            .height(216.dp)
            .clip(RoundedCornerShape(22.dp))
            .clickable(onClick = onClick),
        shape = RoundedCornerShape(22.dp),
        color = AppColors.CardSurface,
        border = BorderStroke(
            width = if (isAlert) 1.6.dp else 1.dp,
            color = if (isAlert) accent.copy(alpha = 0.85f) else AppColors.CardBorder
        )
    ) {
        Column(
            modifier = Modifier
                .fillMaxSize()
                .padding(14.dp),
            verticalArrangement = Arrangement.SpaceBetween
        ) {
            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.Top
            ) {
                Box(
                    modifier = Modifier
                        .size(42.dp)
                        .clip(RoundedCornerShape(13.dp))
                        .background(accent.copy(alpha = 0.16f)),
                    contentAlignment = Alignment.Center
                ) {
                    Icon(
                        imageVector = icon,
                        contentDescription = title,
                        tint = accent,
                        modifier = Modifier.size(24.dp)
                    )
                }

                Surface(
                    shape = RoundedCornerShape(999.dp),
                    color = accent.copy(alpha = 0.18f),
                    border = BorderStroke(1.dp, accent.copy(alpha = 0.45f))
                ) {
                    Text(
                        text = badgeText,
                        color = accent,
                        fontSize = 9.sp,
                        fontWeight = FontWeight.ExtraBold,
                        modifier = Modifier.padding(horizontal = 8.dp, vertical = 3.dp)
                    )
                }
            }

            Column {
                Text(
                    text = subtitle,
                    color = AppColors.TextMuted,
                    fontSize = 10.sp,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = title,
                    color = AppColors.TextPrimary,
                    fontSize = 15.sp,
                    fontWeight = FontWeight.Bold
                )
                Spacer(Modifier.height(6.dp))
                Text(
                    text = primaryValue,
                    color = accent,
                    fontSize = 26.sp,
                    fontWeight = FontWeight.ExtraBold,
                    fontFamily = FontFamily.Monospace
                )
                Text(
                    text = secondaryValue,
                    color = AppColors.TextSecondary,
                    fontSize = 11.sp
                )
                if (progress != null) {
                    Spacer(Modifier.height(6.dp))
                    LinearProgressIndicator(
                        progress = progress,
                        modifier = Modifier
                            .fillMaxWidth()
                            .height(6.dp)
                            .clip(RoundedCornerShape(999.dp)),
                        color = accent,
                        trackColor = AppColors.BgBase
                    )
                }
            }

            Row(
                modifier = Modifier.fillMaxWidth(),
                horizontalArrangement = Arrangement.SpaceBetween,
                verticalAlignment = Alignment.CenterVertically
            ) {
                Text(
                    text = "Ver detalle",
                    color = accent,
                    fontSize = 11.sp,
                    fontWeight = FontWeight.SemiBold
                )
                Icon(
                    imageVector = Icons.Rounded.ChevronRight,
                    contentDescription = null,
                    tint = accent,
                    modifier = Modifier.size(16.dp)
                )
            }
        }
    }
}
