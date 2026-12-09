package com.evmap.serverapp.shared.email.application

import com.evmap.serverapp.shared.email.domain.EmailMessage

/** Kontrakt warstwy aplikacji do przekazywania wiadomości do systemu pocztowego. */
interface EmailSenderPort {
    /** Przekazuje wiadomość do wysłania w kontekście operacji. */
    fun send(message: EmailMessage)
}
