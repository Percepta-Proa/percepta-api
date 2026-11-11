package com.example.Percepta.dto

data class MissaoGeradaResponse(
    val titulo: String,
    val texto: String,
)

data class GerarMissoesResponse(
    val missoes: List<MissaoGeradaResponse>,
)
