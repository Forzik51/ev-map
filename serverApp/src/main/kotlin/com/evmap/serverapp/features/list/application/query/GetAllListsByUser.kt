package com.evmap.serverapp.features.list.application.query

import com.evmap.serverapp.features.list.api.dto.ViewList
import com.evmap.serverapp.features.list.infra.read.ListReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera prywatne listy wskazanego użytkownika. */
@Service
class GetAllListsByUser(
    private val readRepo: ListReadRepository,
) {
    /**
     * Pobiera prywatne listy wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long): List<ViewList> = readRepo.findAllByUserId(userId)
}
