package com.evmap.mobileapp.feature.events.ui

import java.util.Locale

/** Formatuje liczbową ocenę wydarzenia zgodnie z podanym językiem. */
internal fun Double?.displayRating(locale: Locale = Locale.ENGLISH): String =
    if (this == null) "—" else String.format(locale, "%.1f", this)
