package com.evmap.serverapp.features.user.application

/**
 * Sygnalizuje brak zasobu podczas odczytu kont i relacji obserwowania.
 *
 * @param userId identyfikator konta użytkownika.
 */
class UserPhotoNotFoundException(userId: Long) : RuntimeException("Photo for user $userId not found")
