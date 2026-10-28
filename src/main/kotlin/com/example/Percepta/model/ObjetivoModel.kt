package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

@Document("objetivos")
data class ObjetivoModel(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val codigo: String,
    var ativo: Boolean = true
)
