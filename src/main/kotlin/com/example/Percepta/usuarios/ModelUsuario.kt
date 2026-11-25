package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.index.Indexed
import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

@Document("usuarios")
data class ModelUsuario(
    @Id
    val id: String = UUID.randomUUID().toString(),
    @Indexed(unique = true)
    val email: String,
    val nome: String,
    val idade: Int,
    val ativo: Boolean = true,
    val plano: String = "FREE"
)