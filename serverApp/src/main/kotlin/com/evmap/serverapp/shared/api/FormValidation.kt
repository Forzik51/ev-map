package com.evmap.serverapp.shared.api

import org.springframework.core.Ordered
import org.springframework.core.annotation.Order
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.http.converter.HttpMessageNotReadableException

/** Przenosi błędy walidacji przypisane do konkretnych pól formularza. */
class FormValidationException(val fields: Map<String,String>) : IllegalArgumentException("Перевірте заповнені поля")

/** Przekształca wyjątki walidacji formularzy w odpowiedzi z błędami przypisanymi do pól. */
@Order(Ordered.HIGHEST_PRECEDENCE)
@RestControllerAdvice
class FormValidationAdvice {
    /** Obsługuje odpowiedź podstawioną na potrzeby niestandardowej gałęzi scenariusza testowego. */
    @ExceptionHandler(FormValidationException::class)
    fun custom(ex: FormValidationException) = ResponseEntity.badRequest().body(mapOf("code" to "VALIDATION_ERROR", "message" to ex.message, "fieldErrors" to ex.fields))

    /** Buduje odpowiedź przedstawiającą niepoprawne dane żądania. */
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun invalid(ex: MethodArgumentNotValidException) = ResponseEntity.badRequest().body(mapOf("code" to "VALIDATION_ERROR", "message" to "Перевірте заповнені поля", "fieldErrors" to ex.bindingResult.fieldErrors.associate { it.field.removePrefix("user.") to (it.defaultMessage ?: "Некоректне значення") }))

    /** Tworzy stan testowy symulujący nieczytelne dane zapisanej sesji. */
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun unreadable() = ResponseEntity.status(HttpStatus.BAD_REQUEST).body(mapOf("code" to "INVALID_REQUEST", "message" to "Перевірте формат дат і заповнення полів"))
}
