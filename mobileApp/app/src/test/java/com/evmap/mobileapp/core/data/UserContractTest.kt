package com.evmap.mobileapp.core.data

import com.evmap.mobileapp.core.data.dto.PublicUserDto
import com.evmap.mobileapp.core.data.dto.UserDto
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import org.junit.Assert.*
import org.junit.Test

/** Sprawdza kontrakt JSON własnego i publicznego profilu po stronie Androida. */
class UserContractTest {
    private val moshi = Moshi.Builder().add(KotlinJsonAdapterFactory()).build()
    private val publicJson = """{"id":1,"name":"Test","surname":null,"username":"fixture",
        "pageDescription":"Bio","path":null,"followersCount":2,"followingCount":3} """

    /** Sprawdza odczyt publicznego profilu bez pól prywatnych i ignorowanie starszych dodatkowych pól. */
    @Test fun publicProfileParsesWithoutPrivateFieldsAndIgnoresLegacyExtras() {
        val adapter = moshi.adapter(PublicUserDto::class.java)
        val profile = adapter.fromJson(publicJson)!!
        val legacy = publicJson.trim().dropLast(1) + ",\"email\":\"private@example.invalid\",\"phone\":null,\"birthdate\":null}"
        assertEquals(profile, adapter.fromJson(legacy))
        assertFalse(adapter.toJson(profile).contains("email"))
        assertFalse(adapter.toJson(profile).contains("phone"))
    }

    /** Sprawdza zachowanie prywatnych pól edytowalnych we własnym profilu. */
    @Test fun ownProfileRetainsEditablePrivateFields() {
        val own = publicJson.trim().dropLast(1) + ",\"email\":\"private@example.invalid\",\"phone\":null,\"birthdate\":null}"
        assertEquals("private@example.invalid", moshi.adapter(UserDto::class.java).fromJson(own)!!.email)
    }
}
