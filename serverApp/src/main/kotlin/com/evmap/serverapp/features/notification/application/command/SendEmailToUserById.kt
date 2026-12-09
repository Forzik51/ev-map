package com.evmap.serverapp.features.notification.application.command

import com.evmap.serverapp.features.notification.api.dto.SendEmailRequest
import com.evmap.serverapp.features.user.infra.read.UserReadRepository
import com.evmap.serverapp.shared.email.application.EmailSenderPort
import com.evmap.serverapp.shared.email.domain.EmailMessage
import org.springframework.stereotype.Service

/** Przypadek użycia warstwy aplikacji. Wysyła wiadomość na adres powiązany ze wskazanym kontem. */
@Service
class SendEmailToUserById(
    private val userReadRepository: UserReadRepository,
    private val emailSender: EmailSenderPort,
) {
    /**
     * Wysyła wiadomość na adres powiązany ze wskazanym kontem.
     *
     * @param userId identyfikator konta użytkownika.
     */
    fun handle(userId: Long, dto: SendEmailRequest) {
        val email = userReadRepository.findEmailByUserId(userId)
        emailSender.send(
            EmailMessage(
                to = email,
                subject = dto.subject,
                body = dto.body,
            )
        )
    }
}
