package com.evmap.serverapp.features.event.infra.write

import com.evmap.serverapp.features.event.api.dto.ViewEventPhoto
import com.evmap.serverapp.features.event.application.EventNotFoundException
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.util.UUID

/** Obsługuje zapis i odczyt wydarzeń i ich danych powiązanych w bazie. */
@Repository
class EventPhotoRepository(
    private val dsl: DSLContext,
) {
    /**
     * Odczytuje właściciela wydarzenia przy zablokowanym wierszu wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun lockEventOwner(eventId: Long): Long =
        dsl.fetchOne("SELECT user_id FROM event WHERE id = ? FOR UPDATE", eventId)?.get(0, Long::class.java)
            ?: throw EventNotFoundException(eventId)

    /**
     * Odszukuje już zapisane zdjęcie przypisane do identyfikatora ponowienia wysyłki.
     *
     * @param eventId identyfikator wydarzenia.
     * @param uploadId identyfikator przesłania przydatny do rozpoznania ponowienia.
     */
    fun findByUploadId(eventId: Long, uploadId: UUID): ViewEventPhoto? =
        dsl.fetchOne(
            "SELECT id, event_id, image_path FROM photo WHERE event_id = ? AND image_path LIKE ?",
            eventId,
            "/media/events/$eventId/$uploadId-%.%",
        )?.let(::toView)

    /**
     * Tworzy nowy zapis wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun create(eventId: Long, imagePath: String): ViewEventPhoto {
        ensureEventExists(eventId)
        val record = dsl.fetchOne(
            """
            INSERT INTO photo(event_id, image_path, sort_order)
            SELECT ?, ?, COALESCE(MAX(sort_order),-1)+1 FROM photo WHERE event_id=?
            RETURNING id, event_id, image_path
            """.trimIndent(),
            eventId,
            imagePath, eventId
        ) ?: error("Failed to save event photo")

        return toView(record)
    }

    /**
     * Odczytuje kolekcję powiązaną ze wskazanym wydarzeniem.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun findAllByEventId(eventId: Long): List<ViewEventPhoto> {
        ensureEventExists(eventId)
        return dsl.fetch(
            """
            SELECT id, event_id, image_path
            FROM photo
            WHERE event_id = ?
            ORDER BY sort_order,id
            """.trimIndent(),
            eventId
        ).map { toView(it) }
    }

    /**
     * Odczytuje dane wskazanego zasobu wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    fun findById(eventId: Long, photoId: Long): ViewEventPhoto? {
        ensureEventExists(eventId)
        return dsl.fetchOne(
            """
            SELECT id, event_id, image_path
            FROM photo
            WHERE event_id = ? AND id = ?
            """.trimIndent(),
            eventId,
            photoId
        )?.let { toView(it) }
    }

    /**
     * Aktualizuje ścieżkę pliku powiązaną z rekordem multimediów.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    fun updatePath(eventId: Long, photoId: Long, imagePath: String): ViewEventPhoto? {
        ensureEventExists(eventId)
        return dsl.fetchOne(
            """
            UPDATE photo
            SET image_path = ?
            WHERE event_id = ? AND id = ?
            RETURNING id, event_id, image_path
            """.trimIndent(),
            imagePath,
            eventId,
            photoId
        )?.let { toView(it) }
    }

    /**
     * Usuwa wskazany zapis wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     * @param photoId identyfikator zdjęcia.
     */
    fun delete(eventId: Long, photoId: Long): String? {
        ensureEventExists(eventId)
        return dsl.fetchOne(
            """
            DELETE FROM photo
            WHERE event_id = ? AND id = ?
            RETURNING image_path
            """.trimIndent(),
            eventId,
            photoId
        )?.get("image_path", String::class.java)
    }

    /**
     * Odczytuje zapisane ścieżki zdjęć powiązanych z wydarzeniem.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun findPathsByEventId(eventId: Long): List<String> =
        dsl.fetch(
            """
            SELECT image_path
            FROM photo
            WHERE event_id = ?
            """.trimIndent(),
            eventId
        ).mapNotNull { it.get("image_path", String::class.java) }

    /**
     * Sprawdza istnienie wydarzenia przed odczytem lub zapisem danych zależnych.
     *
     * @param eventId identyfikator wydarzenia.
     */
    private fun ensureEventExists(eventId: Long) {
        val exists = dsl.fetchOne("SELECT 1 FROM event WHERE id = ?", eventId) != null
        if (!exists) throw EventNotFoundException(eventId)
    }

    /**
     * Zapisuje kolejność elementów w galerii wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun order(eventId: Long, ids: List<Long>) {
        ids.forEachIndexed { index,id -> dsl.execute("UPDATE photo SET sort_order=? WHERE event_id=? AND id=?",index,eventId,id) }
    }

    /** Odwzorowuje dane zapisu na widok odpowiedzi API. */
    private fun toView(record: org.jooq.Record): ViewEventPhoto =
        ViewEventPhoto(
            id = record.get("id", Long::class.java)!!,
            eventId = record.get("event_id", Long::class.java)!!,
            imagePath = record.get("image_path", String::class.java)!!,
        )
}
