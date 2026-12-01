package com.rodriguez.f5.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.rodriguez.f5.R

val Condensed = FontFamily(
    Font(R.font.barlow_condensed_semibold, FontWeight.SemiBold),
    Font(R.font.barlow_condensed_bold, FontWeight.Bold)
)

val Sans = FontFamily(
    Font(R.font.sora_regular, FontWeight.Normal),
    Font(R.font.sora_medium, FontWeight.Medium),
    Font(R.font.sora_bold, FontWeight.Bold)
)

internal val F5Typography = Typography(
    displayLarge = TextStyle(fontFamily = Condensed, fontSize = 40.sp, fontWeight = FontWeight.Bold),
    displayMedium = TextStyle(fontFamily = Condensed, fontSize = 52.sp, fontWeight = FontWeight.Bold),
    headlineLarge = TextStyle(fontFamily = Condensed, fontSize = 36.sp, fontWeight = FontWeight.Bold),
    headlineMedium = TextStyle(fontFamily = Condensed, fontSize = 32.sp, fontWeight = FontWeight.Bold),
    titleLarge = TextStyle(fontFamily = Condensed, fontSize = 22.sp, fontWeight = FontWeight.Bold),
    titleMedium = TextStyle(fontFamily = Sans, fontSize = 15.sp, fontWeight = FontWeight.Bold),
    bodyLarge = TextStyle(fontFamily = Sans, fontSize = 14.sp, fontWeight = FontWeight.Medium),
    bodyMedium = TextStyle(fontFamily = Sans, fontSize = 14.sp, fontWeight = FontWeight.Normal),
    labelLarge = TextStyle(fontFamily = Sans, fontSize = 13.sp, fontWeight = FontWeight.Bold),
    labelMedium = TextStyle(fontFamily = Sans, fontSize = 12.sp, fontWeight = FontWeight.Medium),
    labelSmall = TextStyle(fontFamily = Sans, fontSize = 12.sp, fontWeight = FontWeight.Bold)
)
