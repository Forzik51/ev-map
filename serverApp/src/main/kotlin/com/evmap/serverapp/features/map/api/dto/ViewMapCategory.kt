package com.evmap.serverapp.features.map.api.dto

/** Reprezentuje kategorię wydarzenia używaną w zapytaniach mapy w kontrakcie API. */
data class ViewMapCategory(
    val id: Long,
    val name: String,
)
