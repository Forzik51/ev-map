package com.evmap.serverapp.features.auth.application

/** Sygnalizuje niepowodzenie uwierzytelnienia danymi logowania. */
class InvalidCredentialsException : RuntimeException("Invalid username/email or password")

/** Sygnalizuje odrzucenie tokenu odświeżania sesji. */
class InvalidRefreshTokenException : RuntimeException("Invalid refresh token")
