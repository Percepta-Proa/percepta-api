package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.NotasPostura
import com.example.Percepta.dto.NotasRoupa
import com.example.Percepta.dto.RespostaIa
import com.example.Percepta.dto.SituacaoObjetivo
import com.example.Percepta.dto.SituacaoDimensao
import com.example.Percepta.util.MarkdownSanitizer
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service

@Service
class ClienteIaStub(
    @Value("\${percepta.ia.stub.foto-utilizavel:true}")
    private val fotoUtilizavel: Boolean
) : ClienteIa {

    override fun analisar(
        foto: ByteArray,
        tipoFoto: String,
        contextoAlvo: String,
        objetivoAlvo: String
    ): RespostaIa =
        if (fotoUtilizavel) {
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
                feedback = MarkdownSanitizer.sanitize(
                    "```json\n{\"feedback\":\"Sua roupa já está perto do objetivo. A postura pode ficar mais aberta.\"}\n```"
                ),
                estadoPrincipal = EstadoPrincipal.CONFIANCA,
                situacaoObjetivo = SituacaoObjetivo(
                    roupa = SituacaoDimensao.PERTO,
                    postura = SituacaoDimensao.A_CAMINHO
                )
            )
        } else {
            RespostaIa(
                fotoUtilizavel = false,
                motivoSeNao = MarkdownSanitizer.sanitize(
                    "```text\nA foto está muito escura para avaliar a roupa e a postura.\n```"
                ),
                roupa = null,
                postura = null,
                compatibilidade = null,
                feedback = null,
                estadoPrincipal = EstadoPrincipal.OUTRO,
                situacaoObjetivo = null
            )
        }
}
