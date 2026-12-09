package com.evmap.serverapp.features.chat.api

import com.evmap.serverapp.features.chat.api.controller.ChatController
import com.evmap.serverapp.features.chat.application.ChatAccessDeniedException
import com.evmap.serverapp.features.chat.application.ChatNotFoundException
import com.evmap.serverapp.features.user.application.UserNotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Tłumaczy wyjątki obszaru rozmów, wiadomości i załączników na odpowiedzi HTTP używane przez klienta. */
@RestControllerAdvice(assignableTypes = [ChatController::class])
class ChatApiExceptionHandler {
    /** Przekształca brak zasobu rozmowy w odpowiedź HTTP 404. */
    @ExceptionHandler(ChatNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(ex: ChatNotFoundException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Chat not found"))

    /** Mapuje brak dostępu do rozmowy na odpowiedź HTTP o odmowie dostępu. */
    @ExceptionHandler(ChatAccessDeniedException::class)
    @ResponseStatus(HttpStatus.FORBIDDEN)
    fun handleAccessDenied(ex: ChatAccessDeniedException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Chat access denied"))

    /** Przekształca naruszenie spójności danych w kontrolowaną odpowiedź API. */
    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDataIntegrity(): Map<String, String> = mapOf("message" to "Invalid chat payload")

    /** Zwraca odpowiedź o braku wskazanego konta. */
    @ExceptionHandler(UserNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleUserNotFound(): Map<String, String> = mapOf("message" to "Recipient not found")

    /** Zwraca klientowi błąd walidacji operacji rozmowy. */
    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalid(ex: IllegalArgumentException): Map<String, String> = mapOf("message" to (ex.message ?: "Invalid chat payload"))
}
