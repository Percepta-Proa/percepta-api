package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

@Document("missoes")
data class ModelMissao(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val analiseId: String,
    val titulo: String,
    val descricao: String,
    val orientacaoPratica: String,
    val estado: EstadoMissao = EstadoMissao.PENDENTE,
    val concluidaEm: String? = null
)
