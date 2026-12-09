package com.evmap.serverapp.features.user.application

/** Sygnalizuje brak zasobu podczas odczytu kont i relacji obserwowania. */
class UserNotFoundException(id: Long) : RuntimeException("User $id not found")
