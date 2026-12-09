package com.evmap.serverapp.features.event.domain

/** Kontrakt warstwy domenowej do zapisu i aktualizacji wydarzeń i ich danych powiązanych. */
interface EventRepositoryPort {
    /** Zapisuje dane wydarzenia. */
    fun save(event: Event): Long
    /**
     * Aktualizuje dane wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun update(eventId: Long, event: Event)
    /**
     * Usuwa wskazany zapis wydarzenia.
     *
     * @param eventId identyfikator wydarzenia.
     */
    fun delete(eventId: Long)
    /**
     * Zapisuje komentarz powiązany z wydarzeniem i jego autorem.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun addComment(eventId: Long, userId: Long, comment: String)
    /**
     * Zapisuje lub aktualizuje ocenę wydarzenia użytkownika.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun addReaction(eventId: Long, userId: Long, reaction: String)
    /**
     * Rejestruje udostępnienie wydarzenia przez użytkownika.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun addShare(eventId: Long, userId: Long)
    /**
     * Cofa udostępnienie wydarzenia przez użytkownika.
     *
     * @param eventId identyfikator wydarzenia.
     * @param userId identyfikator konta użytkownika.
     */
    fun removeShare(eventId: Long, userId: Long)
}
