package com.example.Percepta.model

import com.example.Percepta.ia.dto.RespostaIa
import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.time.Instant
import java.util.UUID

@Document("analises")
data class ModelAnalise(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val idUsuario: String,
    val objetivo: ObjetivoModel,
    val contexto: ModelContexto,
    val resultado: Resultado? = null,
    val ilustracao: String? = null,
    val estadoPrincipal: EstadoPrincipal? = null,
    val analiseOrigemId: String? = null,
    val criadaEm: Instant = Instant.now(),
    val respostaIa: RespostaIa? = null,
    val ativo: Boolean = true
)
