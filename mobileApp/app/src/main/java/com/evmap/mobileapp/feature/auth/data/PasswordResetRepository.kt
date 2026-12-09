package com.evmap.mobileapp.feature.auth.data

import com.evmap.mobileapp.core.data.dto.*
import com.evmap.mobileapp.core.data.remote.AuthApi
import com.evmap.mobileapp.core.data.session.TokenStore
import com.squareup.moshi.Moshi
import dagger.Binds
import dagger.Module
import dagger.hilt.InstallIn
import dagger.hilt.components.SingletonComponent
import kotlinx.coroutines.CancellationException
import retrofit2.HttpException
import javax.inject.Inject
import javax.inject.Named
import javax.inject.Singleton

/** Kontrakt klienta dla żądania kodu, weryfikacji i ustawienia nowego hasła. */
interface PasswordResetGateway {
    /**
     * Rozpoczyna odzyskiwanie hasła przez żądanie przesłania kodu.
     *
     * @param email adres poczty elektronicznej konta.
     */
    suspend fun requestCode(email: String): Result<ForgotPasswordResponse>
    /**
     * Sprawdza kod odzyskiwania i pobiera uprawnienie do ustawienia nowego hasła.
     *
     * @param requestId identyfikator żądania weryfikacji.
     * @param code kod weryfikacyjny przekazany przez użytkownika.
     */
    suspend fun verifyCode(requestId: String, code: String): Result<VerifyPasswordCodeResponse>
    /** Przesyła token odzyskiwania i nowe hasło do zmiany po stronie serwera. */
    suspend fun resetPassword(token: String, password: String): Result<Unit>
}

/**
 * Treść błędu API odzyskiwania, obejmująca kod i wskazówki do ponowienia.
 *
 * @property code kod weryfikacyjny przekazany przez użytkownika.
 * @property retryAfterSeconds minimalny czas oczekiwania na następne żądanie w sekundach.
 */
data class PasswordResetApiError(val code: String? = null, val message: String? = null, val retryAfterSeconds: Long? = null)
/**
 * Przenosi zmapowaną przyczynę niepowodzenia odzyskiwania do modelu widoku.
 *
 * @property code kod weryfikacyjny przekazany przez użytkownika.
 * @property retryAfterSeconds minimalny czas oczekiwania na następne żądanie w sekundach.
 */
class PasswordResetFailure(val code: String?, val retryAfterSeconds: Long?, message: String) : RuntimeException(message)

/** Łączy klienta z API w zakresie uwierzytelniania i odzyskiwania hasła. */
@Singleton
class PasswordResetRepository @Inject constructor(
    // Recovery must work even when a previously stored access token is expired or revoked.
    @Named("refreshAuthApi") private val api: AuthApi,
    private val tokenStore: TokenStore,
    moshi: Moshi,
) : PasswordResetGateway {
    private val errorAdapter = moshi.adapter(PasswordResetApiError::class.java)

    /**
     * Rozpoczyna odzyskiwanie hasła przez żądanie przesłania kodu.
     *
     * @param email adres poczty elektronicznej konta.
     */
    override suspend fun requestCode(email: String) = call { api.forgotPassword(ForgotPasswordRequest(email)) }
    /**
     * Sprawdza kod odzyskiwania i pobiera uprawnienie do ustawienia nowego hasła.
     *
     * @param requestId identyfikator żądania weryfikacji.
     * @param code kod weryfikacyjny przekazany przez użytkownika.
     */
    override suspend fun verifyCode(requestId: String, code: String) =
        call { api.verifyPasswordCode(VerifyPasswordCodeRequest(requestId, code)) }
    /** Przesyła token odzyskiwania i nowe hasło do zmiany po stronie serwera. */
    override suspend fun resetPassword(token: String, password: String) = call {
        api.resetPassword(ResetPasswordRequest(token, password))
        tokenStore.clear()
    }

    /** Wykonuje żądanie sesji i zwraca wynik operacji do warstwy wywołującej. */
    private suspend fun <T> call(block: suspend () -> T): Result<T> = try {
        Result.success(block())
    } catch (ex: CancellationException) {
        throw ex
    } catch (ex: HttpException) {
        val error = runCatching { ex.response()?.errorBody()?.string()?.let(errorAdapter::fromJson) }.getOrNull()
        val retry = error?.retryAfterSeconds ?: ex.response()?.headers()?.get("Retry-After")?.toLongOrNull()
        Result.failure(PasswordResetFailure(error?.code, retry, when (ex.code()) {
            429 -> "Too many requests. Please wait before trying again."
            400 -> error?.message ?: "Check the entered data."
            else -> "Could not complete password recovery. Please try again."
        }))
    } catch (ex: Exception) {
        Result.failure(PasswordResetFailure(null, null, "Connection failed. Check your network and try again."))
    }
}

/** Wiąże implementację repozytorium z kontraktem odzyskiwania w grafie zależności. */
@Module
@InstallIn(SingletonComponent::class)
abstract class PasswordResetModule {
    /** Udostępnia repozytorium jako implementację kontraktu odzyskiwania hasła. */
    @Binds
    abstract fun gateway(repository: PasswordResetRepository): PasswordResetGateway
}
