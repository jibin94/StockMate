package com.jibin.stockmate.navigation

import androidx.compose.foundation.layout.padding
import androidx.compose.material.icons.Icons
import androidx.compose.material.icons.filled.Home
import androidx.compose.material.icons.filled.Inventory2
import androidx.compose.material.icons.filled.People
import androidx.compose.material.icons.filled.Person
import androidx.compose.material.icons.filled.SwapVert
import androidx.compose.material3.Icon
import androidx.compose.material3.NavigationBar
import androidx.compose.material3.NavigationBarItem
import androidx.compose.material3.NavigationBarItemDefaults
import androidx.compose.material3.Scaffold
import androidx.compose.material3.Text
import androidx.compose.runtime.Composable
import androidx.compose.runtime.getValue
import androidx.navigation.NavGraph.Companion.findStartDestination
import androidx.navigation.NavHostController
import androidx.navigation.NavType
import androidx.navigation.compose.NavHost
import androidx.navigation.compose.composable
import androidx.navigation.compose.currentBackStackEntryAsState
import androidx.navigation.navArgument
import com.jibin.stockmate.domain.model.UserRole
import com.jibin.stockmate.presentation.categories.CategoriesScreen
import com.jibin.stockmate.presentation.dashboard.DashboardScreen
import com.jibin.stockmate.presentation.login.LoginScreen
import com.jibin.stockmate.presentation.product_details.ProductDetailsScreen
import com.jibin.stockmate.presentation.product_form.ProductFormScreen
import com.jibin.stockmate.presentation.products.ProductsScreen
import com.jibin.stockmate.presentation.profile.ProfileScreen
import com.jibin.stockmate.presentation.staff.StaffFormScreen
import com.jibin.stockmate.presentation.staff.StaffListScreen
import com.jibin.stockmate.presentation.stock.StockScreen
import com.jibin.stockmate.presentation.stock_update.StockUpdateScreen
import com.jibin.stockmate.ui.theme.AccentBlue
import com.jibin.stockmate.ui.theme.AccentBlueContainer

// Bottom nav is persistent on exactly these screens; everything else (details/form/update/
// categories/staff form) is a pushed screen with its own back-button top bar — mirrors the
// design's "bottom nav present only on: dashboard, products, stock, profile" (§2.2 of the
// architecture doc), extended with a Staff tab for ADMIN only (docs/ROLE_MANAGEMENT_ANALYSIS.md).
private val bottomNavRoutes =
	setOf(Routes.Dashboard.route, Routes.Products.route, Routes.Stock.route, Routes.Staff.route, Routes.Profile.route)

