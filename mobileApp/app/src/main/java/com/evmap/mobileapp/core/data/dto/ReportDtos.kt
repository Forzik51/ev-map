package com.evmap.mobileapp.core.data.dto

/**
 * Treść zgłoszenia wydarzenia wskazująca kategorię, opis i identyfikator wydarzenia.
 *
 * @property eventId identyfikator wydarzenia.
 * @property categoryId identyfikator wybranej kategorii.
 */
data class CreateReportRequest(
    val description: String,
    val eventId: Long,
    val categoryId: Long,
)

/**
 * Reprezentuje zgłoszenie wydarzenia i stan rozpatrzenia w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property categoryId identyfikator wybranej kategorii.
 * @property userId identyfikator konta użytkownika.
 */
data class ReportDto(
    val id: Long,
    val description: String,
    val eventId: Long,
    val eventName: String,
    val categoryId: Long,
    val categoryName: String,
    val status: ReportStatus,
    val userId: Long,
)

/** Status rozpatrzenia zgłoszenia niezależny od kategorii zgłoszenia. */
enum class ReportStatus {
    /** Oznacza zgłoszenie oczekujące na rozpatrzenie. */
    OPEN,
/** Oznacza zgłoszenie uznane i rozpatrzone. */
RESOLVED,
/** Oznacza zgłoszenie oddalone przez moderatora. */
DISMISSED }

/** Oczekiwany status końcowy zgłoszenia i uzasadnienie decyzji moderatora. */
data class DecideReportRequest(val status: ReportStatus, val reason: String)

/** Reprezentuje szczegóły zgłoszenia wraz z informacją o decyzji w kontrakcie API. */
data class ReportDetailsDto(
    val report: ReportDto,
    val decisions: List<ReportDecisionDto>,
)

/**
 * Reprezentuje decyzję podjętą przez moderatora w kontrakcie API.
 *
 * @property moderatorId identyfikator moderatora zapisującego decyzję.
 */
data class ReportDecisionDto(
    val id: Long,
    val reason: String,
    val outcome: ReportStatus?,
    val decidedAt: String?,
    val moderatorId: Long?,
    val moderatorUsername: String?,
    val blockedUntil: String?,
)

/** Reprezentuje kategorię wybieraną przy zgłoszeniu wydarzenia w kontrakcie API. */
data class ReportCategoryDto(
    val id: Long,
    val name: String,
)

/** Temat i treść wiadomości wysyłanej z panelu administracyjnego. */
data class SendEmailRequest(
    val subject: String,
    val body: String,
)
