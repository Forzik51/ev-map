package com.evmap.serverapp.features.list.api.dto

import com.evmap.serverapp.features.event.api.dto.ViewEvent

/** Reprezentuje prywatną listę wraz z zapisanymi wydarzeniami w kontrakcie API. */
data class ViewSavedList(val list: ViewList, val events: List<ViewEvent>)
