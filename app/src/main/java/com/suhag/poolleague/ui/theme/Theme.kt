package com.suhag.poolleague.ui.theme

import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.Typography
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.runtime.Immutable
import androidx.compose.runtime.ReadOnlyComposable
import androidx.compose.runtime.staticCompositionLocalOf
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.Dp
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.sp
import com.suhag.poolleague.data.ThemeMode

@Immutable
data class PoolPalette(
    val isDark: Boolean,
    val background: Color,
    val chromeSurface: Color,
    val card: Color,
    val cardRaised: Color,
    val cardBorder: Color,
    val cardBorderStrong: Color,
    val hairline: Color,
    val inputBg: Color,
    val cardElevation: Dp,

    // Primary UI accent (Dark: matte gold, Light: bold print black)
    val accent: Color,
    val accentSoft: Color,
    val accentBorder: Color,
    val onAccent: Color,

    // Trophy / Champion / Gold accent
    val gold: Color,
    val goldSoft: Color,
    val goldBorder: Color,
    val goldHighlight: Color,
    val goldDeep: Color,
    val goldRim: Color,
    val onGold: Color,
    val silver: Color,
    val silverSoft: Color,
    val podiumSilver: Color,
    val bronze: Color,
    val bronzeSoft: Color,
    val podiumBronze: Color,
    val bucket: Color,

    // Typography
    val textPrimary: Color,
    val textSecondary: Color,
    val textMuted: Color,

    // Semantic states (strictly zero green/emerald)
    val win: Color,
    val winSoft: Color,
    val danger: Color,
    val dangerSoft: Color,
    val info: Color,
    val infoSoft: Color,

    val navIndicator: Color
)

private val DarkPoolPalette = PoolPalette(
    isDark = true,
    background = Color(0xFF0A0A0A),
    chromeSurface = Color(0xFF0A0A0A),
    card = Color(0xFF141414),
    cardRaised = Color(0xFF1C1C1C),
    cardBorder = Color(0xFF262626),
    cardBorderStrong = Color(0xFF3A3A3A),
    hairline = Color(0xFF222222),
    inputBg = Color(0xFF0E0E0E),
    cardElevation = 0.dp,

    accent = Color(0xFFE5B94C),
    accentSoft = Color(0xFF1F1B12),
    accentBorder = Color(0xFFE5B94C),
    onAccent = Color(0xFF0A0A0A),

    gold = Color(0xFFE5B94C),
    goldSoft = Color(0xFF1F1B12),
    goldBorder = Color(0xFFE5B94C),
    goldHighlight = Color(0xFFF7DB88),
    goldDeep = Color(0xFFB58922),
    goldRim = Color(0xFFFFEBA8),
    onGold = Color(0xFF1A1204),
    silver = Color(0xFFD0D0D0),
    silverSoft = Color(0xFF222222),
    podiumSilver = Color(0xFFC8C8C8),
    bronze = Color(0xFFC89060),
    bronzeSoft = Color(0xFF221A14),
    podiumBronze = Color(0xFFCD7F32),
    bucket = Color(0xFF8AA4B8),

    textPrimary = Color(0xFFF5F5F5),
    textSecondary = Color(0xFF9CA3AF),
    textMuted = Color(0xFF6B7280),

    win = Color(0xFFE5B94C),
    winSoft = Color(0xFF1C1912),
    danger = Color(0xFFE5484D),
    dangerSoft = Color(0xFF241415),
    info = Color(0xFFB8B8B8),
    infoSoft = Color(0xFF1E1E1E),

    navIndicator = Color(0xFF1E1E1E)
)

