package com.evmap.serverapp.features.list.application.command

import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import com.evmap.serverapp.features.list.domian.validatedListName
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Sprawdza i zmienia nazwę zapisanej listy. */
@Service
class ChangeListName(
    private val repo: ListRepositoryPort,
) {
    /**
     * Sprawdza i zmienia nazwę zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun handle(listId: Long, name: String) {
        repo.changeName(listId, validatedListName(name))
    }
}
