package com.evmap.serverapp

import org.springframework.boot.autoconfigure.SpringBootApplication
import org.springframework.boot.runApplication

/** Główna konfiguracja i punkt uruchomienia kontekstu Spring Boot. */
@SpringBootApplication
class ServerAppApplication

/** Uruchamia aplikację Spring Boot z przekazanymi argumentami procesu. */
fun main(args: Array<String>) {
    runApplication<ServerAppApplication>(*args)
}
