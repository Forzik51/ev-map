package com.evmap.serverapp.features.search.api.dto

/** Reprezentuje podpowiedź używaną podczas wyszukiwania w kontrakcie API. */
data class ViewSearchSuggestion(
    val type: String,
    val value: String,
    val label: String,
)
