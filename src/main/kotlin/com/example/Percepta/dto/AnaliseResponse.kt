package com.example.Percepta.dto

import io.swagger.v3.oas.annotations.media.Schema

@Schema(name = "AnaliseResponse", description = "Resultado da análise de uma foto")
data class AnaliseResponse(
    @field:Schema(description = "Identificador da análise", example = "an_001")
    val id: String,
    @field:Schema(description = "Identificador do contexto enviado", example = "a1b2c3")
    val contextoId: String,
    @field:Schema(description = "Identificador do objetivo enviado", example = "j1k2l3")
    val objetivoId: String,
    @field:Schema(description = "Indica se a foto pôde ser avaliada", example = "true")
    val fotoUtilizavel: Boolean,
    @field:Schema(
        description = "Motivo pelo qual a foto não pôde ser avaliada; nulo quando utilizável",
        example = "A foto está muito escura para avaliar a roupa e a postura.",
        nullable = true
    )
    val motivoSeNao: String?,
    @field:Schema(description = "Notas da roupa; nulo quando não há dados suficientes", nullable = true)
    val roupa: NotasRoupa?,
    @field:Schema(description = "Notas da postura; nulo quando não há dados suficientes", nullable = true)
    val postura: NotasPostura?,
    @field:Schema(
        description = "Compatibilidade da imagem com o contexto, de 0 a 100",
        example = "72",
        minimum = "0",
        maximum = "100",
        nullable = true
    )
    val compatibilidade: Int?,
    @field:Schema(description = "Feedback curto em português do Brasil", example = "Sua roupa já está perto do objetivo.", nullable = true)
    val feedback: String?,
    @field:Schema(description = "Objetivo com maior média entre roupa e postura, ou OUTRO", example = "CONFIANCA")
    val estadoPrincipal: EstadoPrincipal,
    @field:Schema(description = "Situação da roupa e da postura em relação ao objetivo", nullable = true)
    val situacaoObjetivo: SituacaoObjetivo?
)
