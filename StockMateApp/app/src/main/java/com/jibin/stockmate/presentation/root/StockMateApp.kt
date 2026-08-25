package com.jibin.stockmate.presentation.root

import androidx.compose.runtime.Composable
import androidx.compose.runtime.LaunchedEffect
import androidx.compose.runtime.getValue
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.compose.runtime.setValue
import androidx.hilt.navigation.compose.hiltViewModel
import androidx.lifecycle.compose.collectAsStateWithLifecycle
import androidx.navigation.compose.rememberNavController
import com.jibin.stockmate.navigation.Routes
import com.jibin.stockmate.navigation.StockMateNavHost
import com.jibin.stockmate.presentation.splash.SplashScreen
import kotlinx.coroutines.delay

// Splash stays up for at least this long, regardless of how fast the persisted-session check
// resolves — otherwise on a warm DataStore it can resolve in a single frame and the brand splash
// never actually gets seen.
private const val MIN_SPLASH_DURATION_MS = 1200L

@Composable
fun StockMateApp(rootViewModel: RootViewModel = hiltViewModel()) {
	val isLoggedIn by rootViewModel.isLoggedIn.collectAsStateWithLifecycle()
	val role by rootViewModel.role.collectAsStateWithLifecycle()
	var minDurationElapsed by remember { mutableStateOf(false) }

	LaunchedEffect(Unit) {
		delay(MIN_SPLASH_DURATION_MS)
		minDurationElapsed = true
	}

	if (isLoggedIn == null || !minDurationElapsed) {
		SplashScreen()
	} else {
		val navController = rememberNavController()
		val startDestination = if (isLoggedIn == true) Routes.Dashboard.route else Routes.Login.route
		StockMateNavHost(navController = navController, startDestination = startDestination, currentRole = role)
	}
}
