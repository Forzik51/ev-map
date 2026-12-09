package com.evmap.mobileapp.core.data.dto

/**
 * Treść żądania utworzenia rozmowy, zawierająca jej nazwę i uczestników.
 *
 * @property participantUserIds identyfikatory uczestników rozmowy.
 */
data class CreateChatRequest(
    val name: String,
    val participantUserIds: List<Long> = emptyList(),
)

/**
 * Dane rozmowy otrzymywane z API, w tym uczestnicy i podgląd ostatniej wiadomości.
 *
 * @property userIds identyfikatory kont użytkowników.
 */
data class ChatDto(
    val id: Long,
    val name: String,
    val usersCount: Int,
    val lastMessageAt: String?,
    val userIds: List<Long>,
    val lastMessageText: String? = null,
    val lastAttachmentKind: String? = null,
    val unreadCount: Int = 0,
)

/**
 * Treść wiadomości i identyfikator klienta umożliwiający idempotentne ponowienie.
 *
 * @property clientMessageId identyfikator operacji klienta pozwalający rozpoznać ponowienie wysyłki.
 */
data class SendMessageRequest(
    val text: String,
    val clientMessageId: String? = null,
)

/**
 * Reprezentuje wiadomość rozmowy i opcjonalny załącznik w kontrakcie API.
 *
 * @property chatId identyfikator rozmowy.
 * @property senderId identyfikator nadawcy.
 */
data class MessageDto(
    val id: Long,
    val chatId: Long,
    val senderId: Long,
    val senderUsername: String?,
    val text: String,
    val sentAt: String,
    val attachment: ChatAttachmentDto? = null,
)

/** Metadane załącznika umożliwiające jego wyświetlenie lub pobranie. */
data class ChatAttachmentDto(
    val id: Long,
    val kind: String,
    val name: String,
    val contentType: String,
    val sizeBytes: Int,
    val durationMs: Long? = null,
)

/**
 * Wskazanie ostatniej odczytanej wiadomości w danej rozmowie.
 *
 * @property lastReadMessageId identyfikator ostatniej odczytanej wiadomości.
 */
data class MarkChatReadRequest(
    val lastReadMessageId: Long,
)

/**
 * Potwierdzenie odczytu z kursorem ostatniej widzianej wiadomości.
 *
 * @property chatId identyfikator rozmowy.
 * @property userId identyfikator konta użytkownika.
 * @property lastReadMessageId identyfikator ostatniej odczytanej wiadomości.
 */
data class ChatReadDto(val chatId: Long, val userId: Long, val lastReadMessageId: Long, val lastReadSentAt: String)
/**
 * Stan pisania zgłoszony przez uczestnika rozmowy.
 *
 * @property chatId identyfikator rozmowy.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class ChatTypingDto(val chatId: Long, val userId: Long, val username: String?, val typing: Boolean)
