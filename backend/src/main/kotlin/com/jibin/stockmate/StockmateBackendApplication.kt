package com.jibin.stockmate

import com.jibin.stockmate.security.JwtProperties
import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.boot.runApplication

@SpringBootApplication
@EnableConfigurationProperties(JwtProperties::class)
class StockmateBackendApplication

fun main(args: Array<String>) {
	runApplication<StockmateBackendApplication>(*args)
}
