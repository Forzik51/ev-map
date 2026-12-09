package com.evmap.serverapp.features.user.application

/** Sygnalizuje, że wybranej nazwy nie można przypisać do konta. */
class UsernameUnavailableException : RuntimeException("This username is already taken")
