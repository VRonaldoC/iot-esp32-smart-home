package com.smarthome.iot.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

object AppColors {
    val BgBase = Color(0xFF060A13)
    val BgElevated = Color(0xFF0C1220)
    val CardSurface = Color(0xFF131D31)
    val CardSurfaceAlt = Color(0xFF0E1626)
    val CardBorder = Color(0xFF27354F)

    val TextPrimary = Color(0xFFF1F5F9)
    val TextSecondary = Color(0xFF94A3B8)
    val TextMuted = Color(0xFF64748B)

    val Cyan = Color(0xFF22D3EE)
    val Sky = Color(0xFF38BDF8)
    val Blue = Color(0xFF3B82F6)
    val Indigo = Color(0xFF6366F1)
    val Emerald = Color(0xFF10B981)
    val Teal = Color(0xFF14B8A6)
    val Amber = Color(0xFFF59E0B)
    val Orange = Color(0xFFF97316)
    val Red = Color(0xFFEF4444)
    val Rose = Color(0xFFF43F5E)
}

private val SmartHomeDarkColors = darkColorScheme(
    primary = AppColors.Cyan,
    onPrimary = Color(0xFF06202A),
    secondary = AppColors.Emerald,
    onSecondary = Color(0xFF042117),
    background = AppColors.BgBase,
    onBackground = AppColors.TextPrimary,
    surface = AppColors.BgElevated,
    onSurface = AppColors.TextPrimary,
    surfaceVariant = AppColors.CardSurface,
    onSurfaceVariant = AppColors.TextSecondary,
    error = AppColors.Red
)

@Composable
fun SmartHomeIoTTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = SmartHomeDarkColors,
        content = content
    )
}
