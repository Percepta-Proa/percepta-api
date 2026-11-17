package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("missoes")
data class Missao(
    @Id
    val id: String? = null,
    val analiseId: String,
    val titulo: String,
    val descricao: String,
    val estado: EstadoMissao = EstadoMissao.PENDENTE,
    val concluidaEm: String? = null
)
