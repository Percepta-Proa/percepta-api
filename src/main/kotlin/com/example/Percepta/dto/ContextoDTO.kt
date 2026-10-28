package com.example.Percepta.dto

data class ContextoRequest(
    val nome: String
)

data class ContextoResponse(
    val id: String,
    val nome: String,
)