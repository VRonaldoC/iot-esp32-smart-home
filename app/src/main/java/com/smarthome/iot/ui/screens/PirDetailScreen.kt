package com.smarthome.iot.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
import androidx.compose.animation.core.tween
import androidx.compose.foundation.BorderStroke
import androidx.compose.foundation.Canvas
import androidx.compose.foundation.background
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
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.Security
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.graphics.Brush
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.rotate
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.data.SensorEvent
import com.smarthome.iot.ui.theme.AppColors

@Composable
fun PirDetailScreen(
    data: SensorData,
    lastPirTime: String?,
    pirEvents: List<SensorEvent>
) {
    val radarColor by animateColorAsState(
        targetValue = if (data.pir) AppColors.Red else AppColors.Emerald,
        animationSpec = tween(350),
        label = "radarColor"
    )
    val infinite = rememberInfiniteTransition(label = "radarAnim")
    val sweepAngle by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 360f,
        animationSpec = infiniteRepeatable(
            tween(durationMillis = if (data.pir) 1500 else 3200, easing = LinearEasing)
        ),
        label = "sweepAngle"
    )
    val pulseProgress by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(1800, easing = LinearEasing)),
        label = "pulseProgress"
    )

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(16.dp),
            color = radarColor.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, radarColor.copy(alpha = 0.6f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (data.pir) Icons.Rounded.Warning else Icons.Rounded.Security,
                    contentDescription = null,
                    tint = radarColor
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (data.pir) "¡PRESENCIA DETECTADA EN ENTRADA!" else "ZONA SEGURA — Acceso despejado",
                    color = if (data.pir) Color(0xFFFECACA) else AppColors.Emerald,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Radar circular animado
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
                Box(
                    modifier = Modifier.size(230.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val center = Offset(size.width / 2f, size.height / 2f)
                        val maxR = size.minDimension / 2f

                        // Fondo
                        drawCircle(color = radarColor.copy(alpha = 0.1f), radius = maxR, center = center)
                        drawCircle(color = radarColor.copy(alpha = 0.35f), radius = maxR, center = center, style = Stroke(2.dp.toPx()))
                        drawCircle(color = radarColor.copy(alpha = 0.25f), radius = maxR * 0.68f, center = center, style = Stroke(1.dp.toPx()))
                        drawCircle(color = radarColor.copy(alpha = 0.25f), radius = maxR * 0.38f, center = center, style = Stroke(1.dp.toPx()))

                        // Barrido rotatorio
                        rotate(degrees = sweepAngle, pivot = center) {
                            drawArc(
                                brush = Brush.sweepGradient(
                                    0f to Color.Transparent,
                                    0.72f to Color.Transparent,
                                    0.98f to radarColor.copy(alpha = 0.52f),
                                    1f to Color.Transparent,
                                    center = center
                                ),
                                startAngle = 0f,
                                sweepAngle = 360f,
                                useCenter = true
                            )
                        }

                        // Ondas expansivas cuando pir == true
                        if (data.pir) {
                            val r1 = maxR * (0.2f + 0.8f * pulseProgress)
                            val r2 = maxR * (0.2f + 0.8f * ((pulseProgress + 0.5f) % 1f))
                            drawCircle(
                                color = AppColors.Red.copy(alpha = (1f - pulseProgress) * 0.85f),
                                radius = r1,
                                center = center,
                                style = Stroke(3.dp.toPx())
                            )
                            drawCircle(
                                color = AppColors.Red.copy(alpha = (1f - ((pulseProgress + 0.5f) % 1f)) * 0.85f),
                                radius = r2,
                                center = center,
                                style = Stroke(3.dp.toPx())
                            )
                        }
                    }

                    Box(
                        modifier = Modifier
                            .size(58.dp)
                            .clip(CircleShape)
                            .background(radarColor.copy(alpha = 0.25f)),
                        contentAlignment = Alignment.Center
                    ) {
                        Icon(
                            imageVector = if (data.pir) Icons.Rounded.Warning else Icons.Rounded.Security,
                            contentDescription = null,
                            tint = radarColor,
                            modifier = Modifier.size(30.dp)
                        )
                    }
                }
            }
        }

        // Métricas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = AppColors.CardSurface,
                border = BorderStroke(1.dp, AppColors.CardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Total Detecciones", color = AppColors.TextMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = "${data.contadorPir}",
                        color = radarColor,
                        fontSize = 26.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
            Surface(
                modifier = Modifier.weight(1f),
                shape = RoundedCornerShape(16.dp),
                color = AppColors.CardSurface,
                border = BorderStroke(1.dp, AppColors.CardBorder)
            ) {
                Column(modifier = Modifier.padding(14.dp)) {
                    Text("Última Detección", color = AppColors.TextMuted, fontSize = 11.sp)
                    Spacer(Modifier.height(4.dp))
                    Text(
                        text = lastPirTime ?: "--:--:--",
                        color = AppColors.TextPrimary,
                        fontSize = 20.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Bitácora últimos 6 eventos
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AppColors.CardSurface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(10.dp)) {
                Text(
                    "Bitácora de Detecciones (Últimos 6)",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
                if (pirEvents.isEmpty()) {
                    Text(
                        "Sin eventos nuevos en esta sesión.",
                        color = AppColors.TextMuted,
                        fontSize = 12.sp
                    )
                } else {
                    pirEvents.forEach { ev ->
                        Surface(
                            modifier = Modifier.fillMaxWidth(),
                            shape = RoundedCornerShape(10.dp),
                            color = AppColors.Red.copy(alpha = 0.14f),
                            border = BorderStroke(1.dp, AppColors.Red.copy(alpha = 0.35f))
                        ) {
                            Row(
                                modifier = Modifier.padding(horizontal = 12.dp, vertical = 10.dp),
                                horizontalArrangement = Arrangement.SpaceBetween
                            ) {
                                Text(ev.message, color = Color(0xFFFECACA), fontSize = 12.sp)
                                Text(ev.time, color = AppColors.TextSecondary, fontSize = 11.sp, fontFamily = FontFamily.Monospace)
                            }
                        }
                    }
                }
            }
        }
    }
}
