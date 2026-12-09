package com.evmap.serverapp.features.map.api

import com.evmap.serverapp.features.map.api.controller.MapController
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Tłumaczy wyjątki obszaru danych przestrzennych wydarzeń na odpowiedzi HTTP używane przez klienta. */
@RestControllerAdvice(assignableTypes = [MapController::class])
class MapApiExceptionHandler {
    /** Przekształca niedozwolone wartości argumentów w odpowiedź walidacyjną API. */
    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleIllegalArgument(ex: IllegalArgumentException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Invalid request"))
}
