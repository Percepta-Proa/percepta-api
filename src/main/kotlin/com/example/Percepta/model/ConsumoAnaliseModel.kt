package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.CompoundIndex
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant
import java.util.UUID

@Document("consumos_analise")
@CompoundIndex(def = "{'usuarioId': 1, 'periodo': 1}", unique = true)
data class ConsumoAnaliseModel(
    @Id val id: String = UUID.randomUUID().toString(),
    val usuarioId: String,        // X-Device-Id
    val periodo: String,          // "TOTAL" hoje; "2026-11" / "2026-11-25" se virar mensal/diário
    val quantidade: Int = 0,
    val atualizadoEm: Instant = Instant.now()
)
