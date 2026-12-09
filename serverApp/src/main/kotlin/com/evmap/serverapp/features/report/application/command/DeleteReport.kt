package com.evmap.serverapp.features.report.application.command

import com.evmap.serverapp.features.report.domian.ReportRepositoryPort
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Usuwa zgłoszenie w granicach dopuszczonych przez reguły moderacji. */
@Service
class DeleteReport(
    private val repo: ReportRepositoryPort,
) {
    /**
     * Usuwa zgłoszenie w granicach dopuszczonych przez reguły moderacji.
     *
     * @param reportId identyfikator zgłoszenia.
     */
    fun handle(reportId: Long) {
        repo.delete(reportId)
    }
}
