package com.brakenus.maunkayipesya.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.brakenus.maunkayipesya.R

// =============================================================================
// MAUN Kayıp Eşya — Compact Campus UI (Light Palette Only)
// =============================================================================

// Brand & Primary Roles
val MaunPrimary = Color(0xFF620017)
val MaunPrimaryContainer = Color(0xFF8C0025)
val MaunCrimson = Color(0xFF8C0025)
val MaunCrimsonDark = Color(0xFF620017)
val MaunCrimsonLight = Color(0xFFB2263D)
val MaunRoseSoft = Color(0xFFFEDADA)

// Secondary (Emerald Teal — Kavuşan / Verified)
val MaunSecondary = Color(0xFF006B57)
val MaunSecondaryContainer = Color(0xFF97F4D9)
val MaunOnSecondaryContainer = Color(0xFF00382C)

// Tertiary (Warm Amber — Danışmada / Pending)
val MaunTertiary = Color(0xFF482400)
val MaunTertiaryContainer = Color(0xFFFFDCC3)
val MaunOnTertiaryContainer = Color(0xFF4D2600)

// Error
val MaunError = Color(0xFFBA1A1A)
val MaunErrorContainer = Color(0xFFFFDAD6)
val MaunOnErrorContainer = Color(0xFF93000A)

// Surfaces & Neutrals
val MaunBackground = Color(0xFFFFF8F7)
val MaunSurface = Color(0xFFFFFFFF)
val MaunSurfaceDim = Color(0xFFE3D7D8)
val MaunSurfaceLow = Color(0xFFFDF1F2)
val MaunSurfaceContainer = Color(0xFFF7EBEC)
val MaunSurfaceContainerHigh = Color(0xFFF2E5E6)
val MaunSurfaceHighest = Color(0xFFECE0E1)

val MaunTextDark = Color(0xFF201A1B)
val MaunTextMuted = Color(0xFF594141)
val MaunOutline = Color(0xFF8D7071)
val MaunBorder = Color(0xFFE1BEBF)
val MaunOutlineVariant = Color(0xFFE1BEBF)

val MaunInverseSurface = Color(0xFF352F30)
val MaunInverseOnSurface = Color(0xFFFAEEEF)
val MaunInversePrimary = Color(0xFFFFB3B5)

// Accent / Semantic Status Tokens
val StatusAmber = Color(0xFFD97707)
val StatusBlue = Color(0xFF1D4ED8)
val StatusBlueBg = Color(0xFFDBEAFE)

// Durum Rozeti Renk Çiftleri (4 distinct semantic pairs)
val StatusLostBg = Color(0xFFFFDAD6)
val StatusLostText = Color(0xFF93000A)

val StatusFoundBg = Color(0xFFDBEAFE)
val StatusFoundText = Color(0xFF1D4ED8)

val StatusSecurityBg = Color(0xFFFFDCC3)
val StatusSecurityText = Color(0xFF4D2600)

val StatusDeliveredBg = Color(0xFF97F4D9)
val StatusDeliveredText = Color(0xFF00382C)

// =============================================================================
// Typography — Sora (Display/Headline/Title), Lato (Body/Label), Spline Sans Mono
// =============================================================================

val SoraFontFamily = FontFamily(
    Font(R.font.sora_semibold, FontWeight.SemiBold),
    Font(R.font.sora_bold, FontWeight.Bold)
)

val LatoFontFamily = FontFamily(
    Font(R.font.lato_regular, FontWeight.Normal),
    Font(R.font.lato_bold, FontWeight.Bold)
)

val SplineMonoFontFamily = FontFamily(
    Font(R.font.spline_sans_mono_medium, FontWeight.Medium)
)

val MaunMonoSmall = TextStyle(
    fontFamily = SplineMonoFontFamily,
    fontWeight = FontWeight.Medium,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.sp
)

val MaunTypography = Typography(
    displayLarge = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 36.sp,
        lineHeight = 42.sp,
        letterSpacing = (-0.5).sp
    ),
    displayMedium = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 26.sp,
        lineHeight = 32.sp,
        letterSpacing = (-0.4).sp
    ),
    headlineLarge = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 30.sp,
        letterSpacing = (-0.3).sp
    ),
    headlineMedium = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    headlineSmall = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 22.sp,
        letterSpacing = (-0.15).sp
    ),
    titleLarge = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 18.sp,
        lineHeight = 24.sp,
        letterSpacing = (-0.2).sp
    ),
    titleMedium = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        letterSpacing = (-0.1).sp
    ),
    titleSmall = TextStyle(
        fontFamily = SoraFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        letterSpacing = 0.sp
    ),
    bodySmall = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.sp
    ),
    labelLarge = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 14.sp,
        lineHeight = 18.sp,
        letterSpacing = 0.1.sp
    ),
    labelMedium = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.1.sp
    ),
    labelSmall = TextStyle(
        fontFamily = LatoFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.2.sp
    )
)

private val LightColors = lightColorScheme(
    primary = MaunPrimary,
    onPrimary = Color.White,
    primaryContainer = MaunPrimaryContainer,
    onPrimaryContainer = Color.White,
    secondary = MaunSecondary,
    onSecondary = Color.White,
    secondaryContainer = MaunSecondaryContainer,
    onSecondaryContainer = MaunOnSecondaryContainer,
    tertiary = MaunTertiary,
    onTertiary = Color.White,
    tertiaryContainer = MaunTertiaryContainer,
    onTertiaryContainer = MaunOnTertiaryContainer,
    error = MaunError,
    onError = Color.White,
    errorContainer = MaunErrorContainer,
    onErrorContainer = MaunOnErrorContainer,
    background = MaunBackground,
    onBackground = MaunTextDark,
    surface = MaunBackground,
    onSurface = MaunTextDark,
    surfaceVariant = MaunRoseSoft,
    onSurfaceVariant = MaunTextMuted,
    surfaceDim = MaunSurfaceDim,
    surfaceBright = MaunBackground,
    surfaceContainerLowest = MaunSurface,
    surfaceContainerLow = MaunSurfaceLow,
    surfaceContainer = MaunSurfaceContainer,
    surfaceContainerHigh = MaunSurfaceContainerHigh,
    surfaceContainerHighest = MaunSurfaceHighest,
    outline = MaunOutline,
    outlineVariant = MaunOutlineVariant,
    inverseSurface = MaunInverseSurface,
    inverseOnSurface = MaunInverseOnSurface,
    inversePrimary = MaunInversePrimary,
    scrim = Color.Black
)

@Composable
fun MaunKayipEsyaTheme(content: @Composable () -> Unit) {
    MaterialTheme(
        colorScheme = LightColors,
        typography = MaunTypography,
        content = content
    )
}
