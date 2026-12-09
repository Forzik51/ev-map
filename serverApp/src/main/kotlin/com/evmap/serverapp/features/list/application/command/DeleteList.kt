package com.evmap.serverapp.features.list.application.command

import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa prywatną listę i jej powiązania z wydarzeniami. */
@Service
class DeleteList(
    private val repo: ListRepositoryPort,
) {
    /**
     * Usuwa prywatną listę i jej powiązania z wydarzeniami.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun handle(listId: Long) {
        repo.delete(listId)
    }
}
