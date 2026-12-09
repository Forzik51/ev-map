package com.evmap.serverapp.features.report.api.dto

import com.evmap.serverapp.features.report.domian.ReportStatus
import java.time.OffsetDateTime

/**
 * Reprezentuje zgłoszenie wydarzenia i stan rozpatrzenia w kontrakcie API.
 *
 * @property eventId identyfikator wydarzenia.
 * @property categoryId identyfikator wybranej kategorii.
 * @property userId identyfikator konta użytkownika.
 */
data class ViewReport(
    val id: Long,
    val description: String,
    val eventId: Long,
    val eventName: String,
    val categoryId: Long,
    val categoryName: String,
    val status: ReportStatus,
    val userId: Long,
)

/** Reprezentuje szczegóły zgłoszenia wraz z informacją o decyzji w kontrakcie API. */
data class ViewReportDetails(
    val report: ViewReport,
    val decisions: List<ViewReportDecision>,
)

/**
 * Reprezentuje decyzję podjętą przez moderatora w kontrakcie API.
 *
 * @property moderatorId identyfikator moderatora zapisującego decyzję.
 */
data class ViewReportDecision(
    val id: Long,
    val reason: String,
    val outcome: ReportStatus?,
    val decidedAt: OffsetDateTime?,
    val moderatorId: Long?,
    val moderatorUsername: String?,
    val blockedUntil: OffsetDateTime?,
)
