package com.evmap.mobileapp.core.data.session

import android.content.Context
import android.util.Base64
import android.util.Log
import com.evmap.mobileapp.core.data.dto.AuthResponse
import dagger.hilt.android.qualifiers.ApplicationContext
import kotlinx.coroutines.flow.MutableStateFlow
import kotlinx.coroutines.flow.asStateFlow
import org.json.JSONObject
import java.util.UUID
import javax.inject.Inject
import javax.inject.Singleton

/**
 * Lokalny zapis tokenów sesji, czasu wygaśnięcia i tożsamości zalogowanego użytkownika.
 *
 * @property refreshToken token służący do odnowienia lub unieważnienia sesji.
 * @property userId identyfikator konta użytkownika.
 * @property username nazwa użytkownika.
 */
data class AuthSession(
    val accessToken: String,
    val refreshToken: String,
    val tokenType: String,
    val expiresAtMillis: Long,
    val userId: Long,
    val username: String,
    internal val loginId: UUID = UUID.randomUUID(),
) {
    val isAdmin: Boolean
        get() = role == "ADMIN"

    val role: String
        get() = accessToken.roleClaim() ?: "USER"
}

/** Przechowuje szyfrowaną sesję i atomowo aktualizuje stan obserwowany przez aplikację. */
@Singleton
class TokenStore @Inject constructor(
    @ApplicationContext context: Context,
) {
    private val prefs = context.getSharedPreferences("evmap_auth", Context.MODE_PRIVATE)
    private val storage = SessionStorage(context)
    private val current = MutableStateFlow(restore())
    val sessions = current.asStateFlow()

    /** Odtwarza sesję z magazynu i obsługuje migrację wcześniejszego formatu zapisu. */
    private fun restore(): AuthSession? {
        val restored = try {
            storage.read()?.let(::JSONObject)?.toSession()
        } catch (_: Exception) {
            runCatching(storage::clear)
            null
        }
        if (restored != null) {
            if (prefs.contains(KEY_ACCESS_TOKEN)) prefs.edit().clear().commit()
            return restored
        }
        val legacy = legacySession() ?: return null
        return try {
            storage.write(legacy.toJson())
            prefs.edit().clear().commit()
            legacy
        } catch (_: Exception) {
            prefs.edit().clear().commit()
            null
        }
    }

    /** Odczytuje poprzedni format danych sesji na potrzeby migracji zapisu. */
    private fun legacySession(): AuthSession? {
        val accessToken = prefs.getString(KEY_ACCESS_TOKEN, null) ?: return null
        val refreshToken = prefs.getString(KEY_REFRESH_TOKEN, null) ?: return null
        return AuthSession(
            accessToken = accessToken,
            refreshToken = refreshToken,
            tokenType = prefs.getString(KEY_TOKEN_TYPE, "Bearer") ?: "Bearer",
            expiresAtMillis = prefs.getLong(KEY_EXPIRES_AT, 0L),
            userId = prefs.getLong(KEY_USER_ID, 0L),
            username = prefs.getString(KEY_USERNAME, "") ?: "",
        )
    }

    /** Zwraca bieżącą migawkę sesji aplikacji. */
    fun session(): AuthSession? = current.value
    /** Zwraca aktualny token dostępu lub brak wartości, gdy sesja nie istnieje. */
    fun accessToken(): String? = session()?.accessToken

    /** Zwraca zapisany token odświeżania bieżącej sesji. */
    fun refreshToken(): String? = session()?.refreshToken

    /** Sprawdza, czy aplikacja ma bieżącą sesję. */
    fun isLoggedIn(): Boolean = session() != null

    /** Określa, czy bieżąca sesja ma rolę administratora. */
    fun isAdmin(): Boolean = session()?.isAdmin == true

    /** Zapisuje dane sesji w szyfrowanym magazynie i publikuje jej stan. */
    @Synchronized
    fun save(response: AuthResponse) {
        save(response.toSession())
    }

    /** Podmienia sesję po odświeżeniu, jeśli odczytany przed żądaniem token nadal należy do bieżącej sesji. */
    @Synchronized
    internal fun replaceIfCurrent(expected: AuthSession, response: AuthResponse): Boolean {
        val active = current.value ?: return false
        if (active.loginId != expected.loginId || active.refreshToken != expected.refreshToken ||
            active.userId != response.userId) return false
        save(response.toSession().copy(loginId = active.loginId,
            username = if (active.username == expected.username) response.username else active.username))
        return true
    }

    /**
     * Aktualizuje nazwę użytkownika w lokalnej sesji po zmianie profilu.
     *
     * @param userId identyfikator konta użytkownika.
     * @param username nazwa użytkownika.
     */
    @Synchronized
    fun updateUsername(userId: Long, username: String) {
        val active = session() ?: return
        if (active.userId == userId && active.username != username) {
            save(active.copy(username = username))
        }
    }

    /** Usuwa lokalną sesję i powiadamia obserwujące ją ekrany. */
    fun clear() { takeAndClear() }

    /** Zwraca dotychczasową sesję i atomowo usuwa ją z lokalnego zapisu. */
    @Synchronized
    internal fun takeAndClear(): AuthSession? {
        val active = current.value
        current.value = null
        runCatching(storage::clear).onFailure { Log.w("TokenStore", "Could not clear session storage") }
        if (prefs.contains(KEY_ACCESS_TOKEN)) prefs.edit().clear().commit()
        return active
    }

    /** Usuwa tylko sesję odpowiadającą tokenowi użytemu przez nieudane żądanie. */
    @Synchronized
    internal fun clearIfCurrent(expected: AuthSession) {
        val active = current.value ?: return
        if (active.loginId == expected.loginId && active.refreshToken == expected.refreshToken) clear()
    }

    /** Zapisuje dane sesji w szyfrowanym magazynie i publikuje jej stan. */
    private fun save(session: AuthSession) {
        storage.write(session.toJson())
        current.value = session
    }

    /** Przechowuje deklaracje powiązane z typem [TokenStore]. */
    private companion object {
        const val KEY_ACCESS_TOKEN = "access_token"
        const val KEY_REFRESH_TOKEN = "refresh_token"
        const val KEY_TOKEN_TYPE = "token_type"
        const val KEY_EXPIRES_AT = "expires_at"
        const val KEY_USER_ID = "user_id"
        const val KEY_USERNAME = "username"
    }

    /** Koduje stan lub model w postaci JSON. */
    private fun AuthSession.toJson(): String = JSONObject()
        .put(KEY_ACCESS_TOKEN, accessToken)
        .put(KEY_REFRESH_TOKEN, refreshToken)
        .put(KEY_TOKEN_TYPE, tokenType)
        .put(KEY_EXPIRES_AT, expiresAtMillis)
        .put(KEY_USER_ID, userId)
        .put(KEY_USERNAME, username)
        .toString()

    /** Odtwarza lokalną reprezentację sesji z danych wejściowych. */
    private fun JSONObject.toSession() = AuthSession(
        getString(KEY_ACCESS_TOKEN), getString(KEY_REFRESH_TOKEN), getString(KEY_TOKEN_TYPE),
        getLong(KEY_EXPIRES_AT), getLong(KEY_USER_ID), getString(KEY_USERNAME),
    )

    /** Odtwarza lokalną reprezentację sesji z danych wejściowych. */
    private fun AuthResponse.toSession() = AuthSession(
        accessToken, refreshToken, tokenType, System.currentTimeMillis() + expiresInSeconds * 1000,
        userId, username,
    )
}

/** Odczytuje rolę z zawartości tokenu na potrzeby prezentacji klienta. */
private fun String.roleClaim(): String? =
    runCatching {
        val payload = split(".").getOrNull(1) ?: return null
        val decoded = Base64.decode(payload, Base64.URL_SAFE or Base64.NO_WRAP or Base64.NO_PADDING)
        JSONObject(String(decoded, Charsets.UTF_8)).optString("role").takeIf { it.isNotBlank() }
    }.getOrNull()
