package com.evmap.mobileapp.feature.saved.data

import com.evmap.mobileapp.core.data.dto.ListDto
import core.ui.model.SavedGroupUi

/** Przekształca podsumowanie listy z API w model ekranu. */
fun ListDto.toSavedGroupUi(): SavedGroupUi =
    SavedGroupUi(
        id = id.toString(),
        name = name,
        count = eventsCount,
    )
