package com.jibin.stockmate.presentation.common

import androidx.compose.ui.graphics.Color
import com.jibin.stockmate.domain.model.ProductStatus

// Palette lifted from the HTML prototype (StockMate.dc.html) so the Compose screens read as the
// same product, not a redesign. Shared across Products/ProductDetails rather than duplicated.
val StatusInStockFg = Color(0xFF0F6B45)
val StatusInStockBg = Color(0xFFE6F4EC)
val StatusLowFg = Color(0xFF7A5100)
val StatusLowBg = Color(0xFFFDF1DC)
val StatusOutFg = Color(0xFFA52F26)
val StatusOutBg = Color(0xFFFBE9E7)
val AccentFg = Color(0xFF2444B0)
val AccentBg = Color(0xFFDBE4FB)

data class StatusPalette(val fg: Color, val bg: Color, val label: String)

fun statusPaletteOf(status: ProductStatus): StatusPalette = when (status) {
	ProductStatus.IN_STOCK -> StatusPalette(StatusInStockFg, StatusInStockBg, "In stock")
	ProductStatus.LOW_STOCK -> StatusPalette(StatusLowFg, StatusLowBg, "Low stock")
	ProductStatus.OUT_OF_STOCK -> StatusPalette(StatusOutFg, StatusOutBg, "Out of stock")
}
