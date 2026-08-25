package com.jibin.stockmate.domain.model

// Computed server-side, never persisted (§7.3 of docs/PROJECT_ARCHITECTURE.md) — this is purely
// the client-side mirror of the same three states the backend returns on every ProductResponse.
enum class ProductStatus { IN_STOCK, LOW_STOCK, OUT_OF_STOCK }
