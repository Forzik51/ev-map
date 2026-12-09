package com.evmap.serverapp.features.report.application.query

import com.evmap.serverapp.features.report.api.dto.ViewReportCategory
import com.evmap.serverapp.features.report.infra.read.ReportReadRepository
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Pobiera kategorie możliwe do przypisania zgłoszeniom. */
@Service
class GetAllReportCategories(
    private val readRepo: ReportReadRepository,
) {
    /** Pobiera kategorie możliwe do przypisania zgłoszeniom. */
    fun handle(): List<ViewReportCategory> = readRepo.findAllCategories()
}
