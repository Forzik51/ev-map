package com.evmap.serverapp.features.user.infra.read

import com.evmap.serverapp.features.user.api.dto.ViewUser
import com.evmap.serverapp.features.user.api.dto.ViewPublicUser
import com.evmap.serverapp.features.user.api.dto.ViewUserShort
import com.evmap.serverapp.features.user.application.UserNotFoundException
import org.jooq.DSLContext
import org.springframework.stereotype.Repository
import java.sql.Date

/** Buduje zapytania odczytu i mapuje odpowiedzi dotyczące kont i relacji obserwowania. */
@Repository
class UserReadRepository(
    private val dsl: DSLContext
) {
    private val publicSelect = """
        SELECT u.id, u.name, u.surname, u.username, u.page_description, u.path,
               (SELECT COUNT(*) FROM follow f WHERE f.following_id = u.id) AS followers_count,
               (SELECT COUNT(*) FROM follow f WHERE f.follower_id = u.id) AS following_count
        FROM app_user u
    """.trimIndent()

    /** Zwraca publiczne reprezentacje profili bez pól kontaktowych. */
    fun findAllPublic(): List<ViewPublicUser> =
        dsl.fetch("$publicSelect ORDER BY u.id DESC").map(::toPublicUser)

    /**
     * Odczytuje publiczny profil wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findPublicById(userId: Long): ViewPublicUser =
        dsl.fetchOne("$publicSelect WHERE u.id = ?", userId)?.let(::toPublicUser)
            ?: throw UserNotFoundException(userId)

    /** Odwzorowuje wiersz konta w publicznej reprezentacji profilu. */
    private fun toPublicUser(record: org.jooq.Record) = ViewPublicUser(
        id = record.get("id", Long::class.java)!!,
        name = record.get("name", String::class.java)!!,
        surname = record.get("surname", String::class.java),
        username = record.get("username", String::class.java)!!,
        pageDescription = record.get("page_description", String::class.java)!!,
        path = record.get("path", String::class.java),
        followersCount = (record.get("followers_count") as Number).toInt(),
        followingCount = (record.get("following_count") as Number).toInt(),
    )

    /** Odczytuje pełne widoki rekordów kont w warstwie repozytorium. */
    fun findAll(): List<ViewUser> =
        dsl.fetch(
            """
            SELECT u.id,
                   u.name,
                   u.surname,
                   u.email,
                   u.phone,
                   u.birthdate,
                   u.username,
                   u.page_description,
                   u.path,
                   (SELECT COUNT(*) FROM follow f WHERE f.following_id = u.id) AS followers_count,
                   (SELECT COUNT(*) FROM follow f WHERE f.follower_id = u.id) AS following_count
            FROM app_user u
            ORDER BY u.id DESC
            """.trimIndent()
        ).map { toViewUser(it) }

    /**
     * Odczytuje pełny profil wraz z wartościami prywatnymi na potrzeby operacji własnego konta.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findById(userId: Long): ViewUser =
        dsl.fetchOne(
            """
            SELECT u.id,
                   u.name,
                   u.surname,
                   u.email,
                   u.phone,
                   u.birthdate,
                   u.username,
                   u.page_description,
                   u.path,
                   (SELECT COUNT(*) FROM follow f WHERE f.following_id = u.id) AS followers_count,
                   (SELECT COUNT(*) FROM follow f WHERE f.follower_id = u.id) AS following_count
            FROM app_user u
            WHERE u.id = ?
            """.trimIndent(),
            userId
        )?.let { toViewUser(it) } ?: throw UserNotFoundException(userId)

    /**
     * Odczytuje skrócone profile obserwujących wskazane konto.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findFollowers(userId: Long): List<ViewUserShort> {
        ensureUserExists(userId)
        return dsl.fetch(
            """
            SELECT u.id,
                   u.username,
                   u.page_description,
                   u.path
            FROM follow f0
            JOIN app_user u ON u.id = f0.follower_id
            WHERE f0.following_id = ?
            ORDER BY u.username
            """.trimIndent(),
            userId
        ).map { toViewUserShort(it) }
    }

    /**
     * Odczytuje skrócone profile kont obserwowanych przez wskazanego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findFollowing(userId: Long): List<ViewUserShort> {
        ensureUserExists(userId)
        return dsl.fetch(
            """
            SELECT u.id,
                   u.username,
                   u.page_description,
                   u.path
            FROM follow f0
            JOIN app_user u ON u.id = f0.following_id
            WHERE f0.follower_id = ?
            ORDER BY u.username
            """.trimIndent(),
            userId
        ).map { toViewUserShort(it) }
    }

    /** Odczytuje adresy e-mail kont używane do wysyłki zbiorczej. */
    fun findAllEmails(): List<String> =
        dsl.fetch(
            """
            SELECT u.email
            FROM app_user u
            ORDER BY u.id
            """.trimIndent()
        ).mapNotNull { it.get("email", String::class.java) }
            .filter { it.isNotBlank() }

    /**
     * Odczytuje adres e-mail powiązany z identyfikatorem konta.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findEmailByUserId(userId: Long): String =
        dsl.fetchOne(
            """
            SELECT u.email
            FROM app_user u
            WHERE u.id = ?
            """.trimIndent(),
            userId
        )?.get("email", String::class.java)
            ?.takeIf { it.isNotBlank() }
            ?: throw UserNotFoundException(userId)

    /**
     * Sprawdza istnienie wskazanego konta.
     *
     * @param userId identyfikator konta użytkownika.
     */
    private fun ensureUserExists(userId: Long) {
        val exists = dsl.fetchOne("SELECT 1 FROM app_user WHERE id = ?", userId) != null
        if (!exists) throw UserNotFoundException(userId)
    }

    /** Odwzorowuje pełny profil użytkownika z wyniku zapytania. */
    private fun toViewUser(record: org.jooq.Record): ViewUser =
        ViewUser(
            id = record.get("id", Long::class.java)!!,
            name = record.get("name", String::class.java)!!,
            surname = record.get("surname", String::class.java),
            email = record.get("email", String::class.java)!!,
            phone = record.get("phone", String::class.java),
            birthdate = record.get("birthdate", Date::class.java)?.toLocalDate(),
            username = record.get("username", String::class.java)!!,
            pageDescription = record.get("page_description", String::class.java)!!,
            path = record.get("path", String::class.java),
            followersCount = record.get("followers_count", Int::class.java) ?: 0,
            followingCount = record.get("following_count", Int::class.java) ?: 0,
        )

    /** Odwzorowuje skrócone dane profilu przeznaczone dla list relacji. */
    private fun toViewUserShort(record: org.jooq.Record): ViewUserShort =
        ViewUserShort(
            id = record.get("id", Long::class.java)!!,
            username = record.get("username", String::class.java)!!,
            pageDescription = record.get("page_description", String::class.java)!!,
            path = record.get("path", String::class.java),
        )
}
