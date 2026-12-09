package com.evmap.serverapp.features.search.api.dto

/**
 * Reprezentuje lokalizację zwróconą w wynikach wyszukiwania w kontrakcie API.
 *
 * @property categoryId identyfikator wybranej kategorii.
 */
data class ViewSearchLocation(
    val id: Long,
    val name: String,
    val categoryId: Long,
    val categoryName: String?,
)
