package com.evmap.serverapp

import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import com.evmap.serverapp.features.auth.PasswordResetIntegrationTest
import org.junit.jupiter.api.condition.EnabledIfEnvironmentVariable
import org.springframework.test.context.DynamicPropertyRegistry
import org.springframework.test.context.DynamicPropertySource

/** Grupuje scenariusze testowe dotyczące aplikacji. */
@SpringBootTest
@EnabledIfEnvironmentVariable(named = "EVMAP_TEST_DB_URL", matches = ".+")
class ServerAppApplicationTests {
    /** Przechowuje deklaracje powiązane z typem [ServerAppApplicationTests]. */
    companion object {
        /** Rejestruje właściwości połączenia z odizolowaną bazą testową. */
        @JvmStatic @DynamicPropertySource
        fun database(properties: DynamicPropertyRegistry) = PasswordResetIntegrationTest.database(properties)
    }

    /** Sprawdza poprawne utworzenie kontekstu aplikacji Spring. */
    @Test
    fun contextLoads() {
    }

}
