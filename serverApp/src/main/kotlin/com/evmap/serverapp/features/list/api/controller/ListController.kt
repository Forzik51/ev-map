package com.evmap.serverapp.features.list.api.controller

import com.evmap.serverapp.features.list.api.dto.CreateList
import com.evmap.serverapp.features.list.api.dto.ViewList
import com.evmap.serverapp.features.list.api.dto.ViewSavedList
import com.evmap.serverapp.features.list.application.command.AddEventToList
import com.evmap.serverapp.features.list.application.command.ChangeListName
import com.evmap.serverapp.features.list.application.command.CreateList as CreateListCommand
import com.evmap.serverapp.features.list.application.command.DeleteList
import com.evmap.serverapp.features.list.application.command.RemoveEventFromList
import com.evmap.serverapp.features.list.application.query.GetAllLists
import com.evmap.serverapp.features.list.application.query.GetAllListsByUser
import com.evmap.serverapp.features.list.application.query.GetEventsFromList
import com.evmap.serverapp.features.list.application.query.GetSavedList
import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import com.evmap.serverapp.shared.security.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

/** Udostępnia operacje prywatnych list zapisanych wydarzeń przez API HTTP. */
@RestController
@RequestMapping("/api/lists")
class ListController(
    private val createList: CreateListCommand,
    private val getAllLists: GetAllLists,
    private val getAllListsByUser: GetAllListsByUser,
    private val addEventToList: AddEventToList,
    private val changeListName: ChangeListName,
    private val deleteList: DeleteList,
    private val removeEventFromList: RemoveEventFromList,
    private val getEventsFromList: GetEventsFromList,
    private val getSavedList: GetSavedList,
    private val listRepository: ListRepositoryPort,
    private val currentUserProvider: CurrentUserProvider,
) {
    /**
     * Zakłada listę należącą do bieżącego użytkownika.
     *
     * @return identyfikator utworzonej listy.
     */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody dto: CreateList): Long =
        createList.handle(dto, currentUserProvider.get().id)

    /** Udostępnia zestawienie wszystkich list wyłącznie po sprawdzeniu roli administratora. */
    @GetMapping
    fun getAll(): List<ViewList> {
        currentUserProvider.requireAdmin()
        return getAllLists.handle()
    }

    /**
     * Pobiera kolekcję list i przypisanych wydarzeń powiązaną ze wskazanym użytkownikiem.
     *
     * @param userId identyfikator konta użytkownika.
     */
    @GetMapping("/users/{userId}")
    fun getAllByUser(@PathVariable userId: Long): List<ViewList> {
        currentUserProvider.requireSelfOrAdmin(userId)
        return getAllListsByUser.handle(userId)
    }

    /** Pobiera listy należące do zalogowanego użytkownika. */
    @GetMapping("/me")
    fun getMine(): List<ViewList> = getAllListsByUser.handle(currentUserProvider.get().id)

    /**
     * Sprawdza uprawnienia do listy i zwraca jej podsumowanie z wydarzeniami.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @GetMapping("/{listId}")
    fun getDetails(@PathVariable listId: Long): ViewSavedList = getSavedList.handle(listId)

    /**
     * Sprawdza uprawnienia do prywatnej listy i zwraca przypisane wydarzenia.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @GetMapping("/{listId}/events")
    fun getEvents(@PathVariable listId: Long): List<Long> {
        requireListOwnerOrAdmin(listId)
        return getEventsFromList.handle(listId)
    }

    /**
     * Dodaje wydarzenie do zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    @PostMapping("/{listId}/events/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun addEvent(@PathVariable listId: Long, @PathVariable eventId: Long) {
        requireListOwnerOrAdmin(listId)
        addEventToList.handle(listId, eventId)
    }

    /**
     * Usuwa powiązanie wydarzenia z prywatną listą.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    @DeleteMapping("/{listId}/events/{eventId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun removeEvent(@PathVariable listId: Long, @PathVariable eventId: Long) {
        requireListOwnerOrAdmin(listId)
        removeEventFromList.handle(listId, eventId)
    }

    /**
     * Zmienia nazwę wskazanego zasobu listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @PatchMapping("/{listId}/name")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun rename(@PathVariable listId: Long, @RequestParam name: String) {
        requireListOwnerOrAdmin(listId)
        changeListName.handle(listId, name)
    }

    /**
     * Usuwa prywatną listę po sprawdzeniu właściciela lub roli administratora.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @DeleteMapping("/{listId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable listId: Long) {
        requireListOwnerOrAdmin(listId)
        deleteList.handle(listId)
    }

    /**
     * Sprawdza, czy bieżący użytkownik jest właścicielem listy albo administratorem.
     *
     * @param listId identyfikator zapisanej listy.
     */
    private fun requireListOwnerOrAdmin(listId: Long) {
        val currentUser = currentUserProvider.get()
        if (!currentUser.isAdmin && !listRepository.isOwner(listId, currentUser.id)) {
            throw org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Access denied")
        }
    }
}
