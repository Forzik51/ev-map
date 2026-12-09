package com.evmap.serverapp.shared.security

import com.evmap.serverapp.features.auth.application.PasswordChangedEvent
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener
import org.springframework.web.socket.CloseStatus
import org.springframework.web.socket.WebSocketSession
import java.util.concurrent.ConcurrentHashMap

/** Rejestr aktywnych połączeń potrzebny do zamykania sesji po odwołaniu dostępu. */
@Component
class WebSocketSessions {
    private val sessions = ConcurrentHashMap<String, WebSocketSession>()
    private val identities = ConcurrentHashMap<String, Pair<Long, String>>()

    /** Potwierdza rozpoczęcie testowego połączenia. */
    fun opened(session: WebSocketSession) { sessions[session.id] = session }
    /** Sprawdza, czy testowe połączenie zostało zamknięte. */
    fun closed(sessionId: String) { sessions.remove(sessionId); identities.remove(sessionId) }
    /**
     * Przygotowuje żądanie testowe wykonywane w kontekście uwierzytelnionego konta.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun authenticated(sessionId: String, userId: Long, token: String) { identities[sessionId] = userId to token }
    /** Odczytuje token z odpowiedzi uwierzytelnienia przygotowanej dla testu. */
    fun token(sessionId: String?): String? = sessionId?.let { identities[it]?.second }

    /** Odwołuje ważność wskazanej sesji lub tokenu. */
    fun revoke(sessionId: String?) {
        if (sessionId == null) return
        identities.remove(sessionId)
        val session = sessions.remove(sessionId)
        runCatching { session?.close(CloseStatus.POLICY_VIOLATION) }
    }

    /** Zamyka aktywne połączenia użytkownika po zmianie wersji uwierzytelnienia. */
    @TransactionalEventListener
    fun passwordChanged(event: PasswordChangedEvent) {
        identities.entries.filter { it.value.first == event.userId }.forEach { revoke(it.key) }
    }
}
