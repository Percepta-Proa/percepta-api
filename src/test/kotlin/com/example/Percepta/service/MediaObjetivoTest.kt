package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Test

class MediaObjetivoTest {

    @Test
    fun `calcula medias ignorando notas nulas`() {
        val medias = calcularMediasObjetivo(
            notasRoupa = listOf(80, null, 60),
            notasPostura = listOf(null, 50, 70)
        )

        assertEquals(70.0, medias.roupa)
        assertEquals(60.0, medias.postura)
    }

    @Test
    fun `retorna null quando nao ha notas validas para o objetivo`() {
        val medias = calcularMediasObjetivo(
            notasRoupa = listOf(null, null),
            notasPostura = emptyList()
        )

        assertNull(medias.roupa)
        assertNull(medias.postura)
    }

    @Test
    fun `retorna o estado com maior media quando atinge 41`() {
        assertEquals(
            EstadoPrincipal.PROFISSIONALISMO,
            calcularEstadoPrincipal(
                mediaConfianca = 40.0,
                mediaProfissionalismo = 41.0,
                mediaCriatividade = null
            )
        )
    }

    @Test
    fun `retorna outro para media abaixo de 41 ou empate`() {
        assertEquals(
            EstadoPrincipal.OUTRO,
            calcularEstadoPrincipal(40.0, 30.0, null)
        )
        assertEquals(
            EstadoPrincipal.OUTRO,
            calcularEstadoPrincipal(60.0, 60.0, 20.0)
        )
    }
}
