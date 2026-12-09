package com.evmap.serverapp.features.map.api.dto

/** Reprezentuje skupisko wydarzeń i liczbę jego elementów w kontrakcie API. */
data class ViewMapCluster(
    val count: Int,
    val point: ViewMapPoint,
)
