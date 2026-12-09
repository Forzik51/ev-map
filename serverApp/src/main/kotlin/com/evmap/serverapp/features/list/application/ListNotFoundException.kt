package com.evmap.serverapp.features.list.application

/** Sygnalizuje brak zasobu podczas odczytu list i przypisanych wydarzeń. */
class ListNotFoundException(id: Long) : RuntimeException("List $id not found")
