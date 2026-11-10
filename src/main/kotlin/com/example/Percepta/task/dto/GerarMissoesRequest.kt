package com.example.Percepta.task.dto

data class GerarMissoesRequest(
        val objetivo: String,
        val contexto: String,
        val notas: NotasAnalise,
        val situacaoDoObjetivo: String,
        val recomendacoes: List<String>,
        val pistas: List<String>,
        val feedback: String
)

data class NotasAnalise(
    val profissinalismo: Int?,
    val confiancaVisualPercebida: Int?,
    val criatividadeVisual: Int?,
    val versatilidade: Int?,
)