package com.example.Percepta.service

interface ClienteIa {
    fun analisar(
        foto: ByteArray,
        tipoFoto: String,
        contextoAlvo: String,
        objetivoAlvo: String
    ): String
}
