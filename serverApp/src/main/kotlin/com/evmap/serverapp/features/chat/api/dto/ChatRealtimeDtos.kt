package com.evmap.serverapp.features.chat.api.dto

/** Treść polecenia STOMP zmieniającego stan pisania uczestnika. */
data class TypingEventRequest(
    val typing: Boolean = true,
)

/**
 * Reprezentuje zmianę stanu pisania uczestnika w kontrakcie API.
 *
 * @property chatId identyfikator rozmowy.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class ViewTypingEvent(
    val chatId: Long,
    val userId: Long,
    val username: String?,
    val typing: Boolean,
)

/**
 * Reprezentuje potwierdzenie odczytu wiadomości w kontrakcie API.
 *
 * @property chatId identyfikator rozmowy.
 * @property userId identyfikator konta użytkownika.
 * @property lastReadMessageId identyfikator ostatniej odczytanej wiadomości.
 */
data class ViewReadEvent(
    val chatId: Long,
    val userId: Long,
    val lastReadMessageId: Long,
    val lastReadSentAt: String,
)
