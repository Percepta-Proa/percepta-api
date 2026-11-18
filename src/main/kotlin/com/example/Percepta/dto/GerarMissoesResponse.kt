package com.example.Percepta.dto

data class MissaoGeradaResponse(
    val titulo: String,
    val texto: String,
    val orientacaoPratica: String
)

data class GerarMissoesResponse(
    val missoes: List<MissaoGeradaResponse>,
)


