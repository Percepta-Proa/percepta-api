package com.example.Percepta.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive

data class CriarUsuarioRequest(
    @field:NotBlank(message = "O e-mail não pode ser vazio")
    @field:Email(message = "E-mail inválido")
    val email: String,
    @field:NotBlank(message = "O nome não pode ser vazio")
    val nome: String,
    @field:Positive(message = "Idade deve ser maior que zero")
    val idade: Int
)
