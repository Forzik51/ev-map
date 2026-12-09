package com.evmap.mobileapp.core.data.dto

/**
 * Reprezentacja wybranego miejsca lub kandydata z wyszukiwania przekazywana przez API.
 *
 * @property candidateId identyfikator kandydata z wyszukiwania miejsc.
 * @property lat szerokość geograficzna w stopniach.
 * @property lng długość geograficzna w stopniach.
 */
data class LocationDto(val id: Long? = null,val candidateId: String? = null,val name: String,val address: String? = null,val kind: String = "PLACE",val geometry: String,val lat: Double,val lng: Double)
/** Opis nowego miejsca z kategorią i geometrią. */
data class CreateLocationRequest(val name: String,val kind: String,val geometry: String,val address: String? = null)
/**
 * Identyfikator kandydata, którego użytkownik potwierdził jako miejsce wydarzenia.
 *
 * @property candidateId identyfikator kandydata z wyszukiwania miejsc.
 */
data class ResolveLocationRequest(val candidateId: String)
/** Propozycja kategorii przedstawiana administratorowi do rozpatrzenia. */
data class CategoryRequestDto(val id: Long? = null,val name: String,val status: String,val reason: String? = null)
/** Reprezentuje tag używany do klasyfikacji wydarzeń w kontrakcie API. */
data class EventTagDto(val id: Long,val name: String)
