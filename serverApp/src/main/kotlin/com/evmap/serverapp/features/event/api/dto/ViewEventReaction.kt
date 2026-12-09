package com.evmap.serverapp.features.event.api.dto

import java.math.BigDecimal

/**
 * Reprezentuje ocenę wydarzenia i jej autora w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class ViewEventReaction(
    val eventId: Long,
    val userId: Long,
    val username: String?,
    val rating: BigDecimal,
)
