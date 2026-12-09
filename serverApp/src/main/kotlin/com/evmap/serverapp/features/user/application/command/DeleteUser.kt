package com.evmap.serverapp.features.user.application.command

import com.evmap.serverapp.features.user.domian.UserRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa konto oraz obsługuje dane i pliki powiązane z tym użytkownikiem. */
@Service
class DeleteUser(
    private val repo: UserRepositoryPort,
) {
    /**
     * Usuwa konto oraz obsługuje dane i pliki powiązane z tym użytkownikiem.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long) {
        repo.delete(userId)
    }
}
