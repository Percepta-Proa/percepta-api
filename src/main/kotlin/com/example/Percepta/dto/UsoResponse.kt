package com.example.Percepta.dto

data class UsoResponse(
    val planoCodigo: String,
    val limite: Int?,
    val usadas: Int,
    val restantes: Int?
)
