package com.evmap.serverapp.features.report.application.query

import com.evmap.serverapp.features.report.api.dto.ViewReport
import com.evmap.serverapp.features.report.domian.ReportStatus
import com.evmap.serverapp.features.report.infra.read.ReportReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera stronę zgłoszeń do moderacji. */
@Service
class GetAllReports(
    private val readRepo: ReportReadRepository,
) {
    /** Pobiera stronę zgłoszeń do moderacji. */
    fun handle(status: ReportStatus?): List<ViewReport> = readRepo.findAll(status)
}
