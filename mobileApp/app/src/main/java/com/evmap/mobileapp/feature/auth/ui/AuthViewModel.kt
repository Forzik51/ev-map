package com.evmap.mobileapp.feature.auth.ui

import androidx.lifecycle.ViewModel
import androidx.lifecycle.viewModelScope
import com.evmap.mobileapp.core.data.dto.CreateUserRequest
import com.evmap.mobileapp.core.data.remote.toUserMessage
import com.evmap.mobileapp.feature.auth.data.AuthRepository
import dagger.hilt.android.lifecycle.HiltViewModel
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.StateFlow
import kotlinx.coroutines.flow.update
import kotlinx.coroutines.launch
import javax.inject.Inject

/** Stan formularzy logowania i rejestracji z błędami pól oraz informacją o wyniku uwierzytelnienia. */
data class AuthUiState(
    val loading: Boolean = false,
    val fieldErrors: Map<String,String> = emptyMap(),
    val error: String? = null,
    val authenticatedUserId: Long? = null,
)

/** Obsługuje logowanie i rejestrację oraz udostępnia wynik formularzy ekranom Compose. */
@HiltViewModel
class AuthViewModel @Inject constructor(
    private val repository: AuthRepository,
) : ViewModel() {
    private val _state = MutableStateFlow(AuthUiState())
    val state: StateFlow<AuthUiState> = _state

    /**
     * Sprawdza podstawowe dane wejściowe, inicjuje logowanie i aktualizuje stan formularza odpowiedzią.
     *
     * @param usernameOrEmail nazwa użytkownika lub adres e-mail.
     * @param password hasło przekazywane w celu weryfikacji danych konta.
     */
    fun login(usernameOrEmail: String, password: String) {
        if (usernameOrEmail.isBlank() || password.isBlank()) {
            _state.update { it.copy(error = "Enter username/email and password") }
            return
        }

        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            repository.login(usernameOrEmail.trim(), password)
                .onSuccess { response ->
                    _state.value = AuthUiState(authenticatedUserId = response.userId)
                }
                .onFailure { error ->
                    val payload=runCatching { (error as? retrofit2.HttpException)?.response()?.errorBody()?.string()?.let { org.json.JSONObject(it) } }.getOrNull()
                    val fields=payload?.optJSONObject("fieldErrors")
                    _state.value = AuthUiState(error = if ((error as? retrofit2.HttpException)?.code() in listOf(429, 426)) error.toUserMessage() else payload?.optString("message")?.takeIf {it.isNotBlank()} ?: error.toUserMessage(),fieldErrors=fields?.keys()?.asSequence()?.associateWith {fields.optString(it)}.orEmpty())
                }
        }
    }

    /** Waliduje pola rejestracji i przekazuje poprawne dane do utworzenia sesji. */
    fun register(user: CreateUserRequest) {
        val validationErrors = user.validationErrors()
        if (validationErrors.isNotEmpty()) {
            _state.update { it.copy(error = "Check the highlighted fields",fieldErrors=validationErrors) }
            return
        }

        viewModelScope.launch {
            _state.value = AuthUiState(loading = true)
            repository.register(user)
                .onSuccess { response ->
                    _state.value = AuthUiState(authenticatedUserId = response.userId)
                }
                .onFailure { error ->
                    val payload=runCatching { (error as? retrofit2.HttpException)?.response()?.errorBody()?.string()?.let { org.json.JSONObject(it) } }.getOrNull()
                    val fields=payload?.optJSONObject("fieldErrors")
                    _state.value = AuthUiState(error = if ((error as? retrofit2.HttpException)?.code() in listOf(429, 426)) error.toUserMessage() else payload?.optString("message")?.takeIf {it.isNotBlank()} ?: error.toUserMessage(),fieldErrors=fields?.keys()?.asSequence()?.associateWith {fields.optString(it)}.orEmpty())
                }
        }
    }

    /** Czyści jednorazową informację o udanym uwierzytelnieniu po nawigacji. */
    fun consumeAuthenticated() {
        _state.update { it.copy(authenticatedUserId = null) }
    }

    /** Zbiera błędy walidacji formularza przed próbą zapisu. */
    private fun CreateUserRequest.validationErrors() = buildMap {
        if(name.trim().length !in 1..20) put("name","First name: 1 to 20 characters")
        if(surname.orEmpty().length>20) put("surname","Up to 20 characters")
        if(email.length>254 || !EMAIL_PATTERN.matches(email)) put("email","Enter a valid email address")
        if(!com.evmap.mobileapp.core.data.validation.validOptionalPhone(phone)) put("phone","Enter a valid phone number or leave this blank")
        if(dateOfBirth!=null && runCatching {java.time.LocalDate.parse(dateOfBirth).isAfter(java.time.LocalDate.now())}.getOrDefault(true)) put("dateOfBirth","Date of birth cannot be in the future")
        if(username.trim().length !in 1..20) put("username","Username: 1 to 20 characters")
        if(password.length<6 || password.toByteArray(Charsets.UTF_8).size>72 || password.isBlank()) put("password","At least 6 characters and up to 72 UTF-8 bytes")
    }

    /** Przechowuje deklaracje powiązane z typem [AuthViewModel]. */
    private companion object {
        val EMAIL_PATTERN = Regex("^[^@\\s]+@[^@\\s]+\\.[^@\\s]+$")
        val PHONE_PATTERN = Regex("^[+0-9 ()-]{7,15}$")
    }
}
