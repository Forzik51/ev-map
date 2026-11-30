package com.evmap.mobileapp.design

import android.graphics.Bitmap
import androidx.compose.foundation.layout.*
import androidx.compose.material3.Surface
import androidx.compose.runtime.mutableStateOf
import androidx.compose.runtime.remember
import androidx.paging.PagingData
import androidx.paging.compose.collectAsLazyPagingItems
import core.ui.model.ProfileUiState
import core.ui.model.ProfileUserUi
import core.ui.model.MessageUi
import com.evmap.mobileapp.core.ui.model.ConversationUi
import com.evmap.mobileapp.feature.chat.ui.ChatUiState
import com.evmap.mobileapp.feature.chat.ui.ConversationScreen
import feature.profile.ui.ProfileScreen
import kotlinx.coroutines.flow.flowOf
import androidx.compose.ui.Modifier
import androidx.compose.ui.graphics.asAndroidBitmap
import androidx.compose.ui.test.*
import androidx.compose.ui.test.junit4.createComposeRule
import androidx.compose.ui.unit.dp
import androidx.test.ext.junit.runners.AndroidJUnit4
import androidx.test.platform.app.InstrumentationRegistry
import com.evmap.mobileapp.core.data.dto.EventCategoryDto
import core.designsystem.AppTheme
import core.ui.components.CategoryChip
import core.ui.model.EventUi
import core.ui.model.FeedItemUi
import feature.feed.ui.FeedScreen
import org.junit.Assert.assertEquals
import org.junit.Rule
import org.junit.Test
import org.junit.runner.RunWith
import java.io.File

@RunWith(AndroidJUnit4::class)
class EveningUiTest {
    @get:Rule val compose = createComposeRule()

    @Test fun bookmarkOpensSaveWithoutOpeningEvent() {
        var opens = 0
        var saves = 0
        val event = EventUi("sample", "Open-Air Jazz", "Warsaw · Łazienki Park", "Sat, 12 Dec · 19:00",
            description = "Live music, city lights and people worth meeting.", rating = 4.8, ratingCount = 24,
            reviewCount = 12, categories = listOf("Music"))
        compose.setContent {
            AppTheme {
                FeedScreen("", listOf(FeedItemUi("sample", event)), "feed", {}, { opens++ }, {}, {}, {},
                    categories = listOf(EventCategoryDto(1, "Music"), EventCategoryDto(2, "Meetups")),
                    onSaveItem = { saves++ })
            }
        }
        compose.onNodeWithContentDescription("Save event").performClick()
        compose.runOnIdle { assertEquals(1, saves); assertEquals(0, opens) }
        compose.onNodeWithText("Open-Air Jazz").performScrollTo().performClick()
        compose.runOnIdle { assertEquals(1, opens) }
        compose.onNodeWithText("4.8").assertExists()
        savePreview("feed")
    }

    @Test fun disabledCategoryCannotChangeSelection() {
        var clicks = 0
        compose.setContent {
            AppTheme {
                Surface(Modifier.fillMaxSize()) {
                    Column(Modifier.padding(16.dp)) {
                        CategoryChip("Disabled category", false, { clicks++ }, enabled = false)
                    }
                }
            }
        }
        compose.onNodeWithText("Disabled category").assertIsNotEnabled().performTouchInput { click() }
        compose.runOnIdle { assertEquals(0, clicks) }
    }

    @Test fun profileActionsOpenEditorAndSavedLists() {
        var route = ""
        val event = EventUi("sample", "Open-Air Jazz", "Warsaw · Łazienki Park", "Sat, 12 Dec · 19:00",
            description = "Live music and people worth meeting.", categories = listOf("Music"))
        compose.setContent {
            AppTheme {
                val paging = remember { flowOf(PagingData.from(listOf(FeedItemUi("sample", event)))) }.collectAsLazyPagingItems()
                ProfileScreen(
                    ui = ProfileUiState(isMe = true, user = ProfileUserUi("1", "anna.m", title = "Anna Melnyk",
                        bio = "Collecting beautiful moments and interesting places.", followers = 128, following = 86)),
                    events = paging, onFollowToggle = {}, onMessage = {}, onOpenItem = {},
                    onOpenFollowers = {}, onOpenFollowing = {}, onToggleView = {}, onNavigateUp = {},
                    onNavigate = { route = it },
                )
            }
        }
        compose.onNodeWithText("Edit").performClick()
        compose.runOnIdle { assertEquals("profile/edit", route) }
        compose.onNodeWithText("Saved").performClick()
        compose.runOnIdle { assertEquals("saved", route) }
        savePreview("profile")
    }

    @Test fun chatComposerUsesSendAndVoiceActionsForTheirRespectiveInputStates() {
        val input = mutableStateOf("Great, see you there!")
        var sends = 0
        val messages = listOf(
            MessageUi("1", "Shall we meet at the jazz event?", 1_891_252_800_000L, false),
            MessageUi("2", "Yes! Around seven?", 1_891_252_860_000L, true, isRead = true),
        )
        compose.setContent {
            AppTheme {
                ConversationScreen(
                    state = ChatUiState(conversation = ConversationUi(messages, input.value), peerName = "Olena Koval", connected = true),
                    chatId = 1, onBack = {}, onInputChange = { input.value = it },
                    onSend = { sends++; input.value = "" }, onAttach = {}, onStartRecord = {}, onStopRecord = {},
                    onCancelRecord = {}, onDiscardAttachment = {}, onOlder = {}, onVisibleIncoming = {},
                    onReconnect = {}, onAttachmentClick = {},
                )
            }
        }
        compose.onNodeWithContentDescription("Send").performClick()
        compose.runOnIdle { assertEquals(1, sends) }
        compose.onNodeWithContentDescription("Send").assertDoesNotExist()
        compose.onNodeWithContentDescription("Record voice message").assertExists()
        savePreview("chat")
    }

    @OptIn(ExperimentalTestApi::class)
    private fun savePreview(name: String) {
        compose.waitForIdle()
        val folder = InstrumentationRegistry.getArguments().getString("additionalTestOutputDir")?.let(::File)
            ?: File(InstrumentationRegistry.getInstrumentation().targetContext.getExternalFilesDir(null), "ui-preview")
        folder.mkdirs()
        File(folder, "$name.png").outputStream().use {
            compose.onRoot().captureToImage().asAndroidBitmap().compress(Bitmap.CompressFormat.PNG, 100, it)
        }
    }
}
