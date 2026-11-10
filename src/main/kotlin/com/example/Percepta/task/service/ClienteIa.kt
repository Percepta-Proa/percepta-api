package com.example.Percepta.task.service

import com.example.Percepta.task.dto.GerarMissoesRequest
import com.example.Percepta.task.dto.GerarMissoesResponse

interface Clientela{
    fun gerarMissoes(
        request: GerarMissoesRequest
    ): GerarMissoesResponse
}
