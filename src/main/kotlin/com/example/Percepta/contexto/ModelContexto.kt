package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

@Document("contextos")
data class ModelContexto(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    @Indexed(unique = true)
    val codigo: String,
    var ativo: Boolean = true
)