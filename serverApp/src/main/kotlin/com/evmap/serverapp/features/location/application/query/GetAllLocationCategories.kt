package com.evmap.serverapp.features.location.application.query

import com.evmap.serverapp.features.location.api.dto.ViewLocationCategory
import com.evmap.serverapp.features.location.infra.read.LocationReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera słownik kategorii lokalizacji. */
@Service
class GetAllLocationCategories(
    private val readRepo: LocationReadRepository,
) {
    /** Pobiera słownik kategorii lokalizacji. */
    fun handle(): List<ViewLocationCategory> = readRepo.findAllCategories()
}
