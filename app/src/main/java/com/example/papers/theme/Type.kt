package com.example.papers.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.papers.R
import com.example.papers.model.FontPreset

// Bundled offline-first font families (no Google Fonts runtime download).
val GoogleSansFlexRoundedFamily = FontFamily(
    Font(R.font.google_sans_flex_rounded_regular, FontWeight.Normal),
    Font(R.font.google_sans_flex_rounded_medium, FontWeight.Medium),
    Font(R.font.google_sans_flex_rounded_semibold, FontWeight.SemiBold),
    Font(R.font.google_sans_flex_rounded_bold, FontWeight.Bold)
)

val PlusJakartaSansFamily = FontFamily(
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Normal),
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Medium),
    Font(R.font.plus_jakarta_sans_regular, FontWeight.SemiBold),
    Font(R.font.plus_jakarta_sans_regular, FontWeight.Bold)
)

val InterFamily = FontFamily(
    Font(R.font.inter_regular, FontWeight.Normal),
    Font(R.font.inter_regular, FontWeight.Medium),
    Font(R.font.inter_regular, FontWeight.SemiBold),
    Font(R.font.inter_regular, FontWeight.Bold)
)

val JetBrainsMonoFamily = FontFamily(
    Font(R.font.jetbrains_mono_regular, FontWeight.Normal),
    Font(R.font.jetbrains_mono_regular, FontWeight.Medium),
    Font(R.font.jetbrains_mono_regular, FontWeight.Bold)
)

private fun headingFamilyFor(preset: FontPreset): FontFamily = when (preset) {
    FontPreset.GOOGLE_SANS_FLEX_ROUNDED -> GoogleSansFlexRoundedFamily
    FontPreset.PAPERS_CURATED -> PlusJakartaSansFamily
    FontPreset.SYSTEM -> FontFamily.Default
}

private fun bodyFamilyFor(preset: FontPreset): FontFamily = when (preset) {
    FontPreset.GOOGLE_SANS_FLEX_ROUNDED -> GoogleSansFlexRoundedFamily
    FontPreset.PAPERS_CURATED -> InterFamily
    FontPreset.SYSTEM -> FontFamily.Default
}

fun buildTypography(preset: FontPreset): Typography {
    val heading = headingFamilyFor(preset)
    val body = bodyFamilyFor(preset)
    return Typography(
        displayLarge = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.2).sp),
        displayMedium = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 0.sp),
        displaySmall = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 0.sp),
        headlineLarge = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp),
        headlineMedium = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp),
        headlineSmall = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp),
        titleLarge = TextStyle(fontFamily = heading, fontWeight = FontWeight.Normal, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp),
        titleMedium = TextStyle(fontFamily = heading, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.2.sp),
        titleSmall = TextStyle(fontFamily = heading, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        bodyLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.5.sp),
        bodyMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.2.sp),
        bodySmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp),
        labelLarge = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp),
        labelMedium = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp),
        labelSmall = TextStyle(fontFamily = body, fontWeight = FontWeight.Medium, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
    )
}

/**
 * Default Typography using Google Sans Flex Rounded (offline bundled).
 */
val Typography = buildTypography(FontPreset.GOOGLE_SANS_FLEX_ROUNDED)

/**
 * Material 3 Expressive Emphasized Type Scale.
 */
object EmphasizedTypography {
    val displayLarge = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 57.sp, lineHeight = 64.sp, letterSpacing = (-0.2).sp)
    val displayMedium = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 45.sp, lineHeight = 52.sp, letterSpacing = 0.sp)
    val displaySmall = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 36.sp, lineHeight = 44.sp, letterSpacing = 0.sp)
    val headlineLarge = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 32.sp, lineHeight = 40.sp, letterSpacing = 0.sp)
    val headlineMedium = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.SemiBold, fontSize = 28.sp, lineHeight = 36.sp, letterSpacing = 0.sp)
    val headlineSmall = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.SemiBold, fontSize = 24.sp, lineHeight = 32.sp, letterSpacing = 0.sp)
    val titleLarge = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.SemiBold, fontSize = 22.sp, lineHeight = 28.sp, letterSpacing = 0.sp)
    val titleMedium = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp)
    val titleSmall = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp)
    val bodyLarge = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Medium, fontSize = 16.sp, lineHeight = 24.sp, letterSpacing = 0.15.sp)
    val bodyMedium = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Medium, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.25.sp)
    val bodySmall = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Medium, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.4.sp)
    val labelLarge = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 14.sp, lineHeight = 20.sp, letterSpacing = 0.1.sp)
    val labelMedium = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 12.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
    val labelSmall = TextStyle(fontFamily = GoogleSansFlexRoundedFamily, fontWeight = FontWeight.Bold, fontSize = 11.sp, lineHeight = 16.sp, letterSpacing = 0.5.sp)
}
