package com.example.Percepta.task.service

import com.example.Percepta.task.dto.GerarMissoesRequest
import com.example.Percepta.task.dto.GerarMissoesResponse
import com.example.Percepta.task.dto.MissaoGeradaResponse

class ClienteIaStub : Clientela {
    override fun gerarMissoes(request: GerarMissoesRequest): GerarMissoesResponse {
        return GerarMissoesResponse(
            missoes = listOf(
                com.example.Percepta.task.dto.MissaoGeradaResponse(
                    titulo = "Pratique o contato visual",
                    texto = "Durante uma conversa, procure manter contato visual de maneira natural."
                ),
                MissaoGeradaResponse(
                    titulo = "Melhore sua postura",
                    texto = "Mantenha os ombros relaxados durante a apresentação e peito aberto."
                ),
                MissaoGeradaResponse(
                    titulo = "Controle o ritmo da fala",
                    texto = "Pratique pequenas pausas enquanto fala."
                )
            )
        )
    }
}