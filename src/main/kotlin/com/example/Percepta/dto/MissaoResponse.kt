package com.example.Percepta.dto

import com.example.Percepta.model.EstadoMissao

data class MissaoResponse(
    val id: String,
    val analiseId: String,
    val titulo: String,
    val descricao: String,
    val orientacaoPratica: String,
    val concluida: Boolean,
    val estado: EstadoMissao,
    val concluidaEm: String?
)