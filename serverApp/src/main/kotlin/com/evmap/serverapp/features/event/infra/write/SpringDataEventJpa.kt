package com.evmap.serverapp.features.event.infra.write

import org.springframework.data.jpa.repository.JpaRepository

/** Interfejs Spring Data do operacji na encjach wydarzeń. */
interface SpringDataEventJpa : JpaRepository<EventEntity, Long>