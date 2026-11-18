package com.example.Percepta.dto

import com.example.Percepta.model.EstadoMissao

data class MissaoResponse(
    val id: String,
    val titulo: String,
    val descricao: String,
    val estado: EstadoMissao,
    val concluidaEm: String?
    //String? pois ainda não tem data, no início será nula
)