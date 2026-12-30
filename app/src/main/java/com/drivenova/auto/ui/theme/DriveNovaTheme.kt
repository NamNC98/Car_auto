package com.drivenova.auto.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.drivenova.auto.model.DashboardSettings
import com.drivenova.auto.model.ThemeSchedule
import java.time.LocalTime

@Composable
fun isDarkModeEffective(settings: DashboardSettings): Boolean {
    return when (settings.themeSchedule) {
        ThemeSchedule.DARK -> true
        ThemeSchedule.LIGHT -> false
        ThemeSchedule.AUTO_TIME -> {
            val hour = LocalTime.now().hour
            hour < 6 || hour >= 18
        }
    }
}

private val AutomotiveTypography = Typography(
    headlineMedium = TextStyle(fontSize = 24.sp, fontWeight = FontWeight.Bold, letterSpacing = (-0.3).sp),
    titleMedium = TextStyle(fontSize = 17.sp, fontWeight = FontWeight.SemiBold),
    bodyMedium = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    labelMedium = TextStyle(fontSize = 13.sp, fontWeight = FontWeight.Medium)
)

@Composable
fun DriveNovaTheme(
    settings: DashboardSettings,
    content: @Composable () -> Unit
) {
    val dark = isDarkModeEffective(settings)
    val accent = settings.accentPalette
    val colorScheme = if (dark) {
        darkColorScheme(
            primary = accent.primary,
            secondary = accent.secondary,
            background = Color(0xFF0A0F1E),
            surface = Color(0xFF131B2E),
            onPrimary = Color(0xFF04101A),
            onBackground = Color(0xFFF1F5F9),
            onSurface = Color(0xFFE2E8F0)
        )
    } else {
        lightColorScheme(
            primary = accent.secondary,
            secondary = accent.primary,
            background = Color(0xFFF1F5F9),
            surface = Color(0xFFFFFFFF),
            onPrimary = Color.White,
            onBackground = Color(0xFF0F172A),
            onSurface = Color(0xFF1E293B)
        )
    }

    MaterialTheme(
        colorScheme = colorScheme,
        typography = AutomotiveTypography,
        content = content
    )
}
