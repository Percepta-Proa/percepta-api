package com.example.Percepta.dto

data class ObjetivoRequest(
    val nome: String
)

data class ObjetivoResponse(
    val id: String,
    val nome: String,
)