package com.movil.app_minerva.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp

/**
 * El diseño usa Plus Jakarta Sans (titulares/cuerpo) e Inter (etiquetas y códigos).
 * Se mapean a las familias del sistema; para usar las fuentes exactas, agrega los .ttf
 * en res/font y reemplaza estas dos referencias.
 */
val DisplayFont: FontFamily = FontFamily.SansSerif
val LabelFont: FontFamily = FontFamily.Default

val Typography = Typography(
    // headline-lg
    headlineLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 30.sp, lineHeight = 38.sp),
    // headline-lg-mobile
    headlineMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.ExtraBold, fontSize = 24.sp, lineHeight = 32.sp),
    // headline-md
    headlineSmall = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    titleLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 20.sp, lineHeight = 28.sp),
    // headline-sm
    titleMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Bold, fontSize = 16.sp, lineHeight = 24.sp),
    titleSmall = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 20.sp),
    bodyLarge = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Normal, fontSize = 16.sp, lineHeight = 24.sp),
    bodyMedium = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Normal, fontSize = 14.sp, lineHeight = 20.sp),
    bodySmall = TextStyle(fontFamily = DisplayFont, fontWeight = FontWeight.Normal, fontSize = 12.sp, lineHeight = 16.sp),
    // label-md
    labelLarge = TextStyle(fontFamily = LabelFont, fontWeight = FontWeight.SemiBold, fontSize = 14.sp, lineHeight = 18.sp),
    labelMedium = TextStyle(fontFamily = LabelFont, fontWeight = FontWeight.SemiBold, fontSize = 13.sp, lineHeight = 16.sp),
    // label-sm
    labelSmall = TextStyle(fontFamily = LabelFont, fontWeight = FontWeight.SemiBold, fontSize = 11.sp, lineHeight = 14.sp, letterSpacing = 0.04.em)
)

/** label-code: códigos de guía / tracking (MVS-XXXX), mayúsculas y espaciado amplio, cifras tabulares. */
val CodeTextStyle = TextStyle(
    fontFamily = LabelFont,
    fontWeight = FontWeight.Bold,
    fontSize = 14.sp,
    lineHeight = 18.sp,
    letterSpacing = 0.08.em,
    fontFeatureSettings = "tnum"
)

/** currency-md: montos en soles con cifras tabulares. */
val CurrencyTextStyle = TextStyle(
    fontFamily = LabelFont,
    fontWeight = FontWeight.Bold,
    fontSize = 18.sp,
    lineHeight = 22.sp,
    fontFeatureSettings = "tnum"
)

/** Etiquetas de sección en mayúsculas ("ORIGEN", "CÓDIGO DE ATENCIÓN RÁPIDA"). */
val OverlineTextStyle = TextStyle(
    fontFamily = LabelFont,
    fontWeight = FontWeight.SemiBold,
    fontSize = 11.sp,
    lineHeight = 14.sp,
    letterSpacing = 0.08.em
)
