package com.example.Percepta.model

enum class EstadoPrincipal { CONFIANTE, CALMO, NERVOSO, CANSADO, TENSO, OUTRO }
enum class Coluna { ERETA, CURVADA, OUTRO, NAO_OBSERVAVEL }
enum class Ombros { ALINHADOS, CAIDOS, ASIMETRICOS, OUTRO, NAO_OBSERVAVEL, RELAXADOS }
enum class Cabeca { ALINHADA, PROJETADA, INCLINADA, OUTRO, NAO_OBSERVAVEL }
enum class Bracos { RELAXADOS, CRUZADOS, ABERTOS, NOS_BOLSOS, OUTRO, NAO_OBSERVAVEL }

enum class NivelInvestimento { NENHUM, BAIXO, MEDIO, ALTO, NAO_OBSERVAVEL }

data class Postura(
    val coluna: Coluna? = null,
    val ombros: Ombros? = null,
    val cabeca: Cabeca? = null,
    val bracos: Bracos? = null,
    val nota: Int? = null
)

data class Roupa(
    val estilo: String? = null,
    val nivelInvestimento: NivelInvestimento? = null,
    val nota: Int? = null
)

data class RecomendacaoRoupa(
    val item: String,
    val motivo: String? = null
)

data class Recomendacoes(
    val roupa: List<RecomendacaoRoupa> = emptyList(),
    val postura: List<String> = emptyList()
)

data class PistasObservadas(
    val roupa: List<String> = emptyList(),
    val postura: List<String> = emptyList()
)

data class Resultado(
    val resumo: String? = null,
    val notaGeral: Int? = null,
    val roupa: Roupa = Roupa(),
    val postura: Postura = Postura(),
    val recomendacoes: Recomendacoes = Recomendacoes(),
    val pistas: PistasObservadas = PistasObservadas()
)
