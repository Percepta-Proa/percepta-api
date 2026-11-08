package com.example.Percepta.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document
//criação do modelo de fluxo de usuário criado✔️
//aceita null -> testar depois

@Document("usuarios")
data class UsuarioModel(

    @Id
    val id: String? = null,
    val nome: String,
    val idade: Int

)