private val LightPoolPalette = PoolPalette(
    isDark = false,
    background = Color(0xFFF4F4F2),
    chromeSurface = Color(0xFFFFFFFF),
    card = Color(0xFFFFFFFF),
    cardRaised = Color(0xFFECECE8),
    cardBorder = Color(0xFFDFDFDC),
    cardBorderStrong = Color(0xFFC5C5C0),
    hairline = Color(0xFFE7E7E3),
    inputBg = Color(0xFFF7F7F5),
    cardElevation = 0.dp,

    accent = Color(0xFF0D0D0D),
    accentSoft = Color(0xFFECECE8),
    accentBorder = Color(0xFF0D0D0D),
    onAccent = Color(0xFFFFFFFF),

    gold = Color(0xFFB8860B),
    goldSoft = Color(0xFFF5EFE0),
    goldBorder = Color(0xFFB8860B),
    goldHighlight = Color(0xFFF7DB88),
    goldDeep = Color(0xFFB58922),
    goldRim = Color(0xFFFFEBA8),
    onGold = Color(0xFF1A1204),
    silver = Color(0xFF6B6B68),
    silverSoft = Color(0xFFE8E8E4),
    podiumSilver = Color(0xFF707070),
    bronze = Color(0xFF9C602E),
    bronzeSoft = Color(0xFFF3EAE1),
    podiumBronze = Color(0xFFA86420),
    bucket = Color(0xFF557185),

    textPrimary = Color(0xFF0D0D0D),
    textSecondary = Color(0xFF525250),
    textMuted = Color(0xFF6E6E6A),

    win = Color(0xFF0D0D0D),
    winSoft = Color(0xFFECECE8),
    danger = Color(0xFFC93237),
    dangerSoft = Color(0xFFF8EBEB),
    info = Color(0xFF333333),
    infoSoft = Color(0xFFECECE8),

    navIndicator = Color(0xFFEBEBE7)
)

val LocalPoolPalette = staticCompositionLocalOf { DarkPoolPalette }

object PoolTheme {
    val colors: PoolPalette
        @Composable
        @ReadOnlyComposable
        get() = LocalPoolPalette.current
}

private fun typographyFor(p: PoolPalette): Typography = Typography(
    displaySmall = TextStyle(
        fontFamily = BarlowCondensedFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 30.sp,
        lineHeight = 32.sp,
        letterSpacing = 1.0.sp,
        color = p.textPrimary
    ),
    headlineSmall = TextStyle(
        fontFamily = BarlowCondensedFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 24.sp,
        lineHeight = 26.sp,
        letterSpacing = 0.9.sp,
        color = p.textPrimary
    ),
    titleLarge = TextStyle(
        fontFamily = BarlowCondensedFontFamily,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 24.sp,
        letterSpacing = 0.6.sp,
        color = p.textPrimary
    ),
    titleMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 15.sp,
        lineHeight = 20.sp,
        color = p.textPrimary
    ),
    bodyMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 20.sp,
        color = p.textPrimary
    ),
    bodySmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.Normal,
        fontSize = 12.sp,
        lineHeight = 16.sp,
        color = p.textSecondary
    ),
    labelLarge = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 13.sp,
        lineHeight = 16.sp,
        letterSpacing = 0.4.sp
    ),
    labelMedium = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.5.sp,
        color = p.textSecondary
    ),
    labelSmall = TextStyle(
        fontFamily = PlusJakartaSansFontFamily,
        fontWeight = FontWeight.SemiBold,
        fontSize = 11.sp,
        lineHeight = 14.sp,
        letterSpacing = 0.4.sp,
        color = p.textMuted
    )
)

// Note: `tabular()` lives in Type.kt (JetBrains Mono + `fontFeatureSettings = "tnum"`)

@Composable
fun PoolLeagueTheme(
    themeMode: ThemeMode = ThemeMode.DARK,
    content: @Composable () -> Unit
) {
    val palette = if (themeMode == ThemeMode.DARK) DarkPoolPalette else LightPoolPalette
    val colorScheme = if (palette.isDark) {
        darkColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.accent,
            secondary = palette.gold,
            onSecondary = palette.onAccent,
            secondaryContainer = palette.goldSoft,
            onSecondaryContainer = palette.gold,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.chromeSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            outlineVariant = palette.hairline,
            error = palette.danger,
            onError = Color.White
        )
    } else {
        lightColorScheme(
            primary = palette.accent,
            onPrimary = palette.onAccent,
            primaryContainer = palette.accentSoft,
            onPrimaryContainer = palette.accent,
            secondary = palette.gold,
            onSecondary = Color.White,
            secondaryContainer = palette.goldSoft,
            onSecondaryContainer = palette.gold,
            background = palette.background,
            onBackground = palette.textPrimary,
            surface = palette.chromeSurface,
            onSurface = palette.textPrimary,
            surfaceVariant = palette.card,
            onSurfaceVariant = palette.textSecondary,
            outline = palette.cardBorder,
            outlineVariant = palette.hairline,
            error = palette.danger,
            onError = Color.White
        )
    }

    CompositionLocalProvider(LocalPoolPalette provides palette) {
        MaterialTheme(
            colorScheme = colorScheme,
            typography = typographyFor(palette),
            content = content
        )
    }
}
