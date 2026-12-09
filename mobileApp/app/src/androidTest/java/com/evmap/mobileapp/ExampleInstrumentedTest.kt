package com.evmap.mobileapp

import androidx.test.platform.app.InstrumentationRegistry
import androidx.test.ext.junit.runners.AndroidJUnit4

import org.junit.Test
import org.junit.runner.RunWith

import org.junit.Assert.*

/** Przykładowy test instrumentacyjny sprawdzający kontekst pakietu aplikacji. */
@RunWith(AndroidJUnit4::class)
class ExampleInstrumentedTest {
    /** Sprawdza identyfikator pakietu w kontekście aplikacji uruchomionej w teście Androida. */
    @Test
    fun useAppContext() {
        // Context of the app under test.
        val appContext = InstrumentationRegistry.getInstrumentation().targetContext
        assertEquals("com.evmap.mobileapp", appContext.packageName)
    }
}