package com.evmap.serverapp.shared.email.domain

/** Wiadomość wraz z adresem odbiorcy, tematem i treścią przekazywaną do nadawcy e-mail. */
data class EmailMessage(
    val to: String,
    val subject: String,
    val body: String,
)
