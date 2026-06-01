package com.nova.mobile.presentation.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

private val NovaAccent = Color(0xFF7C5CFF)
private val NovaAccentDark = Color(0xFF9D85FF)
private val NovaSurface = Color(0xFF0E0F13)
private val NovaSurfaceVariant = Color(0xFF1A1C22)
private val NovaOnSurface = Color(0xFFE7E6EA)
private val NovaError = Color(0xFFEF4F6A)

private val DarkColors = darkColorScheme(
    primary = NovaAccentDark,
    onPrimary = Color.Black,
    primaryContainer = Color(0xFF2E2459),
    onPrimaryContainer = Color(0xFFE3DAFF),
    secondary = Color(0xFF65D6AD),
    onSecondary = Color.Black,
    background = NovaSurface,
    onBackground = NovaOnSurface,
    surface = NovaSurface,
    onSurface = NovaOnSurface,
    surfaceVariant = NovaSurfaceVariant,
    onSurfaceVariant = Color(0xFFB6B5BB),
    error = NovaError,
    onError = Color.White
)

private val LightColors = lightColorScheme(
    primary = NovaAccent,
    onPrimary = Color.White,
    primaryContainer = Color(0xFFE3DAFF),
    onPrimaryContainer = Color(0xFF1B1144),
    secondary = Color(0xFF00876A),
    onSecondary = Color.White,
    background = Color(0xFFFAFAFC),
    onBackground = Color(0xFF111114),
    surface = Color.White,
    onSurface = Color(0xFF111114),
    surfaceVariant = Color(0xFFEDECF1),
    onSurfaceVariant = Color(0xFF4E4D55),
    error = NovaError,
    onError = Color.White
)

private val NovaTypography = Typography(
    displayLarge = TextStyle(fontSize = 40.sp, fontWeight = FontWeight.SemiBold, letterSpacing = (-0.5).sp),
    headlineLarge = TextStyle(fontSize = 28.sp, fontWeight = FontWeight.SemiBold),
    headlineMedium = TextStyle(fontSize = 22.sp, fontWeight = FontWeight.SemiBold),
    titleLarge = TextStyle(fontSize = 18.sp, fontWeight = FontWeight.SemiBold),
    titleMedium = TextStyle(fontSize = 16.sp, fontWeight = FontWeight.Medium),
    bodyLarge = TextStyle(fontSize = 15.sp, fontWeight = FontWeight.Normal),
    bodyMedium = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Normal),
    bodySmall = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontSize = 14.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.1.sp),
    labelMedium = TextStyle(fontSize = 12.sp, fontWeight = FontWeight.Medium, letterSpacing = 0.5.sp)
)

@Composable
fun NovaTheme(
    darkTheme: Boolean = isSystemInDarkTheme(),
    content: @Composable () -> Unit
) {
    MaterialTheme(
        colorScheme = if (darkTheme) DarkColors else LightColors,
        typography = NovaTypography,
        content = content
    )
}
