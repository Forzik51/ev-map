package com.evmap.serverapp.features.event.api

import com.evmap.serverapp.features.event.api.controller.EventController
import com.evmap.serverapp.features.event.api.controller.EventPhotoController
import com.evmap.serverapp.features.event.application.EventNotFoundException
import com.evmap.serverapp.features.event.application.EventPhotoNotFoundException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Tłumaczy wyjątki obszaru wydarzeń, ocen, komentarzy i zdjęć na odpowiedzi HTTP używane przez klienta. */
@RestControllerAdvice(assignableTypes = [EventController::class, EventPhotoController::class])
class EventApiExceptionHandler {
    /** Zwraca odpowiedź HTTP o braku wskazanego wydarzenia. */
    @ExceptionHandler(EventNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleEventNotFound(ex: EventNotFoundException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Event not found"))

    /** Zwraca odpowiedź HTTP o braku wskazanego zdjęcia wydarzenia. */
    @ExceptionHandler(EventPhotoNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleEventPhotoNotFound(ex: EventPhotoNotFoundException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Event photo not found"))

    /** Przekształca niedozwolone wartości argumentów w odpowiedź walidacyjną API. */
    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgument(ex: IllegalArgumentException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Invalid request"))
}
