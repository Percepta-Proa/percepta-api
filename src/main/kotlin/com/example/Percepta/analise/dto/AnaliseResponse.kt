package com.example.Percepta.dto

import com.example.Percepta.ia.dto.AjustesSugeridos
import com.example.Percepta.ia.dto.EstadoPrincipal
import com.example.Percepta.ia.dto.Investimento
import com.example.Percepta.ia.dto.MetricasAnalise
import com.example.Percepta.ia.dto.NotasPostura
import com.example.Percepta.ia.dto.NotasRoupa
import com.example.Percepta.ia.dto.Observacoes
import com.example.Percepta.ia.dto.SituacaoObjetivo
import io.swagger.v3.oas.annotations.media.Schema

@Schema(name = "AnaliseResponse", description = "Resultado completo da análise visual")
data class AnaliseResponse(
    @field:Schema(description = "Identificador da análise", example = "an_001")
    val id: String,

    @field:Schema(description = "Identificador do contexto", example = "ctx_001")
    val contextoId: String,

    @field:Schema(description = "Identificador do objetivo", example = "obj_001")
    val objetivoId: String,

    @field:Schema(description = "Indica se a fotografia pode ser utilizada", example = "true")
    val fotoUtilizavel: Boolean,

    @field:Schema(description = "Motivo da inutilização da foto", nullable = true)
    val motivoSeNao: String?,

    @field:Schema(description = "Compatibilidade com o contexto, de 0 a 100", nullable = true)
    val compatibilidadeContextoAlvo: Int?,

    @field:Schema(description = "Métricas gerais da apresentação", nullable = true)
    val metricas: MetricasAnalise?,

    @field:Schema(description = "Notas da roupa", nullable = true)
    val roupa: NotasRoupa?,

    @field:Schema(description = "Notas da postura", nullable = true)
    val postura: NotasPostura?,

    @field:Schema(description = "Observações sobre roupa e postura", nullable = true)
    val observacoes: Observacoes?,

    @field:Schema(description = "Interpretação contextual", nullable = true)
    val interpretacaoContextual: String?,

    @field:Schema(description = "Pontos fortes observados", nullable = true)
    val pontosFortes: List<String>?,

    @field:Schema(description = "Ajustes sugeridos", nullable = true)
    val ajustesSugeridos: AjustesSugeridos?,

    @field:Schema(description = "Alternativas de investimento", nullable = true)
    val investimento: Investimento?,

    @field:Schema(description = "Dimensão com maior média entre roupa e postura")
    val estadoPrincipal: EstadoPrincipal,

    @field:Schema(description = "Situação do objetivo calculada pelo backend", nullable = true)
    val situacaoObjetivo: SituacaoObjetivo?
)