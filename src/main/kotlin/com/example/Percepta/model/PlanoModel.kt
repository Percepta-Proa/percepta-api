package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

enum class PeriodoLimite { TOTAL, DIARIO, MENSAL }

@Document("planos")
data class PlanoModel(
    @Id val id: String = UUID.randomUUID().toString(),
    @Indexed(unique = true) val codigo: String,   // freemium | pro | ultimate
    val nome: String,
    val descricao: String,
    val beneficios: List<String> = emptyList(),
    val limiteAnalises: Int? = null,              // null = sem limite
    val periodoLimite: PeriodoLimite? = null,     // TOTAL | DIARIO | MENSAL
    val ordem: Int,
    var ativo: Boolean = true
)
