package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.NotasPostura
import com.example.Percepta.dto.NotasRoupa
import com.example.Percepta.dto.SituacaoDimensao
import com.example.Percepta.dto.SituacaoObjetivo

data class MediasObjetivo(
    val roupa: Double?,
    val postura: Double?
)

fun calcularMediasObjetivo(
    notasRoupa: Iterable<Int?>,
    notasPostura: Iterable<Int?>
): MediasObjetivo = MediasObjetivo(
    roupa = notasRoupa.mediaIgnorandoNulos(),
    postura = notasPostura.mediaIgnorandoNulos()
)

fun extrairNotasObjetivo(
    codigoObjetivo: String,
    notasRoupa: NotasRoupa?,
    notasPostura: NotasPostura?
): MediasObjetivo {
    val notasPorObjetivo = when (codigoObjetivo.trim().lowercase()) {
        "confianca" -> notasRoupa?.confianca to notasPostura?.confianca
        "profissionalismo" -> notasRoupa?.profissionalismo to notasPostura?.profissionalismo
        "criatividade" -> notasRoupa?.criatividade to notasPostura?.criatividade
        else -> throw IllegalArgumentException(
            "Código de objetivo desconhecido: '$codigoObjetivo'. " +
                "Valores aceitos: confianca, profissionalismo, criatividade."
        )
    }

    return MediasObjetivo(
        roupa = notasPorObjetivo.first?.toDouble(),
        postura = notasPorObjetivo.second?.toDouble()
    )
}

fun calcularSituacaoDimensao(media: Double?): SituacaoDimensao? = media?.let {
    when {
        it <= 33 -> SituacaoDimensao.PERTO
        it <= 66 -> SituacaoDimensao.A_CAMINHO
        else -> SituacaoDimensao.LONGE
    }
}

fun calcularSituacaoObjetivo(medias: MediasObjetivo): SituacaoObjetivo = SituacaoObjetivo(
    roupa = calcularSituacaoDimensao(medias.roupa),
    postura = calcularSituacaoDimensao(medias.postura)
)

private fun Iterable<Int?>.mediaIgnorandoNulos(): Double? {
    val notasValidas = filterNotNull()
    return notasValidas.takeIf { it.isNotEmpty() }?.average()
}

fun calcularEstadoPrincipal(
    mediaConfianca: Double?,
    mediaProfissionalismo: Double?,
    mediaCriatividade: Double?
): EstadoPrincipal {
    val medias = mapOf(
        EstadoPrincipal.CONFIANCA to mediaConfianca,
        EstadoPrincipal.PROFISSIONALISMO to mediaProfissionalismo,
        EstadoPrincipal.CRIATIVIDADE to mediaCriatividade
    )
    val maiorMedia = medias.values.filterNotNull().maxOrNull() ?: return EstadoPrincipal.OUTRO
    if (maiorMedia < 41) return EstadoPrincipal.OUTRO

    val estadosComMaiorMedia = medias.filterValues { it == maiorMedia }.keys
    return estadosComMaiorMedia.singleOrNull() ?: EstadoPrincipal.OUTRO
}
