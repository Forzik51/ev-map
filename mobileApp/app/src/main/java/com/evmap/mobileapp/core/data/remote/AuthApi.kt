package com.evmap.mobileapp.core.data.remote

import com.evmap.mobileapp.core.data.dto.AuthResponse
import com.evmap.mobileapp.core.data.dto.LoginRequest
import com.evmap.mobileapp.core.data.dto.RefreshTokenRequest
import com.evmap.mobileapp.core.data.dto.RegisterRequest
import com.evmap.mobileapp.core.data.dto.ForgotPasswordRequest
import com.evmap.mobileapp.core.data.dto.ForgotPasswordResponse
import com.evmap.mobileapp.core.data.dto.VerifyPasswordCodeRequest
import com.evmap.mobileapp.core.data.dto.VerifyPasswordCodeResponse
import com.evmap.mobileapp.core.data.dto.ResetPasswordRequest
import retrofit2.Response
import retrofit2.http.Body
import retrofit2.http.POST

/** Kontrakt Retrofit dla logowania, rejestracji, sesji i odzyskiwania hasła. */
interface AuthApi {
    /** Wysyła żądanie rozpoczęcia odzyskiwania hasła. */
    @POST("api/auth/password/forgot")
    suspend fun forgotPassword(@Body request: ForgotPasswordRequest): ForgotPasswordResponse

    /** Przesyła identyfikator żądania i otrzymany kod do weryfikacji. */
    @POST("api/auth/password/verify")
    suspend fun verifyPasswordCode(@Body request: VerifyPasswordCodeRequest): VerifyPasswordCodeResponse

    /** Przesyła token odzyskiwania i nowe hasło do zmiany po stronie serwera. */
    @POST("api/auth/password/reset")
    suspend fun resetPassword(@Body request: ResetPasswordRequest)

    /** Uwierzytelnia dane logowania i pobiera dane sesji. */
    @POST("api/auth/login")
    suspend fun login(@Body request: LoginRequest): AuthResponse

    /** Przekazuje dane nowego konta do rejestracji. */
    @POST("api/auth/register")
    suspend fun register(@Body request: RegisterRequest): AuthResponse

    /** Zleca wymianę dotychczasowego tokenu odświeżania na nową parę tokenów. */
    @POST("api/auth/refresh")
    suspend fun refresh(@Body request: RefreshTokenRequest): AuthResponse

    /** Kończy sesję użytkownika i inicjuje unieważnienie tokenu odświeżania. */
    @POST("api/auth/logout")
    suspend fun logout(@Body request: RefreshTokenRequest): Response<Unit>
}
