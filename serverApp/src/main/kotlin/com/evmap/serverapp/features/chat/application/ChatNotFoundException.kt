package com.evmap.serverapp.features.chat.application

/** Sygnalizuje brak zasobu podczas odczytu rozmów i wiadomości. */
class ChatNotFoundException(id: Long) : RuntimeException("Chat $id not found")
