package com.example.Percepta.dto

import jakarta.validation.constraints.NotBlank

data class ObjetivoRequest(
    @NotBlank
    val nome: String
)
data class ObjetivoResponse(
    @NotBlank
    val id: String,
    @NotBlank
    val nome: String,
    val codigo: String? = null,
    val descricao: String? = null
)