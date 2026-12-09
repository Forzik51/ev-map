package com.evmap.serverapp.features.list.infra.write

import com.evmap.serverapp.features.list.application.ListNotFoundException
import com.evmap.serverapp.features.list.domian.ListRepositoryPort
import com.evmap.serverapp.features.list.domian.UserList
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional

/** Realizuje trwały zapis list i przypisanych wydarzeń w bazie PostgreSQL. */
@Repository
class ListRepositoryAdapter(
    private val dsl: DSLContext
) : ListRepositoryPort {

    /** Zapisuje dane listy. */
    override fun save(list: UserList): Long =
        dsl.fetchOne(
            """
            INSERT INTO user_list(name, user_id)
            VALUES (?, ?)
            RETURNING id
            """.trimIndent(),
            list.name,
            list.userId
        )?.get("id", Long::class.java) ?: error("Failed to create user list")

    /**
     * Dodaje wydarzenie do zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    @Transactional
    override fun addEvent(listId: Long, eventId: Long) {
        lockList(listId, exclusive = false)
        dsl.execute(
            """
            INSERT INTO event_list(favourite_list_id, event_id)
            VALUES (?, ?)
            ON CONFLICT DO NOTHING
            """.trimIndent(),
            listId,
            eventId
        )
    }

    /**
     * Usuwa powiązanie wydarzenia z prywatną listą.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    @Transactional
    override fun removeEvent(listId: Long, eventId: Long) {
        lockList(listId, exclusive = false)
        dsl.execute(
            "DELETE FROM event_list WHERE favourite_list_id = ? AND event_id = ?",
            listId,
            eventId
        )
    }

    /**
     * Zapisuje zaktualizowaną nazwę wskazanego zasobu.
     *
     * @param listId identyfikator zapisanej listy.
     */
    override fun changeName(listId: Long, name: String) {
        val updated = dsl.execute("UPDATE user_list SET name = ? WHERE id = ?", name, listId)
        if (updated == 0) throw ListNotFoundException(listId)
    }

    /**
     * Usuwa wskazany zapis listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    @Transactional
    override fun delete(listId: Long) {
        lockList(listId, exclusive = true)
        dsl.execute("DELETE FROM event_list WHERE favourite_list_id = ?", listId)
        dsl.execute("DELETE FROM user_list WHERE id = ?", listId)
    }

    /**
     * Sprawdza, czy wskazane konto jest właścicielem zasobu.
     *
     * @param listId identyfikator zapisanej listy.
     * @param userId identyfikator konta użytkownika.
     */
    override fun isOwner(listId: Long, userId: Long): Boolean =
        dsl.fetchOne(
            "SELECT 1 FROM user_list WHERE id = ? AND user_id = ?",
            listId,
            userId,
        ) != null

    /**
     * Blokuje wskazaną listę przed zmianą jej danych lub wpisów.
     *
     * @param listId identyfikator zapisanej listy.
     */
    private fun lockList(listId: Long, exclusive: Boolean) {
        val lock = if (exclusive) "FOR UPDATE" else "FOR KEY SHARE"
        val exists = dsl.fetchOne("SELECT id FROM user_list WHERE id = ? $lock", listId) != null
        if (!exists) throw ListNotFoundException(listId)
    }
}
