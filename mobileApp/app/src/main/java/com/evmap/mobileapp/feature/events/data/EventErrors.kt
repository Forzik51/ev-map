package com.evmap.mobileapp.feature.events.data

import org.json.JSONObject
import retrofit2.HttpException
import java.io.IOException

/** Dobiera komunikat interfejsu do błędu operacji na wydarzeniu. */
internal fun Throwable.eventError(): String = when(this) {
    is HttpException -> when(code()) {
        400 -> runCatching { response()?.errorBody()?.string()?.let { JSONObject(it).let { payload -> payload.optJSONObject("fieldErrors")?.let { fields -> fields.keys().asSequence().map { key->fields.optString(key) }.filter(String::isNotBlank).joinToString(". ") }?.takeIf(String::isNotBlank) ?: payload.optString("message") } } }.getOrNull()?.takeIf { it.isNotBlank() } ?: "Check the entered details"
        401 -> "Sign in again to continue"
        403 -> "You do not have permission for this action"
        404 -> "Event, photo or location not found"
        409 -> "This request was already used with different details. Check the created event."
        410 -> "This event was deleted. Remove the draft to start again."
        413 -> "Choose a photo up to 5 MB"
        426 -> "Update the app to the latest version"
        429 -> "Wait a moment and try again"
        else -> "The server is temporarily unavailable. Try again."
    }
    is IOException -> "Check your connection and try again."
    is IllegalArgumentException -> message ?: "Check the entered details"
    else -> "Could not complete the action. Try again"
}
