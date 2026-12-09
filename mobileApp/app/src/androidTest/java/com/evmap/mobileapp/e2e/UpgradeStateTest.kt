package com.evmap.mobileapp.e2e

import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.evmap.mobileapp.BuildConfig
import com.evmap.mobileapp.core.data.dto.AuthResponse
import com.evmap.mobileapp.core.data.session.TokenStore
import com.evmap.mobileapp.feature.events.data.EventDraftStore
import com.evmap.mobileapp.feature.events.ui.EventFormState
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.MediaType.Companion.toMediaType
import okhttp3.OkHttpClient
import okhttp3.Request
import okhttp3.RequestBody.Companion.toRequestBody
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Test
import org.junit.runner.RunWith

/**
 * Przygotowuje sesję i szkic w pakiecie bazowym, a następnie sprawdza ich zachowanie po podpisanej aktualizacji.
 */
@RunWith(AndroidJUnit4::class)
class UpgradeStateTest {
    /** Sprawdza zachowanie szyfrowanej sesji i szkicu po aktualizacji pakietu podpisanego tym samym kluczem. */
    @Test fun sessionAndDraftSurviveSignedPackageUpdate() {
        val args = InstrumentationRegistry.getArguments()
        val step = args.getString("upgradeStep")
        assumeTrue("This two-phase test is opt-in", step in listOf("prepare", "verify"))
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val tokens = TokenStore(context)
        val drafts = EventDraftStore(context, tokens, Moshi.Builder().add(KotlinJsonAdapterFactory()).build())
        val userId = requireNotNull(args.getString("expectedUserId")).toLong()
        if (step == "prepare") {
            assertTrue(BuildConfig.BASE_URL.startsWith("http://10.0.2.2:"))
            val payload = JSONObject().put("usernameOrEmail", args.getString("fixtureUsername"))
                .put("password", args.getString("fixturePassword")).toString()
            val request = Request.Builder().url(BuildConfig.BASE_URL + "api/auth/login")
                .post(payload.toRequestBody("application/json".toMediaType())).build()
            val auth = OkHttpClient().newCall(request).execute().use {
                assertEquals(200, it.code); JSONObject(it.body!!.string())
            }
            tokens.save(AuthResponse(auth.getString("accessToken"), auth.getString("refreshToken"),
                auth.getString("tokenType"), auth.getLong("expiresInSeconds"), auth.getLong("userId"), auth.getString("username")))
            drafts.write(userId, null, EventFormState(editing = false, title = "Signed update draft", description = "Must survive update"))
        }
        assertEquals(userId, tokens.session()!!.userId)
        assertTrue(tokens.session()!!.accessToken.isNotBlank())
        assertTrue(tokens.session()!!.refreshToken.isNotBlank())
        assertEquals("Signed update draft", drafts.read(userId, null)!!.getString("title"))
        assertEquals("Must survive update", drafts.read(userId, null)!!.getString("description"))
        assertEquals(args.getString("expectedVersion")!!.toInt(), context.packageManager.getPackageInfo(context.packageName, 0).versionCode)
    }
}
