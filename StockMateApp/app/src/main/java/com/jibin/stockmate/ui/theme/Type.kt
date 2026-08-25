package com.jibin.stockmate.ui.theme

import androidx.compose.material3.Typography
import androidx.compose.ui.text.ExperimentalTextApi
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.Font
import androidx.compose.ui.text.font.FontFamily
import androidx.compose.ui.text.font.FontVariation
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.jibin.stockmate.R

// Manrope is a single variable-weight TTF (design uses weights 400/500/600/700/800 throughout,
// see StockMate.dc.html) — each entry below points at the same file with a different weight
// instance via FontVariation (API 26+; falls back to the font's default instance below that).
@OptIn(ExperimentalTextApi::class)
val Manrope = FontFamily(
	Font(R.font.manrope, FontWeight.Normal, variationSettings = FontVariation.Settings(FontVariation.weight(400))),
	Font(R.font.manrope, FontWeight.Medium, variationSettings = FontVariation.Settings(FontVariation.weight(500))),
	Font(R.font.manrope, FontWeight.SemiBold, variationSettings = FontVariation.Settings(FontVariation.weight(600))),
	Font(R.font.manrope, FontWeight.Bold, variationSettings = FontVariation.Settings(FontVariation.weight(700))),
	Font(R.font.manrope, FontWeight.ExtraBold, variationSettings = FontVariation.Settings(FontVariation.weight(800)))
)

// Sizes/weights/letter-spacing lifted from the design's type scale rather than Material defaults.
val Typography = Typography(
	headlineMedium = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
		fontSize = 30.sp, lineHeight = 33.sp, letterSpacing = (-0.03).em
	),
	headlineSmall = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
		fontSize = 24.sp, lineHeight = 26.sp, letterSpacing = (-0.02).em
	),
	titleLarge = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
		fontSize = 22.sp, lineHeight = 26.sp, letterSpacing = (-0.02).em
	),
	titleMedium = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.Bold,
		fontSize = 16.sp, lineHeight = 22.sp, letterSpacing = (-0.01).em
	),
	titleSmall = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.ExtraBold,
		fontSize = 15.sp, lineHeight = 20.sp, letterSpacing = (-0.01).em
	),
	bodyLarge = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.Medium,
		fontSize = 15.sp, lineHeight = 22.sp
	),
	bodyMedium = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.Medium,
		fontSize = 14.sp, lineHeight = 21.sp
	),
	bodySmall = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.Medium,
		fontSize = 13.sp, lineHeight = 19.sp
	),
	labelLarge = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.Bold,
		fontSize = 14.sp, lineHeight = 18.sp
	),
	labelMedium = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.SemiBold,
		fontSize = 12.sp, lineHeight = 16.sp
	),
	labelSmall = TextStyle(
		fontFamily = Manrope, fontWeight = FontWeight.Bold,
		fontSize = 11.sp, lineHeight = 15.sp
	)
)
