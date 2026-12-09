package com.evmap.serverapp.features.report.domian

/** Kontrakt warstwy domenowej do zapisu i aktualizacji zgłoszeń i decyzji. */
interface ReportRepositoryPort {
    /** Zapisuje dane zgłoszenia. */
    fun save(report: Report): Long
    /**
     * Usuwa wskazany zapis zgłoszenia.
     *
     * @param reportId identyfikator zgłoszenia.
     */
    fun delete(reportId: Long)
    /**
     * Przyjmuje żądane rozstrzygnięcie i aktualizuje stan odpowiedniego zgłoszenia lub propozycji.
     *
     * @param reportId identyfikator zgłoszenia.
     * @param moderatorId identyfikator moderatora zapisującego decyzję.
     */
    fun decide(reportId: Long, moderatorId: Long, status: ReportStatus, reason: String)
}
