package com.example.Percepta.service

import com.example.Percepta.dto.AnaliseRequest
import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.GerarMissoesResponse
import com.example.Percepta.dto.MissaoGeradaResponse
import com.example.Percepta.ia.dto.AjustesSugeridos
import com.example.Percepta.ia.dto.AlternativaInvestimento
import com.example.Percepta.ia.dto.Investimento
import com.example.Percepta.ia.dto.NotasPostura
import com.example.Percepta.ia.dto.NotasRoupa
import com.example.Percepta.ia.dto.Observacoes
import com.example.Percepta.ia.dto.RespostaIa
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
        request: AnaliseRequest
    ): RespostaIa =
        if (fotoUtilizavel) {
            RespostaIa(
                fotoUtilizavel = true,
                motivoSeNao = null,
                compatibilidadeContextoAlvo = 72,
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
                observacoes = Observacoes(
                    roupa = listOf(
                        "Camiseta lisa combinada com jaqueta leve.",
                        "Acessório colorido visível no pulso."
                    ),
                    postura = listOf(
                        "Ombros levemente projetados para frente.",
                        "Braços relaxados ao lado do corpo."
                    )
                ),
                interpretacaoContextual = "A combinação de peças pode ser percebida como organizada e criativa. " +
                        "A postura pode transmitir um pouco mais de reserva.",
                pontosFortes = listOf(
                    "A combinação de cores está harmônica.",
                    "As peças parecem confortáveis e bem cuidadas."
                ),
                ajustesSugeridos = AjustesSugeridos(
                    roupa = listOf("Experimente fechar a jaqueta para uma aparência mais alinhada."),
                    postura = listOf("Leve os ombros um pouco para trás e mantenha o peito aberto.")
                ),
                investimento = Investimento(
                    semCusto = AlternativaInvestimento(
                        descricao = "Reorganize as peças que você já tem para criar uma combinação mais alinhada.",
                        prioridade = "alta"
                    ),
                    baixoCusto = AlternativaInvestimento(
                        descricao = "Um cinto simples pode valorizar a combinação, sem marca específica.",
                        prioridade = "media"
                    )
                )
            )
        } else {
            RespostaIa(
                fotoUtilizavel = false,
                motivoSeNao = "A foto está muito escura para avaliar a roupa e a postura."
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