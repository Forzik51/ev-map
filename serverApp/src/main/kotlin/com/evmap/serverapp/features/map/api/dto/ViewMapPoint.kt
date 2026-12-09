package com.evmap.serverapp.features.map.api.dto

/**
 * Reprezentuje punkt określony współrzędnymi geograficznymi w kontrakcie API.
 *
 * @property lat szerokość geograficzna w stopniach.
 * @property lng długość geograficzna w stopniach.
 */
data class ViewMapPoint(
    val lat: Double,
    val lng: Double,
)
