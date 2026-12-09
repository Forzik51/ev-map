package com.evmap.serverapp.features.user.application.query

import com.evmap.serverapp.features.user.api.dto.ViewUser
import com.evmap.serverapp.features.user.api.dto.ViewPublicUser
import com.evmap.serverapp.features.user.infra.read.UserReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera pełną albo publiczną reprezentację profilu konta. */
@Service
class GetUserById(
    private val readRepo: UserReadRepository,
) {
    /**
     * Pobiera pełną albo publiczną reprezentację profilu konta.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long): ViewUser = readRepo.findById(userId)
    /**
     * Zwraca widok profilu ograniczony do pól publicznych.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun publicProfile(userId: Long): ViewPublicUser = readRepo.findPublicById(userId)
}
