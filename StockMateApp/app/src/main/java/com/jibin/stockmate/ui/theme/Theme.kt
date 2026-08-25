package com.jibin.stockmate.ui.theme

import androidx.compose.foundation.isSystemInDarkTheme
import androidx.compose.material3.MaterialTheme
import androidx.compose.material3.darkColorScheme
import androidx.compose.material3.lightColorScheme
import androidx.compose.runtime.Composable
import androidx.compose.ui.graphics.Color

private val LightColorScheme = lightColorScheme(
	primary = AccentBlue,
	onPrimary = Surface,
	primaryContainer = AccentBlueContainer,
	onPrimaryContainer = AccentBlueHover,
	secondary = Muted,
	onSecondary = Surface,
	secondaryContainer = Line,
	onSecondaryContainer = Ink,
	background = ScreenBg,
	onBackground = Ink,
	surface = Surface,
	onSurface = Ink,
	surfaceVariant = FieldBg,
	onSurfaceVariant = Muted,
	outline = Line,
	error = RedStrong,
	onError = Surface,
	errorContainer = RedContainer,
	onErrorContainer = RedOnContainer
)

private val DarkColorScheme = darkColorScheme(
	primary = AccentBlueContainer,
	onPrimary = AccentBlueHover,
	primaryContainer = AccentBlueHover,
	onPrimaryContainer = AccentBlueContainer,
	secondary = Line,
	onSecondary = Ink,
	background = Ink,
	onBackground = Surface,
	surface = Color(0xFF1E2229),
	onSurface = Surface,
	surfaceVariant = Color(0xFF2A2F38),
	onSurfaceVariant = Line,
	outline = Muted,
	error = Red,
	onError = Surface,
	errorContainer = RedOnContainer,
	onErrorContainer = RedContainer
)

// Design (StockMate.dc.html) is light-only and brand-colored (blue #2b54d3) — dynamic color would
// silently replace that with the device wallpaper's Material You palette on API 31+, which is
// exactly why the app previously looked nothing like the prototype. Kept off deliberately.
@Composable
fun StockMateTheme(
	darkTheme: Boolean = isSystemInDarkTheme(),
	content: @Composable () -> Unit
) {
	val colorScheme = if (darkTheme) DarkColorScheme else LightColorScheme

	MaterialTheme(
		colorScheme = colorScheme,
		typography = Typography,
		content = content
	)
}
