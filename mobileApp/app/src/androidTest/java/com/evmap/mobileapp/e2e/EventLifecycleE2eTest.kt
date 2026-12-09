package com.evmap.mobileapp.e2e

import android.app.Activity
import android.app.Instrumentation
import android.content.ContentValues
import android.content.Intent
import android.content.IntentFilter
import android.graphics.Bitmap
import android.provider.MediaStore
import android.os.ParcelFileDescriptor
import android.view.View
import android.view.ViewGroup
import androidx.compose.ui.test.*
import com.evmap.mobileapp.appComposeRule
import androidx.test.core.app.ActivityScenario
import androidx.test.espresso.Espresso.closeSoftKeyboard
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.filters.SdkSuppress
import androidx.test.platform.app.InstrumentationRegistry
import com.evmap.mobileapp.BuildConfig
import com.evmap.mobileapp.app.MainActivity
import com.evmap.mobileapp.core.data.dto.AuthResponse
import com.evmap.mobileapp.feature.events.data.EventDraftStore
import com.evmap.mobileapp.feature.events.ui.EventFormState
import com.evmap.mobileapp.testTokenStore
import com.squareup.moshi.Moshi
import com.squareup.moshi.kotlin.reflect.KotlinJsonAdapterFactory
import okhttp3.OkHttpClient
import okhttp3.Request
import org.json.JSONArray
import org.json.JSONObject
import org.junit.Assert.*
import org.junit.Assume.assumeTrue
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File
import java.util.UUID
import org.maplibre.android.maps.MapView

/** Sprawdza rzeczywistą nawigację oraz API wydarzeń. Wynik systemowego wyboru zdjęcia dostarcza test. */
@RunWith(AndroidJUnit4::class)
@SdkSuppress(minSdkVersion = 33)
class EventLifecycleE2eTest {
    @get:Rule val compose = appComposeRule()
    private val instrumentation = InstrumentationRegistry.getInstrumentation()
    private val context get() = instrumentation.targetContext
    private val http = OkHttpClient()

