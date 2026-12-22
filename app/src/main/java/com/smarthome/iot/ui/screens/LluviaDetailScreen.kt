package com.smarthome.iot.ui.screens

import androidx.compose.animation.animateColorAsState
import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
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
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.foundation.verticalScroll
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.rounded.AccessTime
import androidx.compose.material.icons.rounded.CloudQueue
import androidx.compose.material.icons.rounded.Grain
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
import androidx.compose.ui.graphics.StrokeCap
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.data.SensorEvent
import com.smarthome.iot.ui.theme.AppColors

@Composable
fun LluviaDetailScreen(
    data: SensorData,
    lastRainTime: String?,
    rainEvents: List<SensorEvent>
) {
    val infinite = rememberInfiniteTransition(label = "rainAnim")
    val cloudBob by infinite.animateFloat(
        initialValue = -8f,
        targetValue = 8f,
        animationSpec = infiniteRepeatable(tween(2400), RepeatMode.Reverse),
        label = "cloudBob"
    )
    val rainPhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(900, easing = LinearEasing)),
        label = "rainPhase"
    )
    val cloudColor by animateColorAsState(
        targetValue = if (data.lluvia) Color(0xFF475569) else Color(0xFFBFDBFE),
        animationSpec = tween(500),
        label = "cloudColor"
    )

    val bannerColor = if (data.lluvia) AppColors.Amber else AppColors.Sky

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
            color = bannerColor.copy(alpha = 0.18f),
            border = BorderStroke(1.dp, bannerColor.copy(alpha = 0.55f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (data.lluvia) Icons.Rounded.Grain else Icons.Rounded.CloudQueue,
                    contentDescription = null,
                    tint = bannerColor,
                    modifier = Modifier.size(24.dp)
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (data.lluvia) "¡LLUVIA DETECTADA EN EXTERIOR!" else "CLIMA SECO — Techo sin precipitaciones",
                    color = bannerColor,
                    fontWeight = FontWeight.Bold,
                    fontSize = 14.sp
                )
            }
        }

        // Escena animada Canvas
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(24.dp),
            color = AppColors.CardSurface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Box(
                modifier = Modifier
                    .fillMaxWidth()
                    .height(270.dp)
                    .clip(RoundedCornerShape(24.dp))
                    .background(
                        Brush.verticalGradient(
                            colors = if (data.lluvia) {
                                listOf(Color(0xFF0B1120), Color(0xFF1E293B), Color(0xFF0F172A))
                            } else {
                                listOf(Color(0xFF0B223D), Color(0xFF0F385C), Color(0xFF0C2235))
                            }
                        )
                    )
            ) {
                Canvas(modifier = Modifier.fillMaxSize()) {
                    val cx = size.width / 2f
                    val cy = size.height * 0.34f + cloudBob

                    // Sol suave cuando está seco
                    if (!data.lluvia) {
                        drawCircle(
                            color = Color(0xFFFBBF24).copy(alpha = 0.25f),
                            radius = 52.dp.toPx(),
                            center = Offset(cx + 68.dp.toPx(), cy - 18.dp.toPx())
                        )
                        drawCircle(
                            color = Color(0xFFFDE68A),
                            radius = 28.dp.toPx(),
                            center = Offset(cx + 68.dp.toPx(), cy - 18.dp.toPx())
                        )
                    }

                    // Gotas cayendo cuando llueve
                    if (data.lluvia) {
                        val dropCount = 14
                        for (i in 0 until dropCount) {
                            val offsetNorm = (rainPhase + i * 0.19f) % 1f
                            val startX = cx - 80.dp.toPx() + (i % 7) * 26.dp.toPx()
                            val startY = cy + 36.dp.toPx() + offsetNorm * (size.height * 0.45f)
                            drawLine(
                                color = Color(0xFF7DD3FC).copy(alpha = (1f - offsetNorm) * 0.9f),
                                start = Offset(startX, startY),
                                end = Offset(startX - 5.dp.toPx(), startY + 18.dp.toPx()),
                                strokeWidth = 3.dp.toPx(),
                                cap = StrokeCap.Round
                            )
                        }
                    }

                    // Nube compuesta por círculos
                    drawCircle(color = cloudColor, radius = 38.dp.toPx(), center = Offset(cx - 42.dp.toPx(), cy + 10.dp.toPx()))
                    drawCircle(color = cloudColor, radius = 48.dp.toPx(), center = Offset(cx, cy - 8.dp.toPx()))
                    drawCircle(color = cloudColor, radius = 36.dp.toPx(), center = Offset(cx + 44.dp.toPx(), cy + 12.dp.toPx()))
                    drawRect(
                        color = cloudColor,
                        topLeft = Offset(cx - 46.dp.toPx(), cy + 10.dp.toPx()),
                        size = androidx.compose.ui.geometry.Size(92.dp.toPx(), 38.dp.toPx())
                    )

                    // Línea de superficie
                    val groundY = size.height - 42.dp.toPx()
                    drawRect(
                        color = Color(0xFF09101F).copy(alpha = 0.85f),
                        topLeft = Offset(0f, groundY),
                        size = androidx.compose.ui.geometry.Size(size.width, 42.dp.toPx())
                    )
                }

                Text(
                    text = if (data.lluvia) "Sensor LM393: HÚMEDO (lluvia activa)" else "Sensor LM393: SECO (despejado)",
                    color = AppColors.TextSecondary,
                    fontSize = 11.sp,
                    fontFamily = FontFamily.Monospace,
                    modifier = Modifier
                        .align(Alignment.BottomCenter)
                        .padding(bottom = 12.dp)
                )
            }
        }

        // Métrica hora de última detección
        Surface(
            modifier = Modifier.fillMaxWidth(),
            shape = RoundedCornerShape(18.dp),
            color = AppColors.CardSurface,
            border = BorderStroke(1.dp, AppColors.CardBorder)
        ) {
            Row(
                modifier = Modifier.padding(16.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(Icons.Rounded.AccessTime, contentDescription = null, tint = AppColors.Sky)
                Spacer(Modifier.width(12.dp))
                Column {
                    Text("Última detección de lluvia", color = AppColors.TextMuted, fontSize = 12.sp)
                    Text(
                        text = lastRainTime ?: "Sin registros en sesión",
                        color = AppColors.TextPrimary,
                        fontSize = 18.sp,
                        fontWeight = FontWeight.Bold,
                        fontFamily = FontFamily.Monospace
                    )
                }
            }
        }

        // Historial reciente
        if (rainEvents.isNotEmpty()) {
            Surface(
                modifier = Modifier.fillMaxWidth(),
                shape = RoundedCornerShape(18.dp),
                color = AppColors.CardSurface,
                border = BorderStroke(1.dp, AppColors.CardBorder)
            ) {
                Column(modifier = Modifier.padding(16.dp), verticalArrangement = Arrangement.spacedBy(8.dp)) {
                    Text("Eventos recientes", color = AppColors.TextPrimary, fontWeight = FontWeight.Bold)
                    rainEvents.forEach { ev ->
                        Row(
                            modifier = Modifier.fillMaxWidth(),
                            horizontalArrangement = Arrangement.SpaceBetween
                        ) {
                            Text(ev.message, color = AppColors.TextSecondary, fontSize = 12.sp)
                            Text(ev.time, color = AppColors.Sky, fontSize = 12.sp, fontFamily = FontFamily.Monospace)
                        }
                    }
                }
            }
        }
    }
}
