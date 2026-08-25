package com.jibin.stockmate.security

import org.springframework.boot.context.properties.ConfigurationProperties

@ConfigurationProperties(prefix = "stockmate.jwt")
data class JwtProperties(
	val secret: String,
	val expirationSeconds: Long
)
