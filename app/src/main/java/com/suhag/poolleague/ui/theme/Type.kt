package com.suhag.poolleague.ui.theme

import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import com.suhag.poolleague.R

/**
 * 3-font sports-broadcast pairing bundled 100% offline in `res/font/` (F-Droid compliant):
 * - Display / Headings: Barlow Condensed (SemiBold / Bold, uppercase, tracked)
 * - UI / Body / Pills: Plus Jakarta Sans (Regular / Medium / SemiBold / Bold)
 * - Scores / Stats / Win% / Seeds: JetBrains Mono (SemiBold / Bold, tabular numerals `tnum`)
 */
val BarlowCondensedFontFamily = FontFamily(
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold)
)

val PlusJakartaSansFontFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_medium, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_semibold, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_bold, FontWeight.Bold)
)

val JetBrainsMonoFontFamily = FontFamily(
    Font(R.font.jetbrains_mono_semibold, FontWeight.SemiBold),
    Font(R.font.jetbrains_mono_bold, FontWeight.Bold)
)

fun TextStyle.tabular(): TextStyle = copy(
    fontFamily = JetBrainsMonoFontFamily,
    fontFeatureSettings = "tnum"
)

fun TextStyle.displayFont(): TextStyle = copy(
    fontFamily = BarlowCondensedFontFamily
)
