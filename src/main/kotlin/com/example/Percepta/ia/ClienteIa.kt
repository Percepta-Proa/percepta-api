package com.example.Percepta.service

import com.example.Percepta.dto.AnaliseRequest
import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.GerarMissoesResponse
import com.example.Percepta.ia.dto.RespostaIa

interface ClienteIa {
    fun analisar(
        request: AnaliseRequest
    ): RespostaIa

    fun gerarMissoes(request: GerarMissoesRequest): GerarMissoesResponse
}