package com.evmap.serverapp.features.report.application.query

import com.evmap.serverapp.features.report.api.dto.ViewReportDetails
import com.evmap.serverapp.features.report.application.ReportNotFoundException
import com.evmap.serverapp.features.report.infra.read.ReportReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera szczegóły zgłoszenia dla moderatora. */
@Service
class GetReportDetails(private val readRepo: ReportReadRepository) {
    /**
     * Pobiera szczegóły zgłoszenia dla moderatora.
     *
     * @param reportId identyfikator zgłoszenia.
     */
    fun handle(reportId: Long): ViewReportDetails =
        readRepo.findDetails(reportId) ?: throw ReportNotFoundException(reportId)
}
