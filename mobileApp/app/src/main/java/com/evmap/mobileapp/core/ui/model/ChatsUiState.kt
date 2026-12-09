package com.evmap.mobileapp.core.ui.model

import core.ui.model.ChatUi


/** Stan wyboru rozmów i ich prezentacji na liście czatów. */
data class ChatsUiState(
    val items: List<ChatUi> = emptyList(),
    val isSelecting: Boolean = false,
    val selection: Set<String> = emptySet()
)