    /**
     * Sprawdza logowanie i pełny cykl wydarzenia ze zdjęciem, udostępnieniem, wyszukaniem na mapie, edycją i
     * usunięciem.
     */
    @Test fun loginCreatePhotoSearchEditRepostAndDelete() {
        val args = InstrumentationRegistry.getArguments()
        assumeTrue("Run with scripts/run_e2e.py and a disposable API", args.getString("e2e") == "true")
        assertTrue("E2E must use a local emulator API", BuildConfig.BASE_URL.startsWith("http://10.0.2.2:") || BuildConfig.BASE_URL.startsWith("http://127.0.0.1:"))
        /** Odczytuje wymagany parametr uruchomienia testu instrumentacyjnego. */
        fun argument(name: String) = requireNotNull(args.getString(name)) { "Missing fixture argument $name" }
        val userId = argument("fixtureUserId").toLong()
        val store = testTokenStore(context)
        val previous = store.session()
        store.clear()
        val drafts = EventDraftStore(context, store, Moshi.Builder().add(KotlinJsonAdapterFactory()).build())
        // A known venue avoids geocoder/network dependencies; selecting/uploading the photo remains a UI operation.
        drafts.write(userId, null, EventFormState(editing = false,
            locationId = argument("fixtureLocationId").toLong(), locationName = "E2E Warsaw"))
        val title = "E2E-${UUID.randomUUID().toString().take(8)}"
        val photo = context.contentResolver.insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI,
            ContentValues().apply { put(MediaStore.Images.Media.DISPLAY_NAME, "$title.png"); put(MediaStore.Images.Media.MIME_TYPE, "image/png") })!!
        context.contentResolver.openOutputStream(photo)!!.use {
            Bitmap.createBitmap(8, 8, Bitmap.Config.ARGB_8888).apply { eraseColor(android.graphics.Color.MAGENTA) }
                .compress(Bitmap.CompressFormat.PNG, 100, it)
        }
        val monitor = instrumentation.addMonitor(IntentFilter().apply {
            addAction(MediaStore.ACTION_PICK_IMAGES); addAction(Intent.ACTION_GET_CONTENT); addAction(Intent.ACTION_OPEN_DOCUMENT)
            addDataType("image/*")
            addCategory(Intent.CATEGORY_OPENABLE)
            addCategory(Intent.CATEGORY_DEFAULT)
        }, Instrumentation.ActivityResult(Activity.RESULT_OK, Intent().setData(photo)), true)
        var eventId: Long? = null
        /** Wykonuje żądanie do lokalnego API i sprawdza oczekiwany status odpowiedzi. */
        fun api(path: String, expected: Int = 200): String {
            val request = Request.Builder().url(BuildConfig.BASE_URL.trimEnd('/') + path)
                .header("Authorization", "Bearer ${store.accessToken()}").header("X-Evmap-Client-Version", "3").build()
            return http.newCall(request).execute().use { assertEquals(expected, it.code); it.body!!.string() }
        }
        try {
            ActivityScenario.launch(MainActivity::class.java).use { scenario ->
                try {
                    awaitText("Sign in")
                    compose.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement(argument("fixtureUsername"))
                    compose.onAllNodes(hasSetTextAction()).onLast().performTextReplacement(argument("fixturePassword"))
                    closeSoftKeyboard()
                    compose.onNodeWithText("Sign in").performScrollTo().performClick()
                    awaitText("All events")
                    compose.onNodeWithTag("nav_events/create").performClick()
                    compose.waitUntil(20_000) { compose.onAllNodesWithTag("event_title").fetchSemanticsNodes().isNotEmpty() }
                    compose.onNodeWithTag("event_title").performScrollTo().performTextReplacement(title)
                    compose.onNodeWithTag("event_description").performScrollTo().performTextReplacement("Real Android to API event")
                    closeSoftKeyboard()
                    compose.onNodeWithText(argument("fixtureCategoryName")).performScrollTo().performClick()
                    compose.onNodeWithText("Add photos").performScrollTo().performClick()
                    awaitText("Photo 1 · Cover")
                    compose.onNodeWithText("Publish").performClick()
                    awaitText("Event details")
                    val content = JSONObject(api("/api/events")).getJSONArray("content")
                    eventId = (0 until content.length()).map(content::getJSONObject).single { row -> row.getString("name") == title }.getLong("id")
                    assertEquals(1, JSONArray(api("/api/events/$eventId/photos")).length())
                    compose.onNodeWithContentDescription("Repost").performClick()
                    awaitDescription("Undo repost")
                    assertTrue(JSONObject(api("/api/events/$eventId")).getBoolean("myShared"))
                    compose.onNodeWithContentDescription("Undo repost").performClick()
                    awaitDescription("Repost")
                    assertFalse(JSONObject(api("/api/events/$eventId")).getBoolean("myShared"))
                    compose.onNodeWithTag("nav_map").performClick()
                    compose.waitUntil(15_000) { compose.onAllNodesWithTag("map_surface").fetchSemanticsNodes().isNotEmpty() }
                    compose.onAllNodes(hasSetTextAction()).onFirst().performTextReplacement(title)
                    compose.waitUntil(20_000) {
                        compose.onAllNodes(hasStateDescription("Search results: 1")).fetchSemanticsNodes().isNotEmpty()
                    }
                    val matches = JSONArray(api("/api/map/events/search?query=$title&lat=52.2297&lng=21.0122"))
                    assertTrue((0 until matches.length()).any { index -> matches.getJSONObject(index).getLong("eventId") == eventId })
                    closeSoftKeyboard()
                    compose.waitUntil(45_000) { compose.onAllNodes(hasStateDescription("Map ready")).fetchSemanticsNodes().isNotEmpty() }
                    var markerX = 0
                    var markerY = 0
                    scenario.onActivity { activity ->
                        val map = requireNotNull(findMapView(activity.window.decorView))
                        val offset = IntArray(2).also(map::getLocationOnScreen)
                        markerX = offset[0] + map.width / 2
                        markerY = offset[1] + map.height / 2
                    }
                    val preview = hasText(title) and hasClickAction() and !hasSetTextAction()
                    var previewOpened = false
                    for (attempt in 1..6) {
                        val command = instrumentation.uiAutomation.executeShellCommand("input tap $markerX $markerY")
                        ParcelFileDescriptor.AutoCloseInputStream(command).bufferedReader().use { reader -> reader.readText() }
                        previewOpened = runCatching { compose.waitUntil(1_500) {
                            compose.onAllNodes(preview).fetchSemanticsNodes().isNotEmpty()
                        } }.isSuccess
                        if (previewOpened) break
                    }
                    assertTrue("The search result marker must open its event preview", previewOpened)
                    compose.onNode(preview).performClick()
                    awaitText("Event details")
                    compose.onNodeWithContentDescription("Manage event").performClick()
                    awaitText("Edit event")
                    compose.onNodeWithText("Edit event").performClick()
                    compose.waitUntil(15_000) { compose.onAllNodesWithTag("event_title").fetchSemanticsNodes().isNotEmpty() }
                    compose.onNodeWithTag("event_title").performScrollTo().performTextReplacement("$title-edited")
                    closeSoftKeyboard()
                    compose.onNodeWithText("Save changes").performClick()
                    awaitText("Event details")
                    assertEquals("$title-edited", JSONObject(api("/api/events/$eventId")).getString("name"))
                    compose.onNodeWithContentDescription("Manage event").performClick()
                    awaitText("Delete event")
                    compose.onNodeWithText("Delete event").performClick()
                    awaitText("Delete")
                    compose.onNodeWithText("Delete").performClick()
                    compose.waitUntil(15_000) { compose.onAllNodesWithText("Event details").fetchSemanticsNodes().isEmpty() }
                    api("/api/events/$eventId", 404)
                    eventId = null
                } catch (error: Throwable) {
                    val folder = (InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")?.let(::File)
                        ?: context.getExternalFilesDir("test-artifacts")!!).apply { mkdirs() }
                    instrumentation.uiAutomation.takeScreenshot()?.let { bitmap ->
                        File(folder, "event-lifecycle-failure.png").outputStream().use { stream -> bitmap.compress(Bitmap.CompressFormat.PNG, 100, stream) }
                    }
                    throw error
                }
            }
        } finally {
            eventId?.let { id ->
                http.newCall(Request.Builder().url(BuildConfig.BASE_URL + "api/events/$id").delete()
                    .header("Authorization", "Bearer ${store.accessToken()}").header("X-Evmap-Client-Version", "3").build()).execute().close()
            }
            instrumentation.removeMonitor(monitor)
            context.contentResolver.delete(photo, null, null)
            drafts.clear(userId, null)
            if (previous == null) store.clear() else store.save(AuthResponse(previous.accessToken, previous.refreshToken,
                previous.tokenType, (previous.expiresAtMillis-System.currentTimeMillis())/1000, previous.userId, previous.username))
        }
    }

    /** Czeka na pojawienie się oczekiwanego tekstu w drzewie semantycznym UI. */
    private fun awaitText(text: String) = compose.waitUntil(30_000) {
        compose.onAllNodesWithText(text).fetchSemanticsNodes().isNotEmpty()
    }
    /** Czeka, aż element o podanym opisie dostępności pojawi się na ekranie. */
    private fun awaitDescription(text: String) = compose.waitUntil(15_000) {
        compose.onAllNodesWithContentDescription(text).fetchSemanticsNodes().isNotEmpty()
    }

    /** Przeszukuje drzewo natywnych widoków w celu znalezienia widoku MapLibre. */
    private fun findMapView(view: View): MapView? {
        if (view is MapView) return view
        if (view is ViewGroup) for (index in 0 until view.childCount) {
            findMapView(view.getChildAt(index))?.let { return it }
        }
        return null
    }
}
