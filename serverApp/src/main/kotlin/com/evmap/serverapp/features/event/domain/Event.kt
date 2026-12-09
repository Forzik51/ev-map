package com.evmap.serverapp.features.event.domain

/**
 * Model domenowy wydarzenia łączący opis, harmonogram, miejsce, organizatora i klasyfikację.
 *
 * @property locationId identyfikator miejsca.
 * @property userId identyfikator konta użytkownika.
 * @property categoryIds identyfikatory kategorii używane do filtrowania.
 * @property timeZone identyfikator strefy czasowej harmonogramu.
 * @property tags tagi przekazane jako kryteria dopasowania lub dane zapisu.
 */
data class Event(
    val id: Long? = null,
    val name: String,
    val description: String,
    val startsAt: java.time.Instant?,
    val endsAt: java.time.Instant? = null,
    val locationId: Long,
    val userId: Long,
    val categoryIds: List<Long>,
    val createdAt: java.time.Instant = java.time.Instant.now(),
    val dateMode: String = "DATETIME",
    val startsOn: java.time.LocalDate? = null,
    val endsOn: java.time.LocalDate? = null,
    val timeZone: String = "UTC",
    val tags: List<String> = emptyList(),
)
