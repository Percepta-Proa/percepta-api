package com.example.Percepta.service

import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.GerarMissoesResponse
import com.example.Percepta.dto.RespostaIa

interface ClienteIa {
    fun analisar(
        foto: ByteArray,
        tipoFoto: String,
        contextoAlvo: String,
        objetivoAlvo: String
    ): RespostaIa

    fun gerarMissoes(request: GerarMissoesRequest): GerarMissoesResponse
}