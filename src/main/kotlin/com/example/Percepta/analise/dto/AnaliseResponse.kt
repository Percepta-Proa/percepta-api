package com.example.Percepta.dto

import com.example.Percepta.ia.dto.AjustesSugeridos
import com.example.Percepta.ia.dto.AlternativaInvestimento
import com.example.Percepta.ia.dto.EstadoPrincipal
import com.example.Percepta.ia.dto.NotasPostura
import com.example.Percepta.ia.dto.NotasRoupa
import com.example.Percepta.ia.dto.Observacoes
import com.example.Percepta.ia.dto.SituacaoObjetivo
import io.swagger.v3.oas.annotations.media.Schema

@Schema(name = "AnaliseResponse", description = "Resultado completo da análise visual")
data class AnaliseResponse(
    @field:Schema(description = "Identificador da análise", example = "an_001")
    val id: String,

    @field:Schema(description = "Identificador do usuário", example = "usr_001", nullable = true)
    val idUsuario: String? = null,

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

    @field:Schema(description = "Métricas gerais calculadas pelo backend", nullable = true)
    val metricas: MetricasResponse?,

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
    val investimento: InvestimentoResponse?,

    @field:Schema(description = "Dimensão com maior média entre roupa e postura, calculada pelo backend")
    val estadoPrincipal: EstadoPrincipal,

    @field:Schema(description = "Situação do objetivo calculada pelo backend", nullable = true)
    val situacaoObjetivo: SituacaoObjetivo?,

    @field:Schema(description = "Identificador da análise de origem em reavaliações", nullable = true)
    val analiseOrigemId: String? = null,

    @field:Schema(description = "Data de criação da análise em formato ISO-8601", nullable = true)
    val criadaEm: String? = null
)

@Schema(name = "MetricasResponse", description = "Médias de roupa e postura calculadas pelo backend, de 0 a 100")
data class MetricasResponse(
    @field:Schema(example = "47", nullable = true)
    val profissionalismo: Int?,

    @field:Schema(example = "65", nullable = true)
    val confianca: Int?,

    @field:Schema(example = "55", nullable = true)
    val criatividade: Int?,

    @field:Schema(example = "75", nullable = true)
    val versatilidade: Int?
)

@Schema(name = "InvestimentoResponse", description = "Alternativas de melhoria conforme o investimento")
data class InvestimentoResponse(
    val semCusto: AlternativaInvestimento,
    val baixoCusto: AlternativaInvestimento
)