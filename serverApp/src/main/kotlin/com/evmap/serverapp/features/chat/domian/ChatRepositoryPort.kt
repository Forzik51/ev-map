package com.evmap.serverapp.features.chat.domian

import java.time.OffsetDateTime
import java.util.UUID

/** Kontrakt warstwy domenowej do zapisu i aktualizacji rozmów i wiadomości. */
interface ChatRepositoryPort {
    /**
     * Zapisuje rozmowę grupową i jej uczestników.
     *
     * @return identyfikator nowej rozmowy.
     * @param creatorUserId identyfikator twórcy rozmowy.
     * @param participantUserIds identyfikatory uczestników rozmowy.
     */
    fun save(chat: Chat, creatorUserId: Long, participantUserIds: List<Long>): Long
    /**
     * Otwiera lub zakłada rozmowę bezpośrednią dla wskazanej pary użytkowników.
     *
     * @param userId identyfikator konta użytkownika.
     * @param peerId identyfikator rozmówcy.
     */
    fun openDirect(userId: Long, peerId: Long): Long
    /**
     * Dodaje użytkownika do rozmowy grupowej.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun addUser(chatId: Long, userId: Long)
    /**
     * Usuwa uczestnika ze wskazanej rozmowy grupowej.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun removeUser(chatId: Long, userId: Long)
    /**
     * Zapisuje zaktualizowaną nazwę wskazanego zasobu.
     *
     * @param chatId identyfikator rozmowy.
     */
    fun changeName(chatId: Long, name: String)
    /**
     * Usuwa wskazaną rozmowę i powiązane dane.
     *
     * @param chatId identyfikator rozmowy.
     */
    fun delete(chatId: Long)
    /**
     * Zapisuje prywatną zmianę widoczności rozmowy dla wskazanego uczestnika.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun hide(chatId: Long, userId: Long)
    /**
     * Przekazuje treść wiadomości i identyfikator klienta do zapisania w rozmowie.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     * @param clientMessageId identyfikator operacji klienta pozwalający rozpoznać ponowienie wysyłki.
     */
    fun sendMessage(chatId: Long, userId: Long, message: String, clientMessageId: UUID?, attachment: ChatAttachment?): ChatMessage
    /**
     * Próbuje przesunąć kursor odczytu uczestnika do nowszej wiadomości.
     *
     * @return czas wiadomości po zmianie kursora albo null, gdy nie przesunięto go do przodu.
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     * @param lastReadMessageId identyfikator ostatniej odczytanej wiadomości.
     */
    fun markRead(chatId: Long, userId: Long, lastReadMessageId: Long): OffsetDateTime?
    /**
     * Sprawdza, czy wskazane konto jest właścicielem zasobu.
     *
     * @param chatId identyfikator rozmowy.
     * @param userId identyfikator konta użytkownika.
     */
    fun isOwner(chatId: Long, userId: Long): Boolean
}
