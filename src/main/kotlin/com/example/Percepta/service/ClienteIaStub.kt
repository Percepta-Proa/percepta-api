package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.NotasPostura
import com.example.Percepta.dto.NotasRoupa
import com.example.Percepta.dto.RespostaIa
import com.example.Percepta.dto.SituacaoObjetivo
import com.example.Percepta.dto.SituacaoDimensao
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import tools.jackson.databind.ObjectMapper

@Service
class ClienteIaStub(
    @Value("\${percepta.ia.stub.foto-utilizavel:true}")
    private val fotoUtilizavel: Boolean,
    private val objectMapper: ObjectMapper
) : ClienteIa {

    override fun analisar(
        foto: ByteArray,
        tipoFoto: String,
        contextoAlvo: String,
        objetivoAlvo: String
    ): String {
        val resposta = if (fotoUtilizavel) {
            RespostaIa(
                fotoUtilizavel = true,
                motivoSeNao = null,
                roupa = NotasRoupa(
                    confianca = 78,
                    profissionalismo = 64,
                    criatividade = 85,
                    versatilidade = 70
                ),
                postura = NotasPostura(
                    confianca = 55,
                    profissionalismo = 60,
                    criatividade = null
                ),
                compatibilidade = 72,
                feedback = "Sua roupa já está perto do objetivo. A postura pode ficar mais aberta.",
                estadoPrincipal = EstadoPrincipal.CONFIANCA,
                situacaoObjetivo = SituacaoObjetivo(
                    roupa = SituacaoDimensao.PERTO,
                    postura = SituacaoDimensao.A_CAMINHO
                )
            )
        } else {
            RespostaIa(
                fotoUtilizavel = false,
                motivoSeNao = "A foto está muito escura para avaliar a roupa e a postura.",
                roupa = null,
                postura = null,
                compatibilidade = null,
                feedback = null,
                estadoPrincipal = EstadoPrincipal.OUTRO,
                situacaoObjetivo = null
            )
        }

        return "```json\n${objectMapper.writeValueAsString(resposta)}\n```"
    }
}
