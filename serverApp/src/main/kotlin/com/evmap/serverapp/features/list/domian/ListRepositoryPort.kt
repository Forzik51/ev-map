package com.evmap.serverapp.features.list.domian

/** Kontrakt warstwy domenowej do zapisu i aktualizacji list i przypisanych wydarzeń. */
interface ListRepositoryPort {
    /** Zapisuje dane listy. */
    fun save(list: UserList): Long
    /**
     * Dodaje wydarzenie do zapisanej listy.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    fun addEvent(listId: Long, eventId: Long)
    /**
     * Usuwa powiązanie wydarzenia z prywatną listą.
     *
     * @param listId identyfikator zapisanej listy.
     * @param eventId identyfikator wydarzenia.
     */
    fun removeEvent(listId: Long, eventId: Long)
    /**
     * Zapisuje zaktualizowaną nazwę wskazanego zasobu.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun changeName(listId: Long, name: String)
    /**
     * Usuwa wskazany zapis listy.
     *
     * @param listId identyfikator zapisanej listy.
     */
    fun delete(listId: Long)
    /**
     * Sprawdza, czy wskazane konto jest właścicielem zasobu.
     *
     * @param listId identyfikator zapisanej listy.
     * @param userId identyfikator konta użytkownika.
     */
    fun isOwner(listId: Long, userId: Long): Boolean
}
