package com.example.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.example.R

object AppFontFamilies {
    val Cormorant = FontFamily(
        Font(R.font.cormorant_garamond, FontWeight.Normal),
        Font(R.font.cormorant_garamond, FontWeight.Medium),
        Font(R.font.cormorant_garamond, FontWeight.SemiBold),
        Font(R.font.cormorant_garamond, FontWeight.Bold),
    )

    val Playfair = FontFamily(
        Font(R.font.playfair_display, FontWeight.Normal),
        Font(R.font.playfair_display, FontWeight.Medium),
        Font(R.font.playfair_display, FontWeight.SemiBold),
        Font(R.font.playfair_display, FontWeight.Bold),
    )

    val PlusJakarta = FontFamily(
        Font(R.font.plus_jakarta_sans, FontWeight.Normal),
        Font(R.font.plus_jakarta_sans, FontWeight.Medium),
        Font(R.font.plus_jakarta_sans, FontWeight.SemiBold),
        Font(R.font.plus_jakarta_sans, FontWeight.Bold),
    )

    val Quicksand = FontFamily(
        Font(R.font.quicksand, FontWeight.Normal),
        Font(R.font.quicksand, FontWeight.Medium),
        Font(R.font.quicksand, FontWeight.SemiBold),
        Font(R.font.quicksand, FontWeight.Bold),
    )
}

enum class AppFontStyle(
    val id: String,
    val label: String,
    val displayFamily: FontFamily,
    val bodyFamily: FontFamily,
) {
    SERIF_ELEGANT("serif_elegant", "Cormorant", AppFontFamilies.Cormorant, AppFontFamilies.PlusJakarta),
    SERIF_CLASSIC("serif_classic", "Playfair", AppFontFamilies.Playfair, AppFontFamilies.PlusJakarta),
    SANS_WARM("sans_warm", "Jakarta", AppFontFamilies.PlusJakarta, AppFontFamilies.PlusJakarta),
    ROUNDED_SOFT("rounded_soft", "Quicksand", AppFontFamilies.Quicksand, AppFontFamilies.Quicksand);

    companion object {
        fun fromId(id: String): AppFontStyle = entries.firstOrNull { it.id == id } ?: SERIF_ELEGANT
    }
}

fun buildAppTypography(fontStyle: AppFontStyle): Typography {
    val display = fontStyle.displayFamily
    val body = fontStyle.bodyFamily
    return Typography(
        displayLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 52.sp,
            lineHeight = 56.sp,
            letterSpacing = (-0.5).sp,
        ),
        displayMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 38.sp,
            lineHeight = 42.sp,
            letterSpacing = 0.sp,
        ),
        headlineLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 30.sp,
            lineHeight = 36.sp,
            letterSpacing = 0.2.sp,
        ),
        headlineMedium = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.Medium,
            fontSize = 24.sp,
            lineHeight = 30.sp,
            letterSpacing = 0.15.sp,
        ),
        titleLarge = TextStyle(
            fontFamily = display,
            fontWeight = FontWeight.SemiBold,
            fontSize = 22.sp,
            lineHeight = 28.sp,
        ),
        titleMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 16.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp,
        ),
        titleSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 14.sp,
            lineHeight = 20.sp,
        ),
        bodyLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 15.sp,
            lineHeight = 22.sp,
            letterSpacing = 0.1.sp,
        ),
        bodyMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 13.sp,
            lineHeight = 19.sp,
            letterSpacing = 0.15.sp,
        ),
        bodySmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Normal,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.2.sp,
        ),
        labelLarge = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.SemiBold,
            fontSize = 14.sp,
            lineHeight = 20.sp,
            letterSpacing = 0.2.sp,
        ),
        labelMedium = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 12.sp,
            lineHeight = 16.sp,
            letterSpacing = 0.4.sp,
        ),
        labelSmall = TextStyle(
            fontFamily = body,
            fontWeight = FontWeight.Medium,
            fontSize = 11.sp,
            lineHeight = 14.sp,
            letterSpacing = 0.5.sp,
        ),
    )
}

val Typography: Typography by lazy { buildAppTypography(AppFontStyle.SERIF_ELEGANT) }
