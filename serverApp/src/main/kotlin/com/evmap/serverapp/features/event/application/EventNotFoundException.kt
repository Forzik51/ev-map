package com.evmap.serverapp.features.event.application

/** Sygnalizuje brak zasobu podczas odczytu wydarzeń i ich danych powiązanych. */
class EventNotFoundException(id: Long) : RuntimeException("Event $id not found")
