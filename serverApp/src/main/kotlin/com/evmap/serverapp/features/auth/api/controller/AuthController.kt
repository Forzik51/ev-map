package com.evmap.serverapp.features.auth.api.controller

import com.evmap.serverapp.features.auth.api.dto.AuthResponse
import com.evmap.serverapp.features.auth.api.dto.LoginRequest
import com.evmap.serverapp.features.auth.api.dto.RefreshTokenRequest
import com.evmap.serverapp.features.auth.api.dto.RegisterRequest
import com.evmap.serverapp.features.auth.application.AuthService
import com.evmap.serverapp.features.auth.application.PasswordResetService
import com.evmap.serverapp.features.auth.api.dto.ForgotPasswordRequest
import com.evmap.serverapp.features.auth.api.dto.ForgotPasswordResponse
import com.evmap.serverapp.features.auth.api.dto.VerifyPasswordCodeRequest
import com.evmap.serverapp.features.auth.api.dto.VerifyPasswordCodeResponse
import com.evmap.serverapp.features.auth.api.dto.ResetPasswordRequest
import jakarta.servlet.http.HttpServletRequest
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/** Udostępnia operacje uwierzytelniania i odzyskiwania hasła przez API HTTP. */
@RestController
@RequestMapping("/api/auth")
class AuthController(
    private val authService: AuthService,
    private val passwordReset: PasswordResetService,
) {
    /** Przyjmuje żądanie rozpoczęcia procesu odzyskiwania hasła. */
    @PostMapping("/password/forgot")
    @ResponseStatus(HttpStatus.ACCEPTED)
    fun forgot(@Valid @RequestBody request: ForgotPasswordRequest, servletRequest: HttpServletRequest): ForgotPasswordResponse =
        passwordReset.forgot(request, servletRequest.remoteAddr)

    /** Weryfikuje poprawność kodu i powiązanie z żądaniem odzyskiwania. */
    @PostMapping("/password/verify")
    fun verify(@Valid @RequestBody request: VerifyPasswordCodeRequest): VerifyPasswordCodeResponse = passwordReset.verify(request)

    /** Kończy odzyskiwanie hasła po sprawdzeniu uprawnienia do jego zmiany. */
    @PostMapping("/password/reset")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun reset(@Valid @RequestBody request: ResetPasswordRequest) = passwordReset.reset(request)

    /** Przekazuje dane nowego konta do rejestracji. */
    @PostMapping("/register")
    @ResponseStatus(HttpStatus.CREATED)
    fun register(@Valid @RequestBody request: RegisterRequest): AuthResponse = authService.register(request)

    /** Przyjmuje dane logowania i zwraca nową sesję po ich weryfikacji. */
    @PostMapping("/login")
    fun login(@Valid @RequestBody request: LoginRequest): AuthResponse = authService.login(request)

    /** Przyjmuje token odświeżania i zwraca nową parę tokenów sesji. */
    @PostMapping("/refresh")
    fun refresh(@Valid @RequestBody request: RefreshTokenRequest): AuthResponse = authService.refresh(request)

    /** Kończy sesję użytkownika i inicjuje unieważnienie tokenu odświeżania. */
    @PostMapping("/logout")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun logout(@Valid @RequestBody request: RefreshTokenRequest) {
        authService.logout(request)
    }
}
