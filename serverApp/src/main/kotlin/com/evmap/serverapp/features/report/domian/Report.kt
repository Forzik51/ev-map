package com.evmap.serverapp.features.report.domian

/**
 * Domenowy opis zgłoszenia wydarzenia z kategorią, autorem i statusem.
 *
 * @property eventId identyfikator wydarzenia.
 * @property categoryId identyfikator wybranej kategorii.
 * @property userId identyfikator konta użytkownika.
 */
data class Report(
    val id: Long? = null,
    val description: String,
    val eventId: Long,
    val categoryId: Long,
    val userId: Long,
)
