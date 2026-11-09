package com.example.Percepta.dto

data class RespostaIa(
    val fotoUtilizavel: Boolean,
    val motivoSeNao: String?,
    val roupa: NotasRoupa?,
    val postura: NotasPostura?,
    val compatibilidade: Int?,
    val feedback: String?,
    val estadoPrincipal: EstadoPrincipal,
    val situacaoObjetivo: SituacaoObjetivo?
)

data class NotasRoupa(
    val confianca: Int?,
    val profissionalismo: Int?,
    val criatividade: Int?,
    val versatilidade: Int?
)

data class NotasPostura(
    val confianca: Int?,
    val profissionalismo: Int?,
    val criatividade: Int?
)

data class SituacaoObjetivo(
    val roupa: SituacaoDimensao?,
    val postura: SituacaoDimensao?
)

enum class EstadoPrincipal {
    CONFIANCA,
    PROFISSIONALISMO,
    CRIATIVIDADE,
    OUTRO
}

enum class SituacaoDimensao {
    LONGE,
    A_CAMINHO,
    PERTO
}
