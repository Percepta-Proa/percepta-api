package com.example.Percepta.dto

data class AnaliseResponse(
    val id: String,
    val contextoId: String,
    val objetivoId: String,
    val fotoUtilizavel: Boolean,
    val motivoSeNao: String?,
    val roupa: NotasRoupa?,
    val postura: NotasPostura?,
    val compatibilidade: Int?,
    val feedback: String?,
    val estadoPrincipal: EstadoPrincipal,
    val situacaoObjetivo: SituacaoObjetivo?
)
