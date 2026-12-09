package com.evmap.serverapp.features.list.application.command

import com.evmap.serverapp.features.list.api.dto.CreateList as CreateListRequest
import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import com.evmap.serverapp.features.list.domian.UserList
import com.evmap.serverapp.features.list.domian.validatedListName
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Tworzy prywatną listę dla wskazanego właściciela. */
@Service
class CreateList(private val repo: ListRepositoryPort) {
    /**
     * Tworzy prywatną listę dla wskazanego właściciela.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(dto: CreateListRequest, userId: Long): Long =
        repo.save(
            UserList(
                name = validatedListName(dto.name),
                userId = userId,
            )
        )
}
