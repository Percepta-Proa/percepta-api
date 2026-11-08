package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("analises")
data class AnaliseModel(
    @Id
    val id: String? = null,
    val estadoPrincipal: EstadoPrincipal,
    val resultado: Resultado,
)
