package com.evmap.serverapp.features.list.api

import com.evmap.serverapp.features.list.api.controller.ListController
import com.evmap.serverapp.features.list.application.ListNotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Tłumaczy wyjątki obszaru prywatnych list zapisanych wydarzeń na odpowiedzi HTTP używane przez klienta. */
@RestControllerAdvice(assignableTypes = [ListController::class])
class ListApiExceptionHandler {
    /** Przekształca brak zasobu listy w odpowiedź HTTP 404. */
    @ExceptionHandler(ListNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(ex: ListNotFoundException): Map<String, String> =
        mapOf("message" to (ex.message ?: "List not found"))

    /** Przekształca naruszenie spójności danych w kontrolowaną odpowiedź API. */
    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDataIntegrity(): Map<String, String> = mapOf("message" to "Invalid list payload")

    /** Przekształca niepoprawną nazwę listy w odpowiedź walidacyjną. */
    @ExceptionHandler(IllegalArgumentException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalidName(ex: IllegalArgumentException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Invalid list name"))
}
