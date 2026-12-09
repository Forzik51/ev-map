package com.evmap.serverapp.features.event.api

import com.evmap.serverapp.features.event.api.controller.EventController
import com.evmap.serverapp.features.event.api.dto.CreateEvent as CreateEventRequest
import com.evmap.serverapp.features.event.application.EventNotFoundException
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
import com.evmap.serverapp.shared.security.CurrentUser
import com.evmap.serverapp.shared.security.CurrentUserProvider
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest
import org.springframework.context.annotation.Import
import org.springframework.http.MediaType
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf
import org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.user
import org.springframework.test.context.bean.override.mockito.MockitoBean
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import java.time.Instant

/** Grupuje scenariusze testowe dotyczące wydarzeń, ocen, komentarzy i zdjęć. */
@WebMvcTest(controllers = [EventController::class])
@Import(EventApiExceptionHandler::class)
class EventControllerTest {

    @Autowired
    lateinit var mockMvc: MockMvc

    @MockitoBean
    lateinit var createEvent: CreateEventCommand

    @MockitoBean
    lateinit var getAllEventCategories: GetAllEventCategories

    @MockitoBean
    lateinit var getEventById: GetEventById

    @MockitoBean
    lateinit var getAllEventsByUser: GetAllEventsByUser

    @MockitoBean
    lateinit var getEventsLine: GetEventsLine

    @MockitoBean
    lateinit var getPersonalizedEvents: GetPersonalizedEvents

    @MockitoBean
    lateinit var getCommentsByEventId: GetCommentsByEventId

    @MockitoBean
    lateinit var getReactionsByEventId: GetReactionsByEventId

    @MockitoBean
    lateinit var updateEvent: UpdateEvent

    @MockitoBean
    lateinit var deleteEvent: DeleteEvent

    @MockitoBean
    lateinit var addComment: AddComment

    @MockitoBean
    lateinit var addReaction: AddReaction

    @MockitoBean
    lateinit var addShare: AddShare

    @MockitoBean
    lateinit var removeShare: RemoveShare

    @MockitoBean
    lateinit var currentUserProvider: CurrentUserProvider

    /** Przygotowuje zależności i stan przed każdym testem wydarzeń, ocen, komentarzy i zdjęć. */
    @BeforeEach
    fun setUp() {
        Mockito.`when`(currentUserProvider.get()).thenReturn(CurrentUser(id = 1L, username = "test-user"))
    }

    /** Sprawdza kod HTTP 201 po utworzeniu wydarzenia z poprawnych danych. */
    @Test
    fun `create should return 201 for valid payload`() {
        val expected = CreateEventRequest(
            name = "Test event",
            description = "Test description",
            startsAt = Instant.parse("2026-03-22T10:00:00Z"),
            locationId = 1L,
            userId = 1L,
            categoryIds = listOf(1L),
        )

        Mockito.`when`(createEvent.handle(expected, 1L)).thenReturn(123L)

        val body = """
            {
              "name": "Test event",
              "description": "Test description",
              "startsAt": "2026-03-22T10:00:00Z",
              "locationId": 1,
              "userId": 1,
              "categoryIds": [1]
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/events")
                .with(user("test-user"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
            .andExpect(status().isCreated)
    }

    /** Sprawdza kod HTTP 400 przy pustej nazwie wydarzenia. */
    @Test
    fun `create should return 400 for blank name`() {
        val body = """
            {
              "name": "   ",
              "description": "Test description",
              "startsAt": "2026-03-22T10:00:00Z",
              "locationId": 1,
              "userId": 1,
              "categoryIds": [1]
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/events")
                .with(user("test-user"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
            .andExpect(status().isBadRequest)
    }

    /** Sprawdza kod HTTP 400 przy niepoprawnym formacie czasu rozpoczęcia. */
    @Test
    fun `create should return 400 for invalid startsAt format`() {
        val body = """
            {
              "name": "Test event",
              "description": "Test description",
              "startsAt": "not-an-instant",
              "locationId": 1,
              "userId": 1,
              "categoryIds": [1]
            }
        """.trimIndent()

        mockMvc.perform(
            post("/api/events")
                .with(user("test-user"))
                .with(csrf())
                .contentType(MediaType.APPLICATION_JSON)
                .content(body)
        )
            .andExpect(status().isBadRequest)
    }

    /** Sprawdza kod HTTP 404 dla nieistniejącego wydarzenia. */
    @Test
    fun `get should return 404 when event does not exist`() {
        Mockito.doThrow(EventNotFoundException(99L))
            .`when`(getEventById)
            .handleForViewer(99L, 1L)

        mockMvc.perform(get("/api/events/99").with(user("test-user")))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message").value("Event 99 not found"))
    }
}
