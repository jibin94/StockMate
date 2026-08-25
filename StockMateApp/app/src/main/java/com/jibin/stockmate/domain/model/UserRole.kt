package com.jibin.stockmate.domain.model

// Drives isAdmin flags across the presentation layer (nav tabs, edit/delete visibility etc).
// Purely a UX convenience — the backend independently enforces role checks on every request.
enum class UserRole { ADMIN, STAFF }
