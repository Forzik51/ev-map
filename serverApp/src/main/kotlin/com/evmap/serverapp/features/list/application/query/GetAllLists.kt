package com.evmap.serverapp.features.list.application.query

import com.evmap.serverapp.features.list.api.dto.ViewList
import com.evmap.serverapp.features.list.infra.read.ListReadRepository
import org.springframework.stereotype.Service

/**
 * Przypadek użycia warstwy aplikacji. Pobiera zestawienie prywatnych list na potrzeby dostępu administracyjnego.
 */
@Service
class GetAllLists(
    private val readRepo: ListReadRepository,
) {
    /** Pobiera zestawienie prywatnych list na potrzeby dostępu administracyjnego. */
    fun handle(): List<ViewList> = readRepo.findAll()
}
