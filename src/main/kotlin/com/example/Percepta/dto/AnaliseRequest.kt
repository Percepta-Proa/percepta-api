package com.example.Percepta.dto

data class AnaliseRequest(
    val foto: ByteArray,
    val tipoFoto: String,
    val contextoAlvo: String,
    val objetivoAlvo: String
)
