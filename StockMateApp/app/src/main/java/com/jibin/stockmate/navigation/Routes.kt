package com.jibin.stockmate.navigation

sealed class Routes(val route: String) {
	data object Login : Routes("login")
	data object Products : Routes("products")

	data object ProductDetails : Routes("product_details/{productId}") {
		fun createRoute(productId: String) = "product_details/$productId"
	}

	data object ProductForm : Routes("product_form?productId={productId}") {
		fun createRoute(productId: String? = null) =
			if (productId != null) "product_form?productId=$productId" else "product_form"
	}

	data object Categories : Routes("categories")

	data object Stock : Routes("stock")

	data object Dashboard : Routes("dashboard")

	data object Profile : Routes("profile")

	data object Staff : Routes("staff")

	data object StaffForm : Routes("staff_form?staffId={staffId}") {
		fun createRoute(staffId: String? = null) =
			if (staffId != null) "staff_form?staffId=$staffId" else "staff_form"
	}

	// productId is optional — the design's Update screen always shows a product selector (§2.3),
	// preselected when reached from Product Details, but also reachable "cold" from the Dashboard's
	// "Stock in" quick action with nothing preselected.
	data object StockUpdate : Routes("stock_update/{type}?productId={productId}") {
		fun createRoute(type: String, productId: String? = null) =
			if (productId != null) "stock_update/$type?productId=$productId" else "stock_update/$type"
	}
}
