package com.example.Percepta.service

import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.GerarMissoesResponse
import com.example.Percepta.dto.MissaoGeradaResponse
import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.NotasPostura
import com.example.Percepta.dto.NotasRoupa
import com.example.Percepta.dto.RespostaIa
import com.example.Percepta.dto.SituacaoObjetivo
import com.example.Percepta.dto.SituacaoDimensao
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.stereotype.Service

@Service
@ConditionalOnProperty(
    name = ["percepta.ia.provider"],
    havingValue = "stub",
    matchIfMissing = true
)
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

    override fun gerarMissoes(request: GerarMissoesRequest): GerarMissoesResponse =
        GerarMissoesResponse(
            missoes = listOf(
                MissaoGeradaResponse(
                    titulo = "Pratique o contato visual",
                    texto = "Durante uma conversa, procure manter contato visual de maneira natural.",
                    orientacaoPratica = "Pratique durante uma conversa de cinco minutos."
                ),
                MissaoGeradaResponse(
                    titulo = "Melhore sua postura",
                    texto = "Mantenha os ombros relaxados durante a apresentação e peito aberto.",
                    orientacaoPratica = "Pratique em frente ao espelho antes de sair de casa."

                ),
                MissaoGeradaResponse(
                    titulo = "Controle o ritmo da fala",
                    texto = "Pratique pequenas pausas enquanto fala.",
                    orientacaoPratica = "Grave um áudio e observe o ritmo da sua fala."
                )
            )
        )
}
