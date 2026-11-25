package com.example.Percepta.task.service

import java.text.Normalizer

object FiltroTermosProibidos {

    private val termosProibidos = setOf(
        "feio",
        "horroroso",
        "inferior",
        "superior",
        "deficiente",
        "pobre",
        "sujo"
    )

    fun contemTermoProibido(texto: String?): Boolean {
        if (texto.isNullOrBlank()) {
            return false
        }

        val textoNormalizado = normalizar(texto)

        return termosProibidos.any { termo ->
            textoNormalizado.contains(normalizar(termo))
        }
    }

    private fun normalizar(texto: String): String {
        return Normalizer
            .normalize(texto.lowercase(), Normalizer.Form.NFD)
            .replace("\\p{M}+".toRegex(), "")
    }
}