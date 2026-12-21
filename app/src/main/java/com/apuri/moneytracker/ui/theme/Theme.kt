package com.apuri.moneytracker.ui.theme

import android.os.Build
import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.dynamicDarkColorScheme
import androidx.compose.material3.dynamicLightColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.platform.LocalContext

val ProfitGreen = Color(0xFF1B7A43)
val ProfitGreenDark = Color(0xFF66D191)
val ExpenseRed = Color(0xFFC62828)
val ExpenseRedDark = Color(0xFFEF9A9A)

private val LightColors = lightColorScheme(
    primary = Color(0xFF1A1C1E),
    onPrimary = Color(0xFFFFFFFF),
    primaryContainer = Color(0xFFE2E6EA),
    onPrimaryContainer = Color(0xFF1A1C1E),
    secondary = Color(0xFF4F5D6B),
    onSecondary = Color(0xFFFFFFFF),
    background = Color(0xFFF7F8FA),
    onBackground = Color(0xFF141618),
    surface = Color(0xFFFFFFFF),
    onSurface = Color(0xFF141618),
    surfaceVariant = Color(0xFFECEFF3),
    onSurfaceVariant = Color(0xFF525860),
    outline = Color(0xFFD0D6DE)
)

private val DarkColors = darkColorScheme(
    primary = Color(0xFFE2E6EA),
    onPrimary = Color(0xFF141618),
    primaryContainer = Color(0xFF2B3036),
    onPrimaryContainer = Color(0xFFE2E6EA),
    secondary = Color(0xFF9AA5B1),
    onSecondary = Color(0xFF141618),
    background = Color(0xFF101214),
    onBackground = Color(0xFFECEEF0),
    surface = Color(0xFF181B1F),
    onSurface = Color(0xFFECEEF0),
    surfaceVariant = Color(0xFF23272D),
    onSurfaceVariant = Color(0xFF9AA5B1),
    outline = Color(0xFF343A42)
)

@Composable
fun MoneyTrackerTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    dynamicColor: Boolean = true,
    content: @Composable () -> Unit
) {
    val colorScheme = when {
        dynamicColor && Build.VERSION.SDK_INT >= Build.VERSION_CODES.S -> {
            val context = LocalContext.current
            if (darkTheme) dynamicDarkColorScheme(context) else dynamicLightColorScheme(context)
        }
        darkTheme -> DarkColors
        else -> LightColors
    }

    MaterialTheme(
        colorScheme = colorScheme,
        content = content
    )
}