@Composable
fun StockMateNavHost(navController: NavHostController, startDestination: String, currentRole: UserRole?) {
	val backStackEntry by navController.currentBackStackEntryAsState()
	val currentRoute = backStackEntry?.destination?.route

	Scaffold(
		bottomBar = {
			if (currentRoute in bottomNavRoutes) {
				StockMateBottomNav(navController = navController, currentRoute = currentRoute, isAdmin = currentRole == UserRole.ADMIN)
			}
		}
	) { innerPadding ->
		NavHost(
			navController = navController,
			startDestination = startDestination,
			modifier = androidx.compose.ui.Modifier.padding(bottom = innerPadding.calculateBottomPadding())
		) {
			composable(Routes.Login.route) {
				LoginScreen(
					onLoginSuccess = {
						navController.navigate(Routes.Dashboard.route) {
							popUpTo(Routes.Login.route) { inclusive = true }
						}
					}
				)
			}
			composable(Routes.Dashboard.route) {
				DashboardScreen(
					onOpenProfile = { navigateToTab(navController, Routes.Profile.route) },
					onOpenProduct = { productId -> navController.navigate(Routes.ProductDetails.createRoute(productId)) },
					onViewStock = { navigateToTab(navController, Routes.Stock.route) },
					onQuickStockIn = { navController.navigate(Routes.StockUpdate.createRoute("STOCK_IN")) },
					onAddProduct = { navController.navigate(Routes.ProductForm.createRoute()) }
				)
			}
			composable(Routes.Products.route) {
				ProductsScreen(
					onOpenProduct = { productId -> navController.navigate(Routes.ProductDetails.createRoute(productId)) },
					onAddProduct = { navController.navigate(Routes.ProductForm.createRoute()) },
					onOpenCategories = { navController.navigate(Routes.Categories.route) }
				)
			}
			composable(Routes.Categories.route) {
				CategoriesScreen(onBack = { navController.popBackStack() })
			}
			composable(
				route = Routes.ProductDetails.route,
				arguments = listOf(navArgument("productId") { type = NavType.StringType })
			) {
				ProductDetailsScreen(
					onBack = { navController.popBackStack() },
					onEdit = { productId -> navController.navigate(Routes.ProductForm.createRoute(productId)) },
					onDeleted = { navController.popBackStack() },
					onAddStock = { productId -> navController.navigate(Routes.StockUpdate.createRoute("STOCK_IN", productId)) },
					onRemoveStock = { productId -> navController.navigate(Routes.StockUpdate.createRoute("STOCK_OUT", productId)) }
				)
			}
			composable(
				route = Routes.ProductForm.route,
				arguments = listOf(
					navArgument("productId") {
						type = NavType.StringType
						nullable = true
						defaultValue = null
					}
				)
			) {
				ProductFormScreen(
					onBack = { navController.popBackStack() },
					onSaved = { navController.popBackStack() }
				)
			}
			composable(
				route = Routes.StockUpdate.route,
				arguments = listOf(
					navArgument("type") { type = NavType.StringType },
					navArgument("productId") {
						type = NavType.StringType
						nullable = true
						defaultValue = null
					}
				)
			) {
				StockUpdateScreen(
					onBack = { navController.popBackStack() },
					onSaved = { navController.popBackStack() }
				)
			}
			composable(Routes.Stock.route) {
				StockScreen(
					onQuickStockIn = { navController.navigate(Routes.StockUpdate.createRoute("STOCK_IN")) },
					onQuickStockOut = { navController.navigate(Routes.StockUpdate.createRoute("STOCK_OUT")) }
				)
			}
			composable(Routes.Profile.route) {
				ProfileScreen(
					onLoggedOut = {
						navController.navigate(Routes.Login.route) {
							popUpTo(0)
						}
					}
				)
			}
			composable(Routes.Staff.route) {
				StaffListScreen(
					onAddStaff = { navController.navigate(Routes.StaffForm.createRoute()) },
					onOpenStaff = { staffId -> navController.navigate(Routes.StaffForm.createRoute(staffId)) }
				)
			}
			composable(
				route = Routes.StaffForm.route,
				arguments = listOf(
					navArgument("staffId") {
						type = NavType.StringType
						nullable = true
						defaultValue = null
					}
				)
			) {
				StaffFormScreen(
					onBack = { navController.popBackStack() },
					onSaved = { navController.popBackStack() }
				)
			}
		}
	}
}

@Composable
private fun StockMateBottomNav(navController: NavHostController, currentRoute: String?, isAdmin: Boolean) {
	// Brand blue instead of Material3's default grey selected pill, to match the design.
	val itemColors = NavigationBarItemDefaults.colors(
		selectedIconColor = AccentBlue,
		selectedTextColor = AccentBlue,
		indicatorColor = AccentBlueContainer
	)
	NavigationBar {
		NavigationBarItem(
			selected = currentRoute == Routes.Dashboard.route,
			onClick = { navigateToTab(navController, Routes.Dashboard.route) },
			icon = { Icon(Icons.Filled.Home, contentDescription = null) },
			label = { Text("Home") },
			colors = itemColors
		)
		NavigationBarItem(
			selected = currentRoute == Routes.Products.route,
			onClick = { navigateToTab(navController, Routes.Products.route) },
			icon = { Icon(Icons.Filled.Inventory2, contentDescription = null) },
			label = { Text("Products") },
			colors = itemColors
		)
		NavigationBarItem(
			selected = currentRoute == Routes.Stock.route,
			onClick = { navigateToTab(navController, Routes.Stock.route) },
			icon = { Icon(Icons.Filled.SwapVert, contentDescription = null) },
			label = { Text("Stock") },
			colors = itemColors
		)
		// Admin-only tab — a STAFF-role session never sees Staff management (docs/
		// ROLE_MANAGEMENT_ANALYSIS.md §7). This is UX only; the backend enforces it independently.
		if (isAdmin) {
			NavigationBarItem(
				selected = currentRoute == Routes.Staff.route,
				onClick = { navigateToTab(navController, Routes.Staff.route) },
				icon = { Icon(Icons.Filled.People, contentDescription = null) },
				label = { Text("Staff") },
				colors = itemColors
			)
		}
		NavigationBarItem(
			selected = currentRoute == Routes.Profile.route,
			onClick = { navigateToTab(navController, Routes.Profile.route) },
			icon = { Icon(Icons.Filled.Person, contentDescription = null) },
			label = { Text("Profile") },
			colors = itemColors
		)
	}
}

private fun navigateToTab(navController: NavHostController, route: String) {
	navController.navigate(route) {
		popUpTo(navController.graph.findStartDestination().id) { saveState = true }
		launchSingleTop = true
		restoreState = true
	}
}
