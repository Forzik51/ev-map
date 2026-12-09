package com.evmap.serverapp.features.event.api.controller

import com.evmap.serverapp.features.event.api.dto.CreateEvent
import com.evmap.serverapp.features.event.api.dto.ViewEvent
import com.evmap.serverapp.features.event.api.dto.ViewEventCategory
import com.evmap.serverapp.features.event.api.dto.ViewEventComment
import com.evmap.serverapp.features.event.api.dto.ViewEventReaction
import com.evmap.serverapp.features.event.application.command.AddComment
import com.evmap.serverapp.features.event.application.command.AddReaction
import com.evmap.serverapp.features.event.application.command.AddShare
import com.evmap.serverapp.features.event.application.command.CreateEvent as CreateEventCommand
import com.evmap.serverapp.features.event.application.command.DeleteEvent
import com.evmap.serverapp.features.event.application.command.RemoveShare
import com.evmap.serverapp.features.event.application.command.UpdateEvent
import com.evmap.serverapp.features.event.application.query.GetAllEventCategories
import com.evmap.serverapp.features.event.application.query.GetAllEventsByUser
import com.evmap.serverapp.features.event.application.query.GetCommentsByEventId
import com.evmap.serverapp.features.event.application.query.GetEventById
import com.evmap.serverapp.features.event.application.query.GetEventsLine
import com.evmap.serverapp.features.event.application.query.GetPersonalizedEvents
import com.evmap.serverapp.features.event.application.query.GetReactionsByEventId
import com.evmap.serverapp.shared.security.CurrentUserProvider
import jakarta.validation.Valid
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.web.PageableDefault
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

/** Udostępnia operacje wydarzeń, ocen, komentarzy i zdjęć przez API HTTP. */
@RestController
@RequestMapping("/api/events")
class EventController(
    private val createEvent: CreateEventCommand,
    private val getAllEventCategories: GetAllEventCategories,
    private val getEventById: GetEventById,
    private val getAllEventsByUser: GetAllEventsByUser,
    private val getEventsLine: GetEventsLine,
    private val getPersonalizedEvents: GetPersonalizedEvents,
    private val getCommentsByEventId: GetCommentsByEventId,
    private val getReactionsByEventId: GetReactionsByEventId,
    private val updateEvent: UpdateEvent,
    private val deleteEvent: DeleteEvent,
    private val addComment: AddComment,
    private val addReaction: AddReaction,
    private val addShare: AddShare,
    private val removeShare: RemoveShare,
    private val currentUserProvider: CurrentUserProvider,
) {
    /** Waliduje żądanie publikacji i przekazuje je do zapisu dla bieżącego organizatora. */
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody dto: CreateEvent): Long =
        createEvent.handle(dto, currentUserProvider.get().id)

    /** Pobiera kategorie używane przy obsłudze wydarzeń, ocen, komentarzy i zdjęć. */
    @GetMapping("/categories")
    fun getAllCategories(): List<ViewEventCategory> = getAllEventCategories.handle()

    /** Zwraca szczegóły wraz z oceną i stanem udostępnienia zalogowanego odbiorcy. */
    @GetMapping("/{id}")
    fun getById(@PathVariable id: Long): ViewEvent =
        getEventById.handleForViewer(id, currentUserProvider.get().id)

    /**
     * Pobiera zestawienie wydarzeń i ich danych powiązanych dostępne w tym punkcie odczytu.
     *
     * @param pageable parametry strony i kolejności wyników.
     */
    @GetMapping
    fun getAll(
        @PageableDefault(size = 20)
        pageable: Pageable
    ): Page<ViewEvent> = getAllEventsByUser.handle(pageable)

    /**
     * Pobiera stronę chronologicznego zestawienia wydarzeń.
     *
     * @param pageable parametry strony i kolejności wyników.
     */
    @GetMapping("/line")
    fun getLine(
        @PageableDefault(size = 20)
        pageable: Pageable
    ): Page<ViewEvent> = getEventsLine.handle(pageable)

    /**
     * Pobiera stronę strumienia wydarzeń dla zalogowanego użytkownika.
     *
     * @param lat szerokość geograficzna w stopniach.
     * @param lng długość geograficzna w stopniach.
     * @param pageable parametry strony i kolejności wyników.
     */
    @GetMapping("/feed")
    fun getFeed(
        @RequestParam(required = false) lat: Double?,
        @RequestParam(required = false) lng: Double?,
        @PageableDefault(size = 20)
        pageable: Pageable
    ): Page<ViewEvent> =
        getPersonalizedEvents.handle(currentUserProvider.get().id, lat, lng, pageable)

    /**
     * Pobiera stronę komentarzy dla wskazanego wydarzenia.
     *
     * @param pageable parametry strony i kolejności wyników.
     */
    @GetMapping("/{id}/comments")
    fun getCommentsByEvent(
        @PathVariable id: Long,
        @PageableDefault(size = 20)
        pageable: Pageable
    ): Page<ViewEventComment> = getCommentsByEventId.handle(id, pageable)

    /**
     * Pobiera stronę ocen dla wskazanego wydarzenia.
     *
     * @param pageable parametry strony i kolejności wyników.
     */
    @GetMapping("/{id}/reactions")
    fun getReactionsByEvent(
        @PathVariable id: Long,
        @PageableDefault(size = 20)
        pageable: Pageable
    ): Page<ViewEventReaction> = getReactionsByEventId.handle(id, pageable)

    /** Aktualizuje dane wydarzenia. */
    @PatchMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun update(@PathVariable id: Long, @Valid @RequestBody dto: CreateEvent) {
        val currentUser = currentUserProvider.get()
        val existing = getEventById.handle(id)
        if (existing.userId != currentUser.id && !currentUser.isAdmin) {
            throw org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Access denied")
        }
        updateEvent.handle(id, dto, existing.userId)
    }

    /** Sprawdza uprawnienia do zarządzania i usuwa wskazane wydarzenie. */
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: Long) {
        val currentUser = currentUserProvider.get()
        val existing = getEventById.handle(id)
        if (existing.userId != currentUser.id && !currentUser.isAdmin) {
            throw org.springframework.web.server.ResponseStatusException(org.springframework.http.HttpStatus.FORBIDDEN, "Access denied")
        }
        deleteEvent.handle(id)
    }

    /** Zapisuje komentarz do wybranego wydarzenia. */
    @PostMapping("/{id}/comments")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun comment(
        @PathVariable id: Long,
        @RequestParam comment: String,
    ) {
        addComment.handle(id, currentUserProvider.get().id, comment)
    }

    /** Przekazuje ocenę wydarzenia do zapisu. */
    @PostMapping("/{id}/reactions")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun react(
        @PathVariable id: Long,
        @RequestParam reaction: String,
    ) {
        addReaction.handle(id, currentUserProvider.get().id, reaction)
    }

    /** Rejestruje udostępnienie wydarzenia przez zalogowanego użytkownika. */
    @PostMapping("/{id}/shares")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun share(@PathVariable id: Long) {
        addShare.handle(id, currentUserProvider.get().id)
    }

    /** Cofa udostępnienie wskazanego wydarzenia bieżącego użytkownika. */
    @DeleteMapping("/{id}/shares")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun unshare(@PathVariable id: Long) {
        removeShare.handle(id, currentUserProvider.get().id)
    }
}
