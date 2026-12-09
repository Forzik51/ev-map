package com.evmap.serverapp.features.event.application

/**
 * Sygnalizuje brak zasobu podczas odczytu wydarzeń i ich danych powiązanych.
 *
 * @param eventId identyfikator wydarzenia.
 * @param photoId identyfikator zdjęcia.
 */
class EventPhotoNotFoundException(eventId: Long, photoId: Long? = null) : RuntimeException(
    if (photoId == null) "Photo for event $eventId not found"
    else "Photo $photoId for event $eventId not found"
)
