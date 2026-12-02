package com.brakenus.maunkayipesya.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

// Kırmızı-Beyaz Kurumsal MAUN Renk Paleti
val MaunCrimson = Color(0xFF9E1329)
val MaunCrimsonDark = Color(0xFF6B0A1B)
val MaunCrimsonLight = Color(0xFFD63348)
val MaunRoseSoft = Color(0xFFFCE8EB)

val MaunBackground = Color(0xFFF6F7F9)
val MaunSurface = Color(0xFFFFFFFF)
val MaunBorder = Color(0xFFE5E7EB)
val MaunTextDark = Color(0xFF161B26)
val MaunTextMuted = Color(0xFF64748B)

// Durum Rozeti Renkleri
val StatusLostBg = Color(0xFFFEE2E2)
val StatusLostText = Color(0xFFB91C1C)

val StatusFoundBg = Color(0xFFDBEAFE)
val StatusFoundText = Color(0xFF1D4ED8)

val StatusSecurityBg = Color(0xFFDCFCE7)
val StatusSecurityText = Color(0xFF15803D)

val StatusDeliveredBg = Color(0xFFD1FAE5)
val StatusDeliveredText = Color(0xFF047857)

private val LightColors = lightColorScheme(
    primary = MaunCrimson,
    secondary = MaunCrimsonLight,
    tertiary = StatusFoundText,
    background = MaunBackground,
    surface = MaunSurface,
    onPrimary = Color.White,
    onSecondary = Color.White,
    onBackground = MaunTextDark,
    onSurface = MaunTextDark,
    outline = MaunBorder
)

@Composable
fun MaunKayipEsyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        content = content
    )
}
