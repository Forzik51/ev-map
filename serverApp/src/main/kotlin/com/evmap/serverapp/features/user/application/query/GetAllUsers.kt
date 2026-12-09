package com.evmap.serverapp.features.user.application.query

import com.evmap.serverapp.features.user.api.dto.ViewPublicUser
import com.evmap.serverapp.features.user.infra.read.UserReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera listę publicznych profili. */
@Service
class GetAllUsers(
    private val readRepo: UserReadRepository,
) {
    /** Pobiera listę publicznych profili. */
    fun handle(): List<ViewPublicUser> = readRepo.findAllPublic()
}
