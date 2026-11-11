package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal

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
