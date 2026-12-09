package com.evmap.serverapp.features.auth

import com.evmap.serverapp.features.auth.application.AuthAttemptLimiter
import com.fasterxml.jackson.databind.ObjectMapper
import org.jooq.DSLContext
import org.junit.jupiter.api.Assertions.*
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.context.SpringBootTest
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.context.annotation.Import
import org.springframework.security.crypto.password.PasswordEncoder
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource
import java.net.URI
import java.net.http.HttpClient
import java.net.http.HttpRequest
import java.net.http.HttpResponse
import java.time.Instant
import java.util.UUID
import java.util.concurrent.CompletableFuture
import java.util.concurrent.TimeUnit

/** Sprawdza liczniki logowania i rejestracji na rzeczywistej bazie PostgreSQL. */
@EnabledIfEnvironmentVariable(named = "EVMAP_TEST_DB_URL", matches = ".+")
@SpringBootTest(webEnvironment = SpringBootTest.WebEnvironment.RANDOM_PORT)
@Import(PasswordResetIntegrationTest.TimeConfig::class)
class AuthRateLimitIntegrationTest {
    @LocalServerPort private var port = 0
    @Autowired private lateinit var db: DSLContext
    @Autowired private lateinit var clock: PasswordResetIntegrationTest.TestClock
    @Autowired private lateinit var limiter: AuthAttemptLimiter
    @Autowired private lateinit var passwords: PasswordEncoder
    @Autowired private lateinit var json: ObjectMapper
    private val http = HttpClient.newHttpClient()

    /** Przechowuje deklaracje powiązane z typem [AuthRateLimitIntegrationTest]. */
    companion object {
        /** Rejestruje właściwości połączenia z odizolowaną bazą testową. */
        @JvmStatic @DynamicPropertySource
        fun database(registry: DynamicPropertyRegistry) {
            PasswordResetIntegrationTest.database(registry)
            registry.add("app.security.auth-limits.login-ip-limit") { 4 }
            registry.add("app.security.auth-limits.login-account-limit") { 2 }
            registry.add("app.security.auth-limits.registration-ip-limit") { 2 }
            registry.add("app.security.auth-limits.login-window-seconds") { 60 }
            registry.add("app.security.auth-limits.registration-window-seconds") { 60 }
        }
    }

    /** Kończy odzyskiwanie hasła po sprawdzeniu uprawnienia do jego zmiany. */
    @BeforeEach fun reset() {
        clock.now = Instant.parse("2026-01-01T00:00:00Z")
        db.execute("TRUNCATE auth_rate_limit")
    }

    /** Sprawdza trwałość licznika mimo odrzuconych transakcji logowania i odblokowanie po wygaśnięciu okna. */
    @Test fun `failed login transactions keep counters and expiry releases the limit`() {
        repeat(2) { assertEquals(401, login("unknown-fixture").statusCode()) }
        val limited = login("unknown-fixture")
        assertEquals(429, limited.statusCode())
        assertEquals("60", limited.headers().firstValue("Retry-After").orElseThrow())
        assertEquals("AUTH_RATE_LIMITED", json.readTree(limited.body())["code"].asText())
        assertEquals(3, db.fetchOne("SELECT attempts FROM auth_rate_limit WHERE scope='login-account'")!!.get(0, Int::class.java))
        clock.advance(61)
        assertEquals(401, login("unknown-fixture").statusCode())
        limiter.cleanup()
        assertEquals(2, db.fetchOne("SELECT COUNT(*) FROM auth_rate_limit")!!.get(0, Int::class.java))
    }

    /** Sprawdza wspólny limit dla nazwy, adresu e-mail i wariantów wielkości liter tego samego konta. */
    @Test fun `username email and case variants share one account limit`() {
        val name = UUID.randomUUID().toString().take(15)
        val email = "$name@example.invalid"
        db.execute("""INSERT INTO app_user(name,email,username,password_hash,page_description)
            VALUES ('Fixture', ?, ?, ?, '')""", email, name, passwords.encode("fixture password"))
        assertEquals(401, login(name).statusCode())
        assertEquals(401, login(email).statusCode())
        assertEquals(429, login(name.uppercase()).statusCode())
    }

    /** Sprawdza atomowy limit IP przy równoległych żądaniach z różnymi nagłówkami adresu. */
    @Test fun `parallel requests cannot bypass IP quota or spoof the client IP header`() {
        val responses = (1..8).map { number -> CompletableFuture.supplyAsync { login("unknown-$number").statusCode() } }
            .map { it.get(20, TimeUnit.SECONDS) }
        assertEquals(4, responses.count { it == 401 })
        assertEquals(4, responses.count { it == 429 })
    }

    /** Sprawdza zużycie wspólnego limitu przez obie trasy rejestracji przed odczytem treści. */
    @Test fun `both registration routes consume the same IP quota before parsing payloads`() {
        assertEquals(400, post("/api/users", emptyMap<String, Any>()).statusCode())
        assertEquals(400, post("/api/auth/register", emptyMap<String, Any>()).statusCode())
        for (path in listOf("/api/users", "/api/auth/register")) assertEquals(429, post(path, emptyMap<String, Any>()).statusCode())
    }

    /** Uwierzytelnia dane logowania i pobiera dane sesji. */
    private fun login(identifier: String) = post("/api/auth/login", mapOf("usernameOrEmail" to identifier, "password" to "wrong fixture password"))
    /** Wykonuje żądanie POST do testowego API z przygotowanymi danymi. */
    private fun post(path: String, payload: Any): HttpResponse<String> = http.send(
        HttpRequest.newBuilder(URI("http://127.0.0.1:$port$path"))
            .header("Content-Type", "application/json")
            .header("X-Forwarded-For", UUID.randomUUID().toString())
            .POST(HttpRequest.BodyPublishers.ofString(json.writeValueAsString(payload))).build(),
        HttpResponse.BodyHandlers.ofString(),
    )
}
