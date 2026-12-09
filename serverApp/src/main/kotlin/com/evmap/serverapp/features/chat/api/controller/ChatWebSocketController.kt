package com.evmap.serverapp.features.chat.api.controller

import com.evmap.serverapp.features.chat.api.dto.MarkChatReadRequest
import com.evmap.serverapp.features.chat.api.dto.SendMessageRequest
import com.evmap.serverapp.features.chat.api.dto.TypingEventRequest
import com.evmap.serverapp.features.chat.api.dto.ViewTypingEvent
import com.evmap.serverapp.features.chat.application.command.MarkChatRead
import com.evmap.serverapp.features.chat.application.command.SendMessage
import com.evmap.serverapp.shared.security.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.messaging.handler.annotation.DestinationVariable
import org.springframework.messaging.handler.annotation.MessageMapping
import org.springframework.messaging.handler.annotation.Payload
import org.springframework.messaging.simp.SimpMessagingTemplate
import org.springframework.security.core.Authentication
import org.springframework.stereotype.Controller

/** Przyjmuje polecenia STOMP uczestników rozmowy i przekazuje zdarzenia do rozgłaszania. */
@Controller
class ChatWebSocketController(
    private val sendMessage: SendMessage,
    private val markChatRead: MarkChatRead,
    private val messagingTemplate: SimpMessagingTemplate,
    private val currentUserProvider: CurrentUserProvider,
) {
    /**
     * Przekazuje wiadomość do wysłania w kontekście rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    @MessageMapping("/chats/{chatId}/messages")
    fun send(
        @DestinationVariable chatId: Long,
        @Valid @Payload request: SendMessageRequest,
        authentication: Authentication,
    ) {
        val currentUser = currentUserProvider.fromAuthentication(authentication)
        sendMessage.handle(chatId, currentUser.id, request.text, request.clientMessageId)
    }

    /**
     * Przekazuje zmianę stanu pisania w kontekście rozmowy.
     *
     * @param chatId identyfikator rozmowy.
     */
    @MessageMapping("/chats/{chatId}/typing")
    fun typing(
        @DestinationVariable chatId: Long,
        @Payload request: TypingEventRequest,
        authentication: Authentication,
    ) {
        val currentUser = currentUserProvider.fromAuthentication(authentication)
        messagingTemplate.convertAndSend(
            "/topic/chats/$chatId/typing",
            ViewTypingEvent(
                chatId = chatId,
                userId = currentUser.id,
                username = currentUser.username,
                typing = request.typing,
            ),
        )
    }

    /**
     * Przyjmuje polecenie potwierdzenia odczytu i zawiadamia uczestników o zmianie kursora.
     *
     * @param chatId identyfikator rozmowy.
     */
    @MessageMapping("/chats/{chatId}/read")
    fun read(
        @DestinationVariable chatId: Long,
        @Valid @Payload request: MarkChatReadRequest,
        authentication: Authentication,
    ) {
        val currentUser = currentUserProvider.fromAuthentication(authentication)
        markChatRead.handle(chatId, currentUser.id, request.lastReadMessageId)
    }
}
