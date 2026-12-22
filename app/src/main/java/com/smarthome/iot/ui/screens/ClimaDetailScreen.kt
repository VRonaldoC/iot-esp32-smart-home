package com.smarthome.iot.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.spring
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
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
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.rememberScrollState
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.CheckCircle
import androidx.compose.material.icons.rounded.WaterDrop
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.ui.theme.AppColors

@Composable
fun ClimaDetailScreen(data: SensorData) {
    val targetTempColor = when {
        data.errorDht -> AppColors.Rose
        data.temperatura < 18.0 -> AppColors.Sky
        data.temperatura <= 26.0 -> AppColors.Emerald
        else -> AppColors.Red
    }
    val tempColor by animateColorAsState(targetTempColor, tween(450), label = "tempColor")
    val mercuryFraction by animateFloatAsState(
        targetValue = if (data.errorDht) 0.1f else ((data.temperatura / 45.0).toFloat()).coerceIn(0.08f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "mercuryFraction"
    )
    val humidityFraction by animateFloatAsState(
        targetValue = if (data.errorDht) 0f else ((data.humedad / 100.0).toFloat()).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "humidityFraction"
    )
    val humColor = when {
        data.errorDht -> AppColors.Rose
        data.humedad < 35.0 -> AppColors.Amber
        data.humedad <= 70.0 -> AppColors.Cyan
        else -> AppColors.Indigo
    }

    val (comfortTitle, comfortDesc, comfortColor) = when {
        data.errorDht -> Triple("Error de Sensor DHT22", "Verifica el cableado y la alimentación.", AppColors.Rose)
        data.humedad >= 75 && data.temperatura > 26 -> Triple("Bohorno · Calor y Humedad Alta", "Se recomienda ventilar el ambiente.", AppColors.Red)
        data.humedad >= 75 -> Triple("Humedad Alta", "Nivel elevado de humedad relativa interior.", AppColors.Amber)
        data.temperatura < 18 -> Triple("Ambiente Frío", "Por debajo del rango óptimo (18–26 °C).", AppColors.Sky)
        data.temperatura > 26 -> Triple("Calor Elevado", "Por encima del rango de confort térmico.", AppColors.Red)
        else -> Triple("Ambiente Óptimo", "Temperatura y humedad en rango ideal.", AppColors.Emerald)
    }

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner de confort térmico
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = comfortColor.copy(alpha = 0.16f),
            border = BorderStroke(1.dp, comfortColor.copy(alpha = 0.5f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (data.errorDht || comfortColor == AppColors.Red) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = comfortColor,
                    modifier = Modifier.size(22.dp)
                )
                Spacer(Modifier.width(10.dp))
                Column {
                    Text(comfortTitle, color = comfortColor, fontWeight = FontWeight.Bold, fontSize = 14.sp)
                    Text(comfortDesc, color = AppColors.TextSecondary, fontSize = 12.sp)
                }
            }
        }

        // Tarjeta Termómetro Vertical Animado
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = AppColors.CardSurface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(modifier = Modifier.padding(20.dp)) {
                Text(
                    "Termómetro Interior (DHT22)",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp
                )
                Spacer(Modifier.height(16.dp))
                Row(
                    modifier = Modifier.fillMaxWidth(),
                    verticalAlignment = Alignment.CenterVertically,
                    horizontalArrangement = Arrangement.SpaceEvenly
                ) {
                    Canvas(modifier = Modifier.size(width = 88.dp, height = 220.dp)) {
                        val tubeW = 30.dp.toPx()
                        val bulbR = 30.dp.toPx()
                        val centerX = size.width / 2f
                        val bulbCenterY = size.height - bulbR - 6.dp.toPx()
                        val tubeTop = 12.dp.toPx()
                        val tubeBottom = bulbCenterY - bulbR * 0.55f
                        val tubeH = tubeBottom - tubeTop

                        // Fondo del tubo
                        drawRoundRect(
                            color = Color(0xFF0F172A),
                            topLeft = Offset(centerX - tubeW / 2f, tubeTop),
                            size = Size(tubeW, tubeH + bulbR * 0.6f),
                            cornerRadius = CornerRadius(tubeW / 2f, tubeW / 2f)
                        )
                        drawRoundRect(
                            color = Color(0xFF334155),
                            topLeft = Offset(centerX - tubeW / 2f, tubeTop),
                            size = Size(tubeW, tubeH + bulbR * 0.6f),
                            cornerRadius = CornerRadius(tubeW / 2f, tubeW / 2f),
                            style = Stroke(width = 3.dp.toPx())
                        )

                        // Mercurio animado
                        val innerPad = 6.dp.toPx()
                        val mercuryH = (tubeH * mercuryFraction).coerceAtLeast(16.dp.toPx())
                        drawRoundRect(
                            color = tempColor,
                            topLeft = Offset(centerX - tubeW / 2f + innerPad, tubeBottom - mercuryH),
                            size = Size(tubeW - innerPad * 2, mercuryH + bulbR * 0.5f),
                            cornerRadius = CornerRadius(tubeW / 2f, tubeW / 2f)
                        )

                        // Bulbo
                        drawCircle(
                            color = Color(0xFF0F172A),
                            radius = bulbR,
                            center = Offset(centerX, bulbCenterY)
                        )
                        drawCircle(
                            color = Color(0xFF334155),
                            radius = bulbR,
                            center = Offset(centerX, bulbCenterY),
                            style = Stroke(width = 3.dp.toPx())
                        )
                        drawCircle(
                            color = tempColor,
                            radius = bulbR - 7.dp.toPx(),
                            center = Offset(centerX, bulbCenterY)
                        )
                    }

                    Column(verticalArrangement = Arrangement.spacedBy(8.dp)) {
                        Text(
                            text = if (data.errorDht) "--.-°C" else "${"%.1f".format(data.temperatura)}°C",
                            color = tempColor,
                            fontSize = 42.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        LegendRow(AppColors.Sky, "Frío (< 18°C)")
                        LegendRow(AppColors.Emerald, "Óptimo (18–26°C)")
                        LegendRow(AppColors.Red, "Calor (> 26°C)")
                    }
                }
            }
        }

        // Tarjeta Arco Circular de Humedad Relativa
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(22.dp),
            color = AppColors.CardSurface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(
                modifier = Modifier
                    .fillMaxWidth()
                    .padding(20.dp),
                horizontalAlignment = Alignment.CenterHorizontally
            ) {
                Text(
                    "Humedad Relativa",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(14.dp))
                Box(
                    modifier = Modifier.size(196.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val strokeW = 16.dp.toPx()
                        drawArc(
                            color = Color(0xFF1E293B),
                            startAngle = 135f,
                            sweepAngle = 270f,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                        drawArc(
                            color = humColor,
                            startAngle = 135f,
                            sweepAngle = 270f * humidityFraction,
                            useCenter = false,
                            style = Stroke(width = strokeW, cap = StrokeCap.Round)
                        )
                    }
                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Icon(
                            imageVector = Icons.Rounded.WaterDrop,
                            contentDescription = null,
                            tint = humColor,
                            modifier = Modifier.size(28.dp)
                        )
                        Text(
                            text = if (data.errorDht) "--%" else "${"%.1f".format(data.humedad)}%",
                            color = humColor,
                            fontSize = 34.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = if (data.humedad < 35) "Aire Seco" else if (data.humedad <= 70) "Humedad Ideal" else "Humedad Alta",
                            color = AppColors.TextSecondary,
                            fontSize = 12.sp
                        )
                    }
                }
            }
        }
    }
}

@Composable
private fun LegendRow(color: Color, label: String) {
    Row(verticalAlignment = Alignment.CenterVertically) {
        Canvas(modifier = Modifier.size(10.dp)) {
            drawCircle(color = color)
        }
        Spacer(Modifier.width(8.dp))
        Text(label, color = AppColors.TextSecondary, fontSize = 12.sp)
    }
}
