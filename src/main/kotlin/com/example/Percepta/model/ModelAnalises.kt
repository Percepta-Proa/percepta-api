package com.example.Percepta.model

enum class EstadoPrincipal { CONFIANTE, CALMO, NERVOSO, CANSADO, TENSO, OUTRO }
enum class Coluna { ERETA, CURVADA, OUTRO, NAO_OBSERVAVEL }
enum class Ombros { ALINHADOS, CAIDOS, ASSIMETRICOS, OUTRO, NAO_OBSERVAVEL, RELAXADOS }
enum class Cabeca { ALINHADA, PROJETADA, INCLINADA, OUTRO, NAO_OBSERVAVEL }
enum class Bracos { RELAXADOS, CRUZADOS, ABERTOS, NOS_BOLSOS, OUTRO, NAO_OBSERVAVEL }

enum class NivelInvestimento { NENHUM, BAIXO, MEDIO, ALTO, NAO_OBSERVAVEL}

//Postura por partes corporal.

data class Postura(
    val coluna: Coluna? = null,
    val ombros: Ombros? = null,
    val cabeca: Cabeca? = null,
    val bracos: Bracos? = null,
    val nota: Int? = null
)

//Analise de roupa e outros

data class Roupa(
    val estilo: String? = null,
    val nivelInvestimento: NivelInvestimento? = null,
    val nota: Int? = null
)

//Recomendacoes sobre a roupa e motivo

data class RecomendacaoRoupa(
    val item: String,
    val motivo: String? = null
)

//Recomendacoes listando o recomendacao de roupa e outros

data class Recomendacoes(
    val roupa: List<RecomendacaoRoupa> = emptyList(),
    val postura: List<String> = emptyList()
)

data class PistasObservadas(
    val roupa: List<String> = emptyList(),
    val postura: List<String> = emptyList()
)

// Tipo produzido pelo parser da resposta JSON da IA.
// Não contém id nem estadoPrincipal (ficam no AnaliseModel) e nunca guarda foto.
data class Resultado(
    val resumo: String? = null,
    val notaGeral: Int? = null,
    val roupa: Roupa = Roupa(),
    val postura: Postura = Postura(),
    val recomendacoes: Recomendacoes = Recomendacoes(),
    val pistas: PistasObservadas = PistasObservadas()
)