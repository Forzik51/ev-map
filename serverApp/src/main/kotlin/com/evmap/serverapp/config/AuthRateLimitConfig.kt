package com.evmap.serverapp.config

import com.evmap.serverapp.features.auth.application.AuthAttemptLimiter
import com.evmap.serverapp.features.auth.application.AuthRateLimited
import com.fasterxml.jackson.databind.ObjectMapper
import jakarta.servlet.FilterChain
import jakarta.servlet.http.HttpServletRequest
import jakarta.servlet.http.HttpServletResponse
import org.springframework.boot.context.properties.ConfigurationProperties
import org.springframework.boot.context.properties.EnableConfigurationProperties
import org.springframework.context.annotation.Bean
import org.springframework.context.annotation.Configuration
import org.springframework.web.filter.OncePerRequestFilter

/** Limity i długości stałych okien dla prób logowania według adresu IP i konta oraz rejestracji według IP. */
@ConfigurationProperties("app.security.auth-limits")
data class AuthRateLimitProperties(
    val loginIpLimit: Int = 60,
    val loginAccountLimit: Int = 10,
    val loginWindowSeconds: Long = 300,
    val registrationIpLimit: Int = 10,
    val registrationWindowSeconds: Long = 3600,
) {
    init {
        require(loginIpLimit in 1..1_000_000 && loginAccountLimit in 1..1_000_000 && registrationIpLimit in 1..1_000_000)
        require(loginWindowSeconds in 1..86400 && registrationWindowSeconds in 1..86400)
    }
}

/** Rejestruje filtr ograniczający żądania logowania i rejestracji przed odczytem ich treści. */
@Configuration(proxyBeanMethods = false)
@EnableConfigurationProperties(AuthRateLimitProperties::class)
class AuthRateLimitConfig {
    /** Tworzy filtr wspólnego limitu dla tras logowania i rejestracji. */
    @Bean
    fun authRateLimitFilter(limiter: AuthAttemptLimiter, json: ObjectMapper) = object : OncePerRequestFilter() {
        /**
         * Rozpoznaje trasy logowania i rejestracji, nalicza próbę według adresu IP i odsyła 429 przy wyczerpaniu
         * limitu.
         */
        override fun doFilterInternal(request: HttpServletRequest, response: HttpServletResponse, chain: FilterChain) {
            try {
                if (request.method == "POST") {
                    when (request.servletPath.removeSuffix("/")) {
                        "/api/auth/login" -> limiter.loginIp(request.remoteAddr)
                        "/api/auth/register", "/api/users" -> limiter.registrationIp(request.remoteAddr)
                    }
                }
            } catch (error: AuthRateLimited) {
                response.status = 429
                response.contentType = "application/json;charset=UTF-8"
                response.setHeader("Retry-After", error.retryAfterSeconds.toString())
                json.writeValue(response.writer, mapOf("code" to "AUTH_RATE_LIMITED", "message" to error.message,
                    "retryAfterSeconds" to error.retryAfterSeconds))
                return
            }
            chain.doFilter(request, response)
        }
    }
}
