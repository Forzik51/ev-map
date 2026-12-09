package com.evmap.serverapp.features.event.api.dto

/**
 * Reprezentuje zdjęcie wydarzenia wraz z położeniem w galerii w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 */
data class ViewEventPhoto(
    val id: Long,
    val eventId: Long,
    val imagePath: String,
)
