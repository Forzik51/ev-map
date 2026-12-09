package com.evmap.serverapp.features.location.api.controller

import com.evmap.serverapp.features.location.api.dto.ViewLocationCategory
import com.evmap.serverapp.features.location.application.query.GetAllLocationCategories
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.*
import com.evmap.serverapp.features.location.application.*
import com.evmap.serverapp.shared.security.CurrentUserProvider

/** Udostępnia operacje miejsc i geometrii wydarzeń przez API HTTP. */
@RestController
@RequestMapping("/api/locations")
class LocationController(
    private val getAllLocationCategories: GetAllLocationCategories,
    private val locations: LocationService,
    private val currentUser: CurrentUserProvider,
) {
    /** Pobiera kategorie używane przy obsłudze miejsc i geometrii wydarzeń. */
    @GetMapping("/categories")
    fun getAllCategories(): List<ViewLocationCategory> = getAllLocationCategories.handle()

    /**
     * Pobiera wyniki miejsc i geometrii wydarzeń pasujące do zapytania i obsługiwanych filtrów.
     *
     * @param query tekst wyszukiwania.
     */
    @GetMapping("/search") fun search(@RequestParam query: String) = locations.search(query,currentUser.get().id)
    /** Odczytuje dane wskazanego zasobu miejsca. */
    @GetMapping("/{id}") fun get(@PathVariable id: Long) = locations.get(id)
    /** Tworzy nowy zapis miejsca. */
    @PostMapping fun create(@RequestBody request: CreateLocationRequest) = locations.create(request,currentUser.get().id)
    /** Zapisuje lub odczytuje miejsce odpowiadające wybranemu kandydatowi geokodowania. */
    @PostMapping("/resolve") fun resolve(@RequestBody request: ResolveLocationRequest) = locations.resolve(request.candidateId,currentUser.get().id)
}
