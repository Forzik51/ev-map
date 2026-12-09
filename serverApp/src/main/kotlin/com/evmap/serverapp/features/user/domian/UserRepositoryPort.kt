package com.evmap.serverapp.features.user.domian

import com.evmap.serverapp.features.user.api.dto.UpdateProfile

/** Kontrakt warstwy domenowej do zapisu i aktualizacji kont i relacji obserwowania. */
interface UserRepositoryPort {
    /** Zapisuje dane profilu. */
    fun save(user: User): Long
    /**
     * Usuwa wskazany zapis profilu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun delete(userId: Long)
    /**
     * Aktualizuje opis przypisany do obsługiwanego formularza lub zasobu.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun updateDescription(userId: Long, description: String)
    /**
     * Zapisuje edytowalne pola konta.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun updateProfile(userId: Long, profile: UpdateProfile)
    /**
     * Aktualizuje ścieżkę pliku powiązaną z rekordem multimediów.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun updatePath(userId: Long, path: String?)
    /**
     * Odczytuje zapisaną ścieżkę zdjęcia profilowego użytkownika.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun findPathByUserId(userId: Long): String?
    /**
     * Blokuje profil użytkownika i odczytuje jego aktualną ścieżkę zdjęcia.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun lockUserAndFindPath(userId: Long): String?
    /**
     * Tworzy relację obserwowania wskazanego konta.
     *
     * @param userId identyfikator konta użytkownika.
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    fun follow(userId: Long, targetUserId: Long)
    /**
     * Usuwa relację obserwowania wskazanego konta.
     *
     * @param userId identyfikator konta użytkownika.
     * @param targetUserId identyfikator konta, którego dotyczy operacja.
     */
    fun unfollow(userId: Long, targetUserId: Long)
}
