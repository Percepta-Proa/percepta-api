package com.example.Percepta.dto

import com.example.Percepta.exception.RespostaIaInvalidaException
import com.example.Percepta.util.MarkdownSanitizer
import com.fasterxml.jackson.annotation.JsonAlias
import io.swagger.v3.oas.annotations.media.Schema

@Schema(name = "RespostaIa", description = "Resultado retornado pelo serviço de análise de imagem")
data class RespostaIa(
    @field:Schema(description = "Indica se a foto pôde ser avaliada", example = "true")
    @param:JsonAlias("foto_utilizavel")
    val fotoUtilizavel: Boolean,
    @field:Schema(description = "Motivo da inutilização da foto, se aplicável", nullable = true)
    @param:JsonAlias("motivo_se_nao")
    val motivoSeNao: String? = null,
    @field:Schema(description = "Notas da roupa", nullable = true)
    val roupa: NotasRoupa? = null,
    @field:Schema(description = "Notas da postura", nullable = true)
    val postura: NotasPostura? = null,
    @field:Schema(description = "Compatibilidade com o contexto, de 0 a 100", minimum = "0", maximum = "100", nullable = true)
    @param:JsonAlias("compatibilidade_contexto_alvo")
    val compatibilidade: Int? = null,
    @field:Schema(description = "Feedback curto em português do Brasil", nullable = true)
    val feedback: String? = null,
    @field:Schema(description = "Objetivo com maior média entre roupa e postura, ou OUTRO")
    @param:JsonAlias("estado_principal")
    val estadoPrincipal: EstadoPrincipal = EstadoPrincipal.OUTRO,
    @field:Schema(description = "Situação da roupa e postura em relação ao objetivo", nullable = true)
    @param:JsonAlias("situacao_objetivo")
    val situacaoObjetivo: SituacaoObjetivo? = null
) {
    fun validate(): RespostaIa {
        if (!fotoUtilizavel) return this

        val notasRoupa = roupa
            ?: throw RespostaIaInvalidaException("A resposta da IA não contém o bloco roupa")
        val notasPostura = postura
            ?: throw RespostaIaInvalidaException("A resposta da IA não contém o bloco postura")

        validarNota("roupa.confianca", notasRoupa.confianca)
        validarNota("roupa.profissionalismo", notasRoupa.profissionalismo)
        validarNota("roupa.criatividade", notasRoupa.criatividade)
        validarNota("roupa.versatilidade", notasRoupa.versatilidade)
        validarNota("postura.confianca", notasPostura.confianca)
        validarNota("postura.profissionalismo", notasPostura.profissionalismo)
        validarNota("postura.criatividade", notasPostura.criatividade)
        validarNota("compatibilidade", compatibilidade)

        return this
    }

    fun sanitized(): RespostaIa = copy(
        motivoSeNao = MarkdownSanitizer.sanitize(motivoSeNao),
        feedback = MarkdownSanitizer.sanitize(feedback)
    )

    private fun validarNota(campo: String, nota: Int?) {
        if (nota != null && nota !in NOTA_MINIMA..NOTA_MAXIMA) {
            throw RespostaIaInvalidaException(
                "A nota '$campo' deve estar entre $NOTA_MINIMA e $NOTA_MAXIMA ou ser null"
            )
        }
    }

    private companion object {
        const val NOTA_MINIMA = 0
        const val NOTA_MAXIMA = 100
    }
}

@Schema(name = "NotasRoupa", description = "Notas da roupa, de 0 a 100; valores nulos indicam informação insuficiente")
data class NotasRoupa(
    @field:Schema(description = "Nota de confiança", example = "78", minimum = "0", maximum = "100", nullable = true)
    val confianca: Int?,
    @field:Schema(description = "Nota de profissionalismo", example = "64", minimum = "0", maximum = "100", nullable = true)
    val profissionalismo: Int?,
    @field:Schema(description = "Nota de criatividade", example = "85", minimum = "0", maximum = "100", nullable = true)
    val criatividade: Int?,
    @field:Schema(description = "Nota de versatilidade", example = "70", minimum = "0", maximum = "100", nullable = true)
    val versatilidade: Int?
)

@Schema(name = "NotasPostura", description = "Notas da postura, de 0 a 100; valores nulos indicam informação insuficiente")
data class NotasPostura(
    @field:Schema(description = "Nota de confiança", example = "55", minimum = "0", maximum = "100", nullable = true)
    val confianca: Int?,
    @field:Schema(description = "Nota de profissionalismo", example = "60", minimum = "0", maximum = "100", nullable = true)
    val profissionalismo: Int?,
    @field:Schema(description = "Nota de criatividade", minimum = "0", maximum = "100", nullable = true)
    val criatividade: Int?
)

@Schema(name = "SituacaoObjetivo", description = "Distância de cada dimensão em relação ao objetivo")
data class SituacaoObjetivo(
    @field:Schema(description = "Situação da roupa em relação ao objetivo", nullable = true)
    val roupa: SituacaoDimensao?,
    @field:Schema(description = "Situação da postura em relação ao objetivo", nullable = true)
    val postura: SituacaoDimensao?
)

@Schema(description = "Dimensão com maior média entre roupa e postura")
enum class EstadoPrincipal {
    CONFIANCA,
    PROFISSIONALISMO,
    CRIATIVIDADE,
    OUTRO
}

@Schema(description = "Proximidade da dimensão em relação ao objetivo")
enum class SituacaoDimensao {
    LONGE,
    A_CAMINHO,
    PERTO
}
