package com.smarthome.iot.ui.screens

import androidx.compose.animation.core.LinearEasing
import androidx.compose.animation.core.RepeatMode
import androidx.compose.animation.core.Spring
import androidx.compose.animation.core.animateFloat
import androidx.compose.animation.core.animateFloatAsState
import androidx.compose.animation.core.infiniteRepeatable
import androidx.compose.animation.core.rememberInfiniteTransition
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
import androidx.compose.material.icons.rounded.Warning
import androidx.compose.material3.Icon
import androidx.compose.material3.Surface
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.alpha
import androidx.compose.ui.geometry.CornerRadius
import androidx.compose.ui.geometry.Offset
import androidx.compose.ui.geometry.Size
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.graphics.Path
import androidx.compose.ui.graphics.PathEffect
import androidx.compose.ui.graphics.drawscope.Stroke
import androidx.compose.ui.graphics.drawscope.clipPath
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.smarthome.iot.data.SensorData
import com.smarthome.iot.ui.theme.AppColors
import kotlin.math.PI
import kotlin.math.sin

@Composable
fun AguaDetailScreen(data: SensorData) {
    val isOverflow = data.aguaAdc > 1000
    val animatedLevel by animateFloatAsState(
        targetValue = (data.aguaPorcentaje / 100f).coerceIn(0f, 1f),
        animationSpec = spring(stiffness = Spring.StiffnessLow),
        label = "waterLevel"
    )
    val infinite = rememberInfiniteTransition(label = "waveTransition")
    val wavePhase by infinite.animateFloat(
        initialValue = 0f,
        targetValue = (2f * PI).toFloat(),
        animationSpec = infiniteRepeatable(tween(2200, easing = LinearEasing)),
        label = "wavePhase"
    )
    val blinkAlpha by infinite.animateFloat(
        initialValue = 0.5f,
        targetValue = 1f,
        animationSpec = infiniteRepeatable(tween(650), RepeatMode.Reverse),
        label = "alertBlink"
    )

    val waterColor = if (isOverflow) AppColors.Red else AppColors.Sky
    val waveBackColor = if (isOverflow) AppColors.Orange.copy(alpha = 0.55f) else AppColors.Cyan.copy(alpha = 0.45f)

    Column(
        modifier = Modifier
            .fillMaxSize()
            .verticalScroll(rememberScrollState())
            .padding(horizontal = 14.dp, vertical = 10.dp),
        verticalArrangement = Arrangement.spacedBy(14.dp)
    ) {
        // Banner de alerta parpadeante cuando ADC > 1000
        Surface(
            modifier = Modifier
                .fillMaxWidth()
                .alpha(if (isOverflow) blinkAlpha else 1f),
            shape = RoundedCornerShape(16.dp),
            color = (if (isOverflow) AppColors.Red else AppColors.Emerald).copy(alpha = 0.18f),
            border = BorderStroke(1.dp, (if (isOverflow) AppColors.Red else AppColors.Emerald).copy(alpha = 0.65f))
        ) {
            Row(
                modifier = Modifier.padding(14.dp),
                verticalAlignment = Alignment.CenterVertically
            ) {
                Icon(
                    imageVector = if (isOverflow) Icons.Rounded.Warning else Icons.Rounded.CheckCircle,
                    contentDescription = null,
                    tint = if (isOverflow) AppColors.Red else AppColors.Emerald
                )
                Spacer(Modifier.width(10.dp))
                Text(
                    text = if (isOverflow) {
                        "¡ALERTA DE DESBORDE / INUNDACIÓN! (ADC ${data.aguaAdc})"
                    } else {
                        "Nivel seguro dentro del tanque (${data.aguaPorcentaje}%)"
                    },
                    color = if (isOverflow) Color(0xFFFECACA) else AppColors.Emerald,
                    fontWeight = FontWeight.Bold,
                    fontSize = 13.sp
                )
            }
        }

        // Tanque animado con olas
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
                    "Cisterna / Tanque de Agua",
                    color = AppColors.TextPrimary,
                    fontWeight = FontWeight.Bold,
                    fontSize = 16.sp,
                    modifier = Modifier.align(Alignment.Start)
                )
                Spacer(Modifier.height(14.dp))

                Box(
                    modifier = Modifier.size(width = 230.dp, height = 280.dp),
                    contentAlignment = Alignment.Center
                ) {
                    Canvas(modifier = Modifier.fillMaxSize()) {
                        val tankPath = Path().apply {
                            addRoundRect(
                                androidx.compose.ui.geometry.RoundRect(
                                    left = 0f,
                                    top = 0f,
                                    right = size.width,
                                    bottom = size.height,
                                    cornerRadius = CornerRadius(24.dp.toPx(), 24.dp.toPx())
                                )
                            )
                        }

                        drawPath(tankPath, color = Color(0xFF0A101E))

                        clipPath(tankPath) {
                            val surfaceY = size.height * (1f - animatedLevel)

                            // Ola trasera
                            val backWave = Path().apply {
                                moveTo(0f, size.height)
                                lineTo(0f, surfaceY)
                                val steps = 40
                                for (i in 0..steps) {
                                    val x = size.width * (i.toFloat() / steps)
                                    val y = surfaceY + sin((x / size.width) * 2.5f * PI + wavePhase + 1.4f).toFloat() * 10.dp.toPx()
                                    lineTo(x, y)
                                }
                                lineTo(size.width, size.height)
                                close()
                            }
                            drawPath(backWave, color = waveBackColor)

                            // Ola delantera
                            val frontWave = Path().apply {
                                moveTo(0f, size.height)
                                lineTo(0f, surfaceY)
                                val steps = 40
                                for (i in 0..steps) {
                                    val x = size.width * (i.toFloat() / steps)
                                    val y = surfaceY + sin((x / size.width) * 2.2f * PI - wavePhase).toFloat() * 8.dp.toPx()
                                    lineTo(x, y)
                                }
                                lineTo(size.width, size.height)
                                close()
                            }
                            drawPath(frontWave, color = waterColor.copy(alpha = 0.88f))
                        }

                        // Línea roja punteada en 32% (umbral ADC > 1000)
                        val thresholdY = size.height * (1f - 0.32f)
                        drawLine(
                            color = AppColors.Red,
                            start = Offset(0f, thresholdY),
                            end = Offset(size.width, thresholdY),
                            strokeWidth = 2.5.dp.toPx(),
                            pathEffect = PathEffect.dashPathEffect(floatArrayOf(16f, 10f), 0f)
                        )

                        // Borde del tanque
                        drawPath(
                            tankPath,
                            color = Color(0xFF475569),
                            style = Stroke(width = 3.dp.toPx())
                        )
                    }

                    Column(horizontalAlignment = Alignment.CenterHorizontally) {
                        Text(
                            text = "${data.aguaPorcentaje}%",
                            color = Color.White,
                            fontSize = 40.sp,
                            fontWeight = FontWeight.ExtraBold,
                            fontFamily = FontFamily.Monospace
                        )
                        Text(
                            text = "ADC ${data.aguaAdc} / 4095",
                            color = Color(0xFFE2E8F0),
                            fontSize = 13.sp,
                            fontFamily = FontFamily.Monospace,
                            fontWeight = FontWeight.SemiBold
                        )
                    }
                }

                Spacer(Modifier.height(10.dp))
                Surface(
                    shape = RoundedCornerShape(10.dp),
                    color = AppColors.Red.copy(alpha = 0.2f),
                    border = BorderStroke(1.dp, AppColors.Red.copy(alpha = 0.55f))
                ) {
                    Text(
                        text = "NIVEL MÁXIMO DE ALERTA (32% / ADC > 1000)",
                        color = Color(0xFFFECACA),
                        fontSize = 10.sp,
                        fontWeight = FontWeight.Bold,
                        modifier = Modifier.padding(horizontal = 10.dp, vertical = 5.dp)
                    )
                }
            }
        }

        // Tarjetas métricas
        Row(
            modifier = Modifier.fillMaxWidth(),
            horizontalArrangement = Arrangement.spacedBy(12.dp)
        ) {
            MetricBox(
                modifier = Modifier.weight(1f),
                label = "Porcentaje",
                value = "${data.aguaPorcentaje}%",
                color = if (isOverflow) AppColors.Orange else AppColors.Teal
            )
            MetricBox(
                modifier = Modifier.weight(1f),
                label = "Valor Crudo ADC",
                value = "${data.aguaAdc}",
                color = if (isOverflow) AppColors.Red else AppColors.TextPrimary
            )
        }
    }
}

@Composable
private fun MetricBox(modifier: Modifier, label: String, value: String, color: Color) {
    Surface(
        modifier = modifier,
        shape = RoundedCornerShape(16.dp),
        color = AppColors.CardSurface,
        border = BorderStroke(1.dp, AppColors.CardBorder)
    ) {
        Column(modifier = Modifier.padding(14.dp)) {
            Text(label, color = AppColors.TextMuted, fontSize = 11.sp)
            Spacer(Modifier.height(4.dp))
            Text(value, color = color, fontSize = 24.sp, fontWeight = FontWeight.Bold, fontFamily = FontFamily.Monospace)
        }
    }
}
