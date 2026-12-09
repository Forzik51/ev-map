package com.evmap.serverapp.features.chat.application

/**
 * Sygnalizuje brak uprawnień użytkownika do odczytu lub zmiany rozmowy.
 *
 * @param chatId identyfikator rozmowy.
 */
class ChatAccessDeniedException(chatId: Long) : RuntimeException("Access denied to chat $chatId")
