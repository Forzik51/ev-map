package com.evmap.serverapp.features.report.application

/** Sygnalizuje naruszenie reguł zgłaszania wydarzeń lub podejmowania decyzji. */
class InvalidReportException(message: String) : RuntimeException(message)

/** Sygnalizuje konflikt z aktualnym stanem decyzji moderacyjnej. */
class ReportConflictException(message: String) : RuntimeException(message)
