package com.evmap.mobileapp.core.ui

import java.time.Instant
import java.time.LocalDate
import java.time.ZoneId
import java.time.format.DateTimeFormatter
import java.util.Locale

/**
 * Formatuje harmonogram, obsługując brak terminu, samą datę i datę z godziną.
 *
 * @param timeZone identyfikator strefy czasowej harmonogramu.
 */
fun formatEventSchedule(startsAt: String?,mode: String = "DATETIME",startsOn: String? = null,endsOn: String? = null,timeZone: String = ZoneId.systemDefault().id): String {
    if(mode == "UNSPECIFIED" || startsAt == null && startsOn == null) return "Date to be announced"
    return runCatching {
        if(mode == "DATE") {
            val start=LocalDate.parse(startsOn).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))
            if(endsOn == null || endsOn == startsOn) start else "$start — ${LocalDate.parse(endsOn).format(DateTimeFormatter.ofPattern("d MMM yyyy", Locale.ENGLISH))}"
        } else Instant.parse(startsAt).atZone(ZoneId.of(timeZone)).format(DateTimeFormatter.ofPattern("EEE, d MMM yyyy · HH:mm", Locale.ENGLISH))
    }.getOrDefault("Date to be announced")
}
