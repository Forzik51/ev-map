package com.evmap.serverapp.features.notification.api.dto

/** Podsumowanie operacji wysyłki z liczbą udanych i nieudanych zgłoszeń. */
data class EmailDeliverySummary(val sent: Int, val failed: Int)
