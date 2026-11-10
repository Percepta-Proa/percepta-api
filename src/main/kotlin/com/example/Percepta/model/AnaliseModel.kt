package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant
import java.util.UUID

@Document("analises")
data class AnaliseModel(
    @Id
    val id: UUID? = null,
    val objetivo: ObjetivoModel,
    val contexto: ContextoModel,
    val resultado: Resultado,
    val ilustracao: String,
    val estadoPrincipal: EstadoPrincipal,
    val analiseOrigemId: UUID? = null,
    val criadaEm: Instant = Instant.now()

)
