package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
import java.util.UUID

//criação do modelo de fluxo de usuário criado✔️
//aceita null -> testar depois

@Document("usuarios")
data class UsuarioModel(
    @Id
    val id: String = UUID.randomUUID().toString(),
    val nome: String,
    val idade: Int
)

