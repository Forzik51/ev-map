package com.evmap.mobileapp.feature.profile

import androidx.compose.ui.test.onNodeWithTag
import androidx.compose.ui.test.onAllNodesWithTag
import androidx.compose.foundation.layout.Box
import androidx.compose.ui.Modifier
import androidx.compose.ui.platform.testTag
import android.app.Activity
import android.content.ContentValues
import android.content.Intent
import android.graphics.Bitmap
import android.net.Uri
import android.provider.MediaStore
import androidx.activity.compose.LocalActivityResultRegistryOwner
import androidx.activity.compose.setContent
import androidx.activity.result.ActivityResultRegistry
import androidx.activity.result.ActivityResultRegistryOwner
import androidx.activity.result.contract.ActivityResultContract
import androidx.compose.runtime.CompositionLocalProvider
import androidx.compose.ui.test.assertTextContains
import androidx.compose.ui.test.hasSetTextAction
import androidx.compose.ui.test.hasText
import androidx.compose.ui.test.isEnabled
import com.evmap.mobileapp.appComposeRule
import androidx.compose.ui.test.onAllNodesWithText
import androidx.compose.ui.test.onAllNodesWithContentDescription
import androidx.compose.ui.test.onNodeWithContentDescription
import androidx.compose.ui.test.onNodeWithText
import androidx.compose.ui.test.performClick
import androidx.compose.ui.test.performScrollTo
import androidx.compose.ui.test.performTextReplacement
import androidx.core.app.ActivityOptionsCompat
import androidx.core.view.WindowCompat
import androidx.core.view.WindowInsetsCompat
import androidx.navigation.compose.rememberNavController
import androidx.test.core.app.ActivityScenario
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import app.NavGraph
import com.evmap.mobileapp.BuildConfig
import com.evmap.mobileapp.app.MainActivity
import com.evmap.mobileapp.core.data.dto.AuthResponse
import com.evmap.mobileapp.testTokenStore
import okhttp3.HttpUrl.Companion.toHttpUrl
import org.json.JSONObject
import org.junit.Assert.assertEquals
import org.junit.Assert.assertTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.BufferedInputStream
import java.io.ByteArrayOutputStream
import java.io.Closeable
import java.io.DataInputStream
import java.net.InetAddress
import java.net.InetSocketAddress
import java.net.ProxySelector
import java.net.ServerSocket
import java.net.URI
import java.util.concurrent.atomic.AtomicInteger
import kotlin.concurrent.thread

/** Sprawdza zapis profilu, zdjęcia, obserwowanie i wylogowanie przez nawigację aplikacji. */
@RunWith(AndroidJUnit4::class)
class ProfileEditNavigationTest {
    @get:Rule val compose = appComposeRule()
    private var scenarioActivity: MainActivity? = null

