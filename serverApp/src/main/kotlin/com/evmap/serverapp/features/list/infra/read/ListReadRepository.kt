package com.evmap.serverapp.features.list.infra.read

import com.evmap.serverapp.features.list.api.dto.ViewList
import com.evmap.serverapp.features.list.application.ListNotFoundException
import org.jooq.DSLContext
import org.springframework.stereotype.Repository

/** Buduje zapytania odczytu i mapuje odpowiedzi dotyczące list i przypisanych wydarzeń. */
@Repository
class ListReadRepository(
    private val dsl: DSLContext
) {
    /** Pobiera zestawienie list i przypisanych wydarzeń dostępne w tym punkcie odczytu. */
    fun findAll(): List<ViewList> =
        dsl.fetch(
            """
            SELECT ul.id,
                   ul.name,
                   ul.user_id,
                   COUNT(el.event_id) AS events_count
            FROM user_list ul
            LEFT JOIN event_list el ON el.favourite_list_id = ul.id
            GROUP BY ul.id, ul.name, ul.user_id
            ORDER BY ul.id DESC
            """.trimIndent()
        ).map { toViewList(it) }

    /**
     * Pobiera kolekcję list i przypisanych wydarzeń powiązaną ze wskazanym użytkownikiem.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findAllByUserId(userId: Long): List<ViewList> =
        dsl.fetch(
            """
            SELECT ul.id,
                   ul.name,
                   ul.user_id,
                   COUNT(el.event_id) AS events_count
            FROM user_list ul
            LEFT JOIN event_list el ON el.favourite_list_id = ul.id
            WHERE ul.user_id = ?
            GROUP BY ul.id, ul.name, ul.user_id
            ORDER BY ul.id DESC
            """.trimIndent(),
            userId
        ).map { toViewList(it) }

    /**
     * Odczytuje identyfikatory wydarzeń przypisanych do wskazanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun findEventIds(listId: Long): List<Long> {
        val exists = dsl.fetchOne("SELECT 1 FROM user_list WHERE id = ?", listId) != null
        if (!exists) throw ListNotFoundException(listId)

        return dsl.fetch(
            """
            SELECT event_id
            FROM event_list
            WHERE favourite_list_id = ?
            ORDER BY event_id
            """.trimIndent(),
            listId
        ).mapNotNull { it.get("event_id", Long::class.java) }
    }

    /**
     * Odczytuje dane wskazanego zasobu listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun findById(listId: Long): ViewList = dsl.fetchOne(
        """
        SELECT ul.id, ul.name, ul.user_id,
               (SELECT COUNT(*) FROM event_list el WHERE el.favourite_list_id = ul.id) AS events_count
        FROM user_list ul
        WHERE ul.id = ?
        """.trimIndent(),
        listId,
    )?.let(::toViewList) ?: throw ListNotFoundException(listId)

    /** Odwzorowuje wiersz prywatnej listy w widoku jej podsumowania. */
    private fun toViewList(record: org.jooq.Record): ViewList =
        ViewList(
            id = record.get("id", Long::class.java)!!,
            name = record.get("name", String::class.java)!!,
            userId = record.get("user_id", Long::class.java)!!,
            eventsCount = (record.get("events_count") as? Number)?.toInt() ?: 0,
        )
}
