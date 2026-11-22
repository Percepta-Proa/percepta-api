package com.example.Percepta.ia.dto

import com.fasterxml.jackson.annotation.JsonProperty
import io.swagger.v3.oas.annotations.media.Schema

@Schema(name = "RespostaIa", description = "Dados retornados pela IA na análise visual")
data class RespostaIa(
    @JsonProperty("foto_utilizavel")
    val fotoUtilizavel: Boolean,

    @JsonProperty("motivo_se_nao")
    val motivoSeNao: String? = null,

    @JsonProperty("compatibilidade_contexto_alvo")
    val compatibilidadeContextoAlvo: Int? = null,

    @JsonProperty("compatibilidade")
    val compatibilidade: Int? = compatibilidadeContextoAlvo,

    @JsonProperty("feedback")
    val feedback: String? = null,

    @JsonProperty("metricas")
    val metricas: MetricasAnalise? = null,

    @JsonProperty("roupa")
    val roupa: NotasRoupa? = null,

    @JsonProperty("postura")
    val postura: NotasPostura? = null,

    @JsonProperty("observacoes")
    val observacoes: Observacoes? = null,

    @JsonProperty("interpretacao_contextual")
    val interpretacaoContextual: String? = null,

    @JsonProperty("pontos_fortes")
    val pontosFortes: List<String>? = null,

    @JsonProperty("ajustes_sugeridos")
    val ajustesSugeridos: AjustesSugeridos? = null,

    @JsonProperty("investimento")
    val investimento: Investimento? = null,

    @JsonProperty("estado_principal")
    val estadoPrincipal: EstadoPrincipal = EstadoPrincipal.OUTRO,

    @JsonProperty("situacao_objetivo")
    val situacaoObjetivo: SituacaoObjetivo? = null
)

@Schema(name = "MetricasAnalise", description = "Métricas gerais da apresentação visual")
data class MetricasAnalise(
    @JsonProperty("profissionalismo_percebido")
    val profissionalismoPercebido: Int?,

    @JsonProperty("confianca_visual_percebida")
    val confiancaVisualPercebida: Int?,

    @JsonProperty("criatividade_visual")
    val criatividadeVisual: Int?,

    @JsonProperty("versatilidade")
    val versatilidade: Int?
)

@Schema(name = "NotasRoupa", description = "Notas observáveis relacionadas à roupa")
data class NotasRoupa(
    @JsonProperty("confianca")
    val confianca: Int?,

    @JsonProperty("profissionalismo")
    val profissionalismo: Int?,

    @JsonProperty("criatividade")
    val criatividade: Int?,

    @JsonProperty("versatilidade")
    val versatilidade: Int?
)

@Schema(name = "NotasPostura", description = "Notas observáveis relacionadas à postura")
data class NotasPostura(
    @JsonProperty("confianca")
    val confianca: Int?,

    @JsonProperty("profissionalismo")
    val profissionalismo: Int?,

    @JsonProperty("criatividade")
    val criatividade: Int? = null
)

@Schema(name = "Observacoes", description = "Observações visuais separadas por elemento")
data class Observacoes(
    @JsonProperty("roupa")
    val roupa: List<String>,

    @JsonProperty("postura")
    val postura: List<String>
)

@Schema(name = "AjustesSugeridos", description = "Ajustes sugeridos separados por elemento")
data class AjustesSugeridos(
    @JsonProperty("roupa")
    val roupa: List<String>,

    @JsonProperty("postura")
    val postura: List<String>
)

@Schema(name = "Investimento", description = "Alternativas de melhoria conforme o investimento")
data class Investimento(
    @JsonProperty("sem_custo")
    val semCusto: AlternativaInvestimento,

    @JsonProperty("baixo_custo")
    val baixoCusto: AlternativaInvestimento
)

@Schema(name = "AlternativaInvestimento")
data class AlternativaInvestimento(
    @JsonProperty("descricao")
    val descricao: String,

    @JsonProperty("prioridade")
    val prioridade: String
)

@Schema(name = "SituacaoObjetivo", description = "Situação calculada pelo backend")
data class SituacaoObjetivo(
    val roupa: SituacaoDimensao?,
    val postura: SituacaoDimensao?
)

@Schema(description = "Dimensão com maior média entre roupa e postura")
enum class EstadoPrincipal {
    CONFIANCA,
    PROFISSIONALISMO,
    CRIATIVIDADE,
    OUTRO
}

@Schema(description = "Proximidade da dimensão em relação à meta")
enum class SituacaoDimensao {
    LONGE,
    A_CAMINHO,
    PERTO,
    ATINGIDO
}