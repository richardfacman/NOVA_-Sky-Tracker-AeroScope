package com.example.skytracker.presentation.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp

val NearBlack = Color(0xFF050508)
val DeepNavy = Color(0xFF0A0F1D)
val CyanAccent = Color(0xFF00B0FF)
val SoftWhite = Color(0xFFF0F4F8)
val StarGold = Color(0xFFFFD700)
val GuardianRed = Color(0xFFFF1744)
val DarkRedBackground = Color(0xFF0D0002)

private val StandardDarkColorScheme = darkColorScheme(
    primary = CyanAccent,
    onPrimary = NearBlack,
    secondary = StarGold,
    onSecondary = NearBlack,
    background = NearBlack,
    onBackground = SoftWhite,
    surface = DeepNavy,
    onSurface = SoftWhite,
    error = GuardianRed
)

private val GuardianRedColorScheme = darkColorScheme(
    primary = GuardianRed,
    onPrimary = Color.Black,
    secondary = GuardianRed,
    onSecondary = Color.Black,
    background = DarkRedBackground,
    onBackground = GuardianRed,
    surface = Color(0xFF1A0004),
    onSurface = GuardianRed,
    error = GuardianRed
)

val NovaTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        color = SoftWhite
    ),
    titleLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Bold,
        fontSize = 22.sp,
        color = SoftWhite
    ),
    bodyLarge = TextStyle(
        fontFamily = FontFamily.Default,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        color = SoftWhite
    ),
    labelMedium = TextStyle(
        fontFamily = FontFamily.Monospace,
        fontWeight = FontWeight.Medium,
        fontSize = 12.sp,
        color = SoftWhite
    )
)

@Composable
fun NovaTheme(
    isGuardianRedMode: Boolean = false,
    content: @Composable () -> Unit
) {
    val colorScheme = if (isGuardianRedMode) GuardianRedColorScheme else StandardDarkColorScheme
    MaterialTheme(
        colorScheme = colorScheme,
        typography = NovaTypography,
        content = content
    )
}
