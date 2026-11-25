package com.example.Percepta.dto

import com.example.Percepta.model.PeriodoLimite

data class PlanoResponse(
    val codigo: String,
    val nome: String,
    val descricao: String,
    val beneficios: List<String> = emptyList(),
    val limiteAnalises: Int? = null,
    val periodoLimite: PeriodoLimite? = null
)
