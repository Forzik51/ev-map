package com.evmap.serverapp.features.report.domian

import com.fasterxml.jackson.annotation.JsonCreator

/** Status rozpatrzenia zgłoszenia niezależny od kategorii zgłoszenia. */
enum class ReportStatus {
    /** Oznacza zgłoszenie oczekujące na rozpatrzenie. */
    OPEN,
    /** Oznacza zgłoszenie uznane i rozpatrzone. */
    RESOLVED,
    /** Oznacza zgłoszenie oddalone przez moderatora. */
    DISMISSED;

    /** Przechowuje deklaracje powiązane z typem [ReportStatus]. */
    companion object {
        /** Odczytuje wartość domenową zapisaną w reprezentacji JSON. */
        @JvmStatic
        @JsonCreator(mode = JsonCreator.Mode.DELEGATING)
        fun fromJson(value: String): ReportStatus = valueOf(value)
    }
}
