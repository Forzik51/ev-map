package com.evmap.serverapp.features.chat.api.dto

import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.util.UUID

/**
 * Dane wiadomości tekstowej z opcjonalnym identyfikatorem ponowienia wysyłki.
 *
 * @property clientMessageId identyfikator operacji klienta pozwalający rozpoznać ponowienie wysyłki.
 */
data class SendMessageRequest(
    @field:NotBlank
    @field:Size(max = 5000)
    val text: String,
    val clientMessageId: UUID? = null,
)

/**
 * Reprezentuje wiadomość rozmowy i opcjonalny załącznik w kontrakcie API.
 *
 * @property chatId identyfikator rozmowy.
 * @property senderId identyfikator nadawcy.
 */
data class ViewMessage(
    val id: Long,
    val chatId: Long,
    val senderId: Long,
    val senderUsername: String?,
    val text: String,
    val sentAt: String,
    val attachment: ViewAttachment? = null,
)

/** Reprezentuje załącznik rozmowy z metadanymi pliku w kontrakcie API. */
data class ViewAttachment(
    val id: Long,
    val kind: String,
    val name: String,
    val contentType: String,
    val sizeBytes: Int,
    val durationMs: Long?,
)

/**
 * Wskazanie ostatniej odczytanej wiadomości w danej rozmowie.
 *
 * @property lastReadMessageId identyfikator ostatniej odczytanej wiadomości.
 */
data class MarkChatReadRequest(
    @field:Positive
    val lastReadMessageId: Long,
)
