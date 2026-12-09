package com.evmap.serverapp.features.chat.api.controller

import com.evmap.serverapp.features.chat.api.dto.ViewMessage
import com.evmap.serverapp.features.chat.api.dto.ViewReadEvent
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener

/** Publikuje zapisane wiadomości i potwierdzenia odczytu do subskrybentów rozmowy. */
@Component
class ChatBroadcast(private val messaging: SimpMessagingTemplate) {
    /** Przekazuje zdarzenie wiadomości rozmowy. */
    @TransactionalEventListener
    fun message(event: ViewMessage) = messaging.convertAndSend("/topic/chats/${event.chatId}/messages", event)

    /** Publikuje potwierdzenie odczytu do subskrybentów rozmowy. */
    @TransactionalEventListener
    fun read(event: ViewReadEvent) = messaging.convertAndSend("/topic/chats/${event.chatId}/read", event)
}
