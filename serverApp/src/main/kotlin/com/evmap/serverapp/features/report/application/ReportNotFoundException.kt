package com.evmap.serverapp.features.report.application

/** Sygnalizuje brak zasobu podczas odczytu zgłoszeń i decyzji. */
class ReportNotFoundException(id: Long) : RuntimeException("Report $id not found")
