package com.evmap.mobileapp.core.data.dto

/** Odpowiedź stronicowana z elementami strony i metadanymi potrzebnymi do dalszego pobierania. */
data class PageResponse<T>(
    val content: List<T>,
    val number: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
    val first: Boolean,
    val last: Boolean
)