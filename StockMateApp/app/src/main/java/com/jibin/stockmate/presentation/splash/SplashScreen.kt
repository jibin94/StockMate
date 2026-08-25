package com.jibin.stockmate.presentation.splash

import androidx.compose.animation.core.Animatable
import androidx.compose.animation.core.CubicBezierEasing
import androidx.compose.animation.core.tween
import androidx.compose.foundation.Image
import androidx.compose.foundation.background
import androidx.compose.foundation.layout.Box
import androidx.compose.foundation.layout.Column
import androidx.compose.foundation.layout.Spacer
import androidx.compose.foundation.layout.fillMaxSize
import androidx.compose.foundation.layout.fillMaxWidth
import androidx.compose.foundation.layout.height
import androidx.compose.foundation.layout.offset
import androidx.compose.foundation.layout.padding
import androidx.compose.foundation.layout.size
import androidx.compose.foundation.layout.width
import androidx.compose.foundation.shape.CircleShape
import androidx.compose.foundation.shape.RoundedCornerShape
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.remember
import androidx.compose.ui.Alignment
import androidx.compose.ui.Modifier
import androidx.compose.ui.draw.clip
import androidx.compose.ui.draw.scale
import androidx.compose.ui.draw.shadow
import androidx.compose.ui.graphics.Color
import androidx.compose.ui.res.painterResource
import androidx.compose.ui.text.TextStyle
import androidx.compose.ui.text.font.FontWeight
import androidx.compose.ui.unit.dp
import androidx.compose.ui.unit.em
import androidx.compose.ui.unit.sp
import com.jibin.stockmate.R
import com.jibin.stockmate.ui.theme.AccentBlue
import com.jibin.stockmate.ui.theme.Manrope

// Matches the approved splash mockup pixel-for-pixel (proportions measured directly off the
// design image, badge sizing/shadow/animation taken from the icon spec's HTML/CSS). Shown for a
// minimum duration by StockMateApp regardless of how fast the persisted-session check resolves,
// so the brand moment isn't just a one-frame flash.
@Composable
fun SplashScreen() {
	// Mirrors the spec's "sm-pop .5s cubic-bezier(.2,.9,.25,1)" entrance animation on the icon badge.
	val badgeScale = remember { Animatable(0.6f) }
	LaunchedEffect(Unit) {
		badgeScale.animateTo(1f, animationSpec = tween(durationMillis = 500, easing = CubicBezierEasing(0.2f, 0.9f, 0.25f, 1f)))
	}

	Box(modifier = Modifier.fillMaxSize().background(AccentBlue)) {
		Box(
			modifier = Modifier
				.size(280.dp)
				.align(Alignment.TopEnd)
				.offset(x = 110.dp, y = (-150).dp)
				.clip(CircleShape)
				.background(Color.White.copy(alpha = 0.06f))
		)
		Box(
			modifier = Modifier
				.size(280.dp)
				.align(Alignment.BottomStart)
				.offset(x = (-110).dp, y = 150.dp)
				.clip(CircleShape)
				.background(Color.White.copy(alpha = 0.06f))
		)

		Column(
			modifier = Modifier.align(Alignment.Center),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Box(
				modifier = Modifier
					.size(96.dp)
					.scale(badgeScale.value)
					.shadow(
						elevation = 18.dp,
						shape = RoundedCornerShape(28.dp),
						ambientColor = Color.Black.copy(alpha = 0.22f),
						spotColor = Color.Black.copy(alpha = 0.22f)
					)
					.clip(RoundedCornerShape(28.dp))
					.background(Color.White),
				contentAlignment = Alignment.Center
			) {
				Image(
					painter = painterResource(R.drawable.ic_stockmate_mark),
					contentDescription = null,
					modifier = Modifier.size(48.dp)
				)
			}
			Spacer(modifier = Modifier.height(31.dp))
			Text(
				text = "StockMate",
				style = TextStyle(
					fontFamily = Manrope,
					fontWeight = FontWeight.ExtraBold,
					fontSize = 28.sp,
					color = Color.White
				)
			)
			Spacer(modifier = Modifier.height(11.dp))
			Text(
				text = "INVENTORY, SIMPLIFIED",
				style = TextStyle(
					fontFamily = Manrope,
					fontWeight = FontWeight.Bold,
					fontSize = 12.sp,
					letterSpacing = 0.15.em,
					color = Color.White.copy(alpha = 0.65f)
				)
			)
		}

		Column(
			modifier = Modifier.align(Alignment.BottomCenter).padding(bottom = 47.dp),
			horizontalAlignment = Alignment.CenterHorizontally
		) {
			Box(
				modifier = Modifier
					.width(148.dp)
					.height(3.dp)
					.clip(RoundedCornerShape(50))
					.background(Color.White.copy(alpha = 0.22f))
			) {
				Box(
					modifier = Modifier
						.fillMaxWidth(0.47f)
						.height(3.dp)
						.clip(RoundedCornerShape(50))
						.background(Color.White)
				)
			}
			Spacer(modifier = Modifier.height(22.dp))
			Text(
				text = "Sharma Stores · v0.9",
				style = TextStyle(
					fontFamily = Manrope,
					fontWeight = FontWeight.SemiBold,
					fontSize = 12.sp,
					color = Color.White.copy(alpha = 0.46f)
				)
			)
		}
	}
}
