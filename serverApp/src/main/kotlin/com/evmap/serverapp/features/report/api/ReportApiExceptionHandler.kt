package com.evmap.serverapp.features.report.api

import com.evmap.serverapp.features.report.api.controller.ReportController
import com.evmap.serverapp.features.report.application.InvalidReportException
import com.evmap.serverapp.features.report.application.ReportConflictException
import com.evmap.serverapp.features.report.application.ReportNotFoundException
import org.springframework.dao.DataIntegrityViolationException
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

/** Tłumaczy wyjątki obszaru zgłaszania wydarzeń i moderacji na odpowiedzi HTTP używane przez klienta. */
@RestControllerAdvice(assignableTypes = [ReportController::class])
class ReportApiExceptionHandler {
    /** Przekształca brak zasobu zgłoszenia w odpowiedź HTTP 404. */
    @ExceptionHandler(ReportNotFoundException::class)
    @ResponseStatus(HttpStatus.NOT_FOUND)
    fun handleNotFound(ex: ReportNotFoundException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Report not found"))

    /** Zwraca klientowi błąd walidacji operacji zgłoszenia. */
    @ExceptionHandler(InvalidReportException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleInvalid(ex: InvalidReportException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Invalid report payload"))

    /** Zamienia konflikt stanu lub danych na odpowiedź HTTP dla klienta. */
    @ExceptionHandler(ReportConflictException::class)
    @ResponseStatus(HttpStatus.CONFLICT)
    fun handleConflict(ex: ReportConflictException): Map<String, String> =
        mapOf("message" to (ex.message ?: "Report has already been reviewed"))

    /** Przekształca naruszenie spójności danych w kontrolowaną odpowiedź API. */
    @ExceptionHandler(DataIntegrityViolationException::class)
    @ResponseStatus(HttpStatus.BAD_REQUEST)
    fun handleDataIntegrity(): Map<String, String> = mapOf("message" to "Invalid report payload")
}
