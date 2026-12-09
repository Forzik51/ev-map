package com.evmap.serverapp.features.event.api.dto

/**
 * Reprezentuje komentarz wydarzenia i jego autora w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class ViewEventComment(
    val id: Long,
    val text: String,
    val eventId: Long,
    val parentCommentId: Long?,
    val commentAt: String,
    val userId: Long,
    val username: String?,
)