    /** Sprawdza powrót do logowania mimo błędu serwera przy wylogowaniu. */
    @Test fun logoutLeavesTheProtectedGraphEvenWhenTheServerRejectsIt() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val store = testTokenStore(context)
        val previous = store.session()
        val proxy = listOf("http.proxyHost", "http.proxyPort").associateWith(System::getProperty)
        ProfileFixture(byteArrayOf()).use { fixture ->
            try {
                System.setProperty("http.proxyHost", "127.0.0.1")
                System.setProperty("http.proxyPort", fixture.port.toString())
                store.save(AuthResponse("logout-access", "logout-refresh", expiresInSeconds = 3600, userId = 1, username = "original"))
                ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                    compose.onNodeWithTag("nav_profile").performClick()
                    awaitDescription("Settings")
                    compose.onNodeWithContentDescription("Settings").performClick()
                    compose.onNodeWithText("Sign out").performClick()
                    awaitText("Welcome back")
                    assertEquals(null, store.session())
                    scenario.recreate()
                    awaitText("Welcome back")
                }
            } finally {
                proxy.forEach { (name, value) -> if (value == null) System.clearProperty(name) else System.setProperty(name, value) }
                if (previous == null) store.clear() else store.save(AuthResponse(
                    previous.accessToken, previous.refreshToken, previous.tokenType,
                    (previous.expiresAtMillis - System.currentTimeMillis()) / 1000, previous.userId, previous.username,
                ))
            }
        }
    }

    /** Sprawdza edycję, ponowienie samego zdjęcia oraz zachowanie stanu obserwowania po błędzie. */
    @Test fun editsProfileRetriesOnlyTheAvatarAndKeepsFollowStateAfterAnError() {
        val context = InstrumentationRegistry.getInstrumentation().targetContext
        val resolver = context.contentResolver
        val store = testTokenStore(context)
        val previousSession = store.session()
        val previousProxy = listOf("http.proxyHost", "http.proxyPort").associateWith(System::getProperty)
        val png = ByteArrayOutputStream().also { stream ->
            Bitmap.createBitmap(2, 2, Bitmap.Config.ARGB_8888).compress(Bitmap.CompressFormat.PNG, 100, stream)
        }.toByteArray()
        val images = MediaStore.Images.Media.getContentUri(MediaStore.VOLUME_EXTERNAL_PRIMARY)
        val photo = checkNotNull(resolver.insert(images, ContentValues().apply {
            put(MediaStore.Images.Media.DISPLAY_NAME, "evmap-profile-test.png")
            put(MediaStore.Images.Media.MIME_TYPE, "image/png")
        }))
        checkNotNull(resolver.openOutputStream(photo)).use { it.write(png) }

        ProfileFixture(png).use { fixture ->
            try {
                System.setProperty("http.proxyHost", "127.0.0.1")
                System.setProperty("http.proxyPort", fixture.port.toString())
                assertTrue(ProxySelector.getDefault().select(URI(BuildConfig.BASE_URL)).any { proxy ->
                    (proxy.address() as? InetSocketAddress)?.port == fixture.port
                })
                store.save(AuthResponse("fixture-access", "fixture-refresh", expiresInSeconds = 3600, userId = 1, username = "original"))
                val picker = pickerReturning(photo)
                ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                    scenario.onActivity { activity ->
                        scenarioActivity = activity
                        activity.setContent {
                            Box(Modifier.testTag("profile_test_host")) {
                                CompositionLocalProvider(LocalActivityResultRegistryOwner provides picker) {
                                    core.designsystem.AppTheme { NavGraph(rememberNavController()) }
                                }
                            }
                        }
                    }
                    compose.waitUntil(15_000) { compose.onAllNodesWithTag("profile_test_host").fetchSemanticsNodes().isNotEmpty() }
                    compose.onNodeWithTag("nav_profile").performClick()
                    openEditor()
                    compose.onNodeWithText("Change photo").performClick()
                    field("First name").performScrollTo().performTextReplacement("Олена")
                    field("Last name").performScrollTo().performTextReplacement("Коваль")
                    field("Username").performScrollTo().performTextReplacement("taken")
                    field("Phone").performScrollTo().performTextReplacement("+48123456789")
                    field("Bio").performScrollTo().performTextReplacement("Updated bio")
                    applyChanges()
                    awaitText("This username is already taken")
                    assertEquals(0, fixture.uploads.get())

                    field("Username").performScrollTo().performTextReplacement("renamed")
                    applyChanges()
                    awaitText("Profile details saved. Avatar update failed. Temporary upload error")
                    assertEquals(1, fixture.savedDetails.get())
                    applyChanges()
                    awaitText("Settings")
                    assertEquals(1, fixture.savedDetails.get())
                    assertEquals(2, fixture.uploads.get())
                    assertEquals("renamed", store.session()?.username)
                    compose.onNodeWithContentDescription("Back").performClick()
                    awaitText("Олена Коваль")
                    awaitText("Updated bio")

                    openEditor()
                    field("Phone").assertTextContains("+48123456789")
                    compose.onNodeWithText("Remove photo").performClick()
                    applyChanges()
                    awaitText("Settings")
                    assertEquals(1, fixture.removals.get())
                    compose.onNodeWithText("Edit profile").performClick()
                    awaitText("Choose photo")
                    compose.onNodeWithContentDescription("Back").performClick()
                    awaitText("Settings")
                    compose.onNodeWithContentDescription("Back").performClick()
                    awaitText("followers")
                    compose.onNodeWithText("followers").performClick()
                    awaitText("visitor")
                    awaitEnabled("Follow")
                    compose.onNodeWithText("Follow").performClick()
                    awaitText("Access denied")
                    awaitEnabled("Follow")
                    compose.onNodeWithText("Follow").assertExists().performClick()
                    awaitText("Following")
                }
            } finally {
                previousProxy.forEach { (name, value) -> if (value == null) System.clearProperty(name) else System.setProperty(name, value) }
                if (previousSession == null) store.clear() else store.save(AuthResponse(
                    previousSession.accessToken, previousSession.refreshToken, previousSession.tokenType,
                    (previousSession.expiresAtMillis - System.currentTimeMillis()) / 1000,
                    previousSession.userId, previousSession.username,
                ))
                resolver.delete(photo, null, null)
            }
        }
    }

    /** Otwiera edytor profilu z ustawień i czeka na załadowanie formularza. */
    private fun openEditor() {
        awaitDescription("Settings")
        compose.onNodeWithContentDescription("Settings").performClick()
        awaitText("Edit profile")
        compose.onNodeWithText("Edit profile").performClick()
        awaitText("Edit profile")
        awaitText("First name *")
    }

    /** Wyszukuje pole testowanego formularza według etykiety, zanim skrypt podejmie akcję. */
    private fun field(label: String): androidx.compose.ui.test.SemanticsNodeInteraction {
        InstrumentationRegistry.getInstrumentation().runOnMainSync {
            scenarioActivity?.let { activity ->
                activity.currentFocus?.clearFocus()
                WindowCompat.getInsetsController(activity.window, activity.window.decorView).hide(WindowInsetsCompat.Type.ime())
            }
        }
        val matcher = hasSetTextAction() and hasText(label, substring = true)
        compose.waitUntil(15_000) { compose.onAllNodes(matcher).fetchSemanticsNodes().isNotEmpty() }
        return compose.onNode(matcher)
    }

    /** Czeka, aż element o podanym opisie dostępności pojawi się na ekranie. */
    private fun awaitDescription(text: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithContentDescription(text).fetchSemanticsNodes().isNotEmpty()
    }

    /** Czeka na aktywny przycisk zapisu i zatwierdza zmiany w formularzu testowym. */
    private fun applyChanges() {
        awaitEnabled("Save changes")
        compose.onNodeWithText("Save changes").performClick()
    }

    /** Czeka na aktywny element UI o wskazanej etykiecie. */
    private fun awaitEnabled(text: String) = compose.waitUntil(15_000) {
        compose.onAllNodes(hasText(text) and isEnabled()).fetchSemanticsNodes().isNotEmpty()
    }

    /** Czeka na pojawienie się oczekiwanego tekstu w drzewie semantycznym UI. */
    private fun awaitText(text: String) {
        compose.waitUntil(timeoutMillis = 15_000) { compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty() }
    }

    /** Podstawia rejestr wyników wyboru zdjęcia, który zwraca URI testowego obrazu. */
    private fun pickerReturning(uri: Uri) = object : ActivityResultRegistryOwner {
        override val activityResultRegistry = object : ActivityResultRegistry() {
            /** Obsługuje uruchomienie kontraktu wyniku aktywności w środowisku testowym. */
            override fun <I, O> onLaunch(requestCode: Int, contract: ActivityResultContract<I, O>, input: I, options: ActivityOptionsCompat?) {
                dispatchResult(requestCode, Activity.RESULT_OK, Intent().setData(uri))
            }
        }
    }

    /** Udostępnia lokalne odpowiedzi HTTP potrzebne scenariuszom profilu i relacji obserwowania. */
    private class ProfileFixture(private val png: ByteArray) : Closeable {
        private val server = ServerSocket(0, 10, InetAddress.getByName("127.0.0.1"))
        val port = server.localPort
        val savedDetails = AtomicInteger()
        val uploads = AtomicInteger()
        val removals = AtomicInteger()
        private var followAttempts = 0
        private val profile = JSONObject("""{"id":1,"name":"Alice","surname":"Test","email":"test@example.com","phone":"+48123456780","birthdate":"1990-01-01","username":"original","pageDescription":"Old bio","path":"/media/old.png","followersCount":1,"followingCount":0}""")
        private val visitor = """[{"id":2,"username":"visitor","pageDescription":"","path":"/media/visitor.png"}]"""
        private val emptyPage = """{"content":[],"number":0,"size":20,"totalElements":0,"totalPages":0,"first":true,"last":true}"""

        init {
            thread(isDaemon = true, name = "Profile HTTP fixture") {
                while (!server.isClosed) runCatching {
                    server.accept().use { socket ->
                        socket.soTimeout = 5_000
                        val input = DataInputStream(BufferedInputStream(socket.getInputStream()))
                        val (method, url) = input.readLineBytes().split(' ')
                        val headers = generateSequence { input.readLineBytes().takeIf(String::isNotEmpty) }.toList()
                        val length = headers.firstOrNull { it.startsWith("Content-Length:", ignoreCase = true) }
                            ?.substringAfter(':')?.trim()?.toInt() ?: 0
                        val body = ByteArray(length).also(input::readFully)
                        val response = respond(method, url.toHttpUrl().encodedPath, body)
                        socket.getOutputStream().apply {
                            write("HTTP/1.1 ${response.status} Fixture\r\nContent-Type: ${response.type}\r\nContent-Length: ${response.body.size}\r\nConnection: close\r\n\r\n".encodeToByteArray())
                            write(response.body)
                            flush()
                        }
                    }
                }
            }
        }

        /** Dobiera kod i treść odpowiedzi testowego serwera według trasy żądania. */
        private fun respond(method: String, path: String, body: ByteArray): Reply = when {
            path.startsWith("/media/") -> Reply(200, png, "image/png")
            path in setOf("/api/events/feed", "/api/events", "/api/users/1/events") -> Reply(200, emptyPage)
            path == "/api/auth/logout" -> Reply(503, "{}")
            path == "/api/users/me" && method == "GET" -> Reply(200, profile.toString())
            path == "/api/users/me" && method == "PATCH" -> {
                val patch = JSONObject(body.decodeToString())
                if (patch.getString("username") == "taken") {
                    Reply(409, """{"message":"Conflict","fieldErrors":{"username":"This username is already taken"}}""")
                } else {
                    for (key in listOf("name", "surname", "username", "phone", "pageDescription")) profile.put(key, patch.get(key))
                    savedDetails.incrementAndGet()
                    Reply(200, profile.toString())
                }
            }
            path == "/api/users/1/photo" && method == "PUT" -> {
                check(body.toString(Charsets.ISO_8859_1).contains("name=\"file\""))
                if (uploads.incrementAndGet() == 1) Reply(500, """{"message":"Temporary upload error"}""")
                else {
                    profile.put("path", "/media/new.png")
                    Reply(200, """{"userId":1,"path":"/media/new.png"}""")
                }
            }
            path == "/api/users/1/photo" && method == "DELETE" -> {
                profile.put("path", JSONObject.NULL)
                removals.incrementAndGet()
                Reply(204, "")
            }
            path == "/api/users/1/followers" -> Reply(200, visitor)
            path == "/api/users/1/following" -> Reply(200, if (followAttempts > 1) visitor else "[]")
            path == "/api/users/1/follow/2" -> if (++followAttempts == 1) Reply(403, "{}") else Reply(204, "")
            else -> Reply(404, "{}")
        }

        /** Zamyka zasób testowy używany w bieżącym scenariuszu. */
        override fun close() = server.close()

        /** Odczytuje wiersz z binarnego strumienia protokołu testowego. */
        private fun DataInputStream.readLineBytes(): String = buildString {
            while (true) {
                val byte = readUnsignedByte()
                if (byte == 10) break
                if (byte != 13) append(byte.toChar())
            }
        }

        /** Przygotowana odpowiedź HTTP zastępczego backendu profilu. */
        private data class Reply(val status: Int, val body: ByteArray, val type: String) {
            /** Przygotowana odpowiedź HTTP zastępczego backendu profilu. */
            constructor(status: Int, body: String) : this(status, body.encodeToByteArray(), "application/json")
        }
    }
}
