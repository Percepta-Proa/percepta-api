package com.example.Percepta.dto

data class MissaoResponse(
    val id: String?,
    val analiseId: String,
    val titulo: String,
    val descricao: String,
    val orientacaoPratica: String,
    val concluida: Boolean,
    val concluidaEm: String?
)