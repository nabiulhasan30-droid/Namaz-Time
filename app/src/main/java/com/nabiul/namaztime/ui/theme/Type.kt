package com.nabiul.namaztime.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.sp
import com.nabiul.namaztime.R

// 1. Modern Geometric Bengali Font (Prayer times, dates, UI)
val BengaliModernFont = FontFamily(
    Font(R.font.hind_siliguri_regular, FontWeight.Normal),
    Font(R.font.hind_siliguri_regular, FontWeight.Medium),
    Font(R.font.hind_siliguri_semibold, FontWeight.SemiBold),
    Font(R.font.hind_siliguri_bold, FontWeight.Bold),
    Font(R.font.hind_siliguri_bold, FontWeight.ExtraBold)
)

// 2. Stylish Artistic Display Bengali Font (Pill banners, headings, spotlight titles)
val BengaliDisplayFont = FontFamily(
    Font(R.font.atma_semibold, FontWeight.Normal),
    Font(R.font.atma_semibold, FontWeight.Medium),
    Font(R.font.atma_semibold, FontWeight.SemiBold),
    Font(R.font.atma_bold, FontWeight.Bold),
    Font(R.font.atma_bold, FontWeight.ExtraBold)
)

// 3. Calligraphic Cursive Bengali Font (Decorative quotes & publication headers)
val BengaliCalligraphyFont = FontFamily(
    Font(R.font.galada_regular, FontWeight.Normal),
    Font(R.font.galada_regular, FontWeight.Medium),
    Font(R.font.galada_regular, FontWeight.SemiBold),
    Font(R.font.galada_regular, FontWeight.Bold),
    Font(R.font.galada_regular, FontWeight.ExtraBold)
)

// 4. Editorial Reader Bengali Font (Blog topics, articles, About App)
val BengaliReaderFont = FontFamily(
    Font(R.font.mina_regular, FontWeight.Normal),
    Font(R.font.mina_regular, FontWeight.Medium),
    Font(R.font.mina_bold, FontWeight.SemiBold),
    Font(R.font.mina_bold, FontWeight.Bold),
    Font(R.font.mina_bold, FontWeight.ExtraBold)
)

val Typography = Typography(
    headlineLarge = TextStyle(
        fontFamily = BengaliDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 32.sp,
        lineHeight = 40.sp,
        letterSpacing = 0.sp
    ),
    headlineMedium = TextStyle(
        fontFamily = BengaliDisplayFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 24.sp,
        lineHeight = 32.sp
    ),
    titleLarge = TextStyle(
        fontFamily = BengaliDisplayFont,
        fontWeight = FontWeight.Bold,
        fontSize = 20.sp,
        lineHeight = 28.sp
    ),
    titleMedium = TextStyle(
        fontFamily = BengaliModernFont,
        fontWeight = FontWeight.SemiBold,
        fontSize = 16.sp,
        lineHeight = 24.sp
    ),
    bodyLarge = TextStyle(
        fontFamily = BengaliReaderFont,
        fontWeight = FontWeight.Normal,
        fontSize = 16.sp,
        lineHeight = 25.sp
    ),
    bodyMedium = TextStyle(
        fontFamily = BengaliModernFont,
        fontWeight = FontWeight.Normal,
        fontSize = 14.sp,
        lineHeight = 21.sp
    ),
    labelSmall = TextStyle(
        fontFamily = BengaliModernFont,
        fontWeight = FontWeight.Medium,
        fontSize = 11.sp,
        lineHeight = 16.sp
    )
)
