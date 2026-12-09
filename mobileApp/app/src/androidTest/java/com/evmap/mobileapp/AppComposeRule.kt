package com.evmap.mobileapp

import androidx.compose.ui.test.ExperimentalTestApi
import androidx.compose.ui.test.junit4.ComposeTestRule
import androidx.compose.ui.test.junit4.createEmptyComposeRule
import androidx.test.platform.app.InstrumentationRegistry
import kotlinx.coroutines.test.StandardTestDispatcher
import org.junit.runner.Description
import org.junit.runners.model.Statement

/** Tworzy regułę Compose z kolejką zadań i porządkuje efekty cyklu życia na wątku głównym. */
// Queue recompositions instead of resuming Navigation inline on an HTTP/IO callback thread.
@OptIn(ExperimentalTestApi::class)
fun appComposeRule(): ComposeTestRule {
    val dispatcher = StandardTestDispatcher()
    val rule = createEmptyComposeRule(effectContext = dispatcher)
    return object : ComposeTestRule by rule {
        /** Opakowuje wykonanie metody testowej regułą zarządzającą środowiskiem Compose. */
        override fun apply(base: Statement, description: Description): Statement = rule.apply(object : Statement() {
            /** Wykonuje scenariusz testowy i kończy zaplanowane efekty cyklu życia. */
            override fun evaluate() {
                try {
                    base.evaluate()
                } finally {
                    // Compose 1.7 drains its scheduler off-main during rule teardown. Finish the
                    // ActivityScenario's cancelled Lifecycle effects on main before that cleanup.
                    InstrumentationRegistry.getInstrumentation().runOnMainSync { dispatcher.scheduler.runCurrent() }
                }
            }
        }, description)
    }
}
