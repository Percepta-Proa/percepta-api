package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.SituacaoDimensao
import com.example.Percepta.dto.SituacaoObjetivo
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
    fun `classifica a situacao da dimensao pelos limites definidos`() {
        assertEquals(SituacaoDimensao.PERTO, calcularSituacaoDimensao(0.0))
        assertEquals(SituacaoDimensao.PERTO, calcularSituacaoDimensao(33.0))
        assertEquals(SituacaoDimensao.A_CAMINHO, calcularSituacaoDimensao(33.1))
        assertEquals(SituacaoDimensao.A_CAMINHO, calcularSituacaoDimensao(66.0))
        assertEquals(SituacaoDimensao.LONGE, calcularSituacaoDimensao(66.1))
        assertEquals(SituacaoDimensao.LONGE, calcularSituacaoDimensao(100.0))
        assertNull(calcularSituacaoDimensao(null))
    }

    @Test
    fun `calcula situacao do objetivo para roupa e postura`() {
        assertEquals(
            SituacaoObjetivo(
                roupa = SituacaoDimensao.PERTO,
                postura = null
            ),
            calcularSituacaoObjetivo(MediasObjetivo(roupa = 20.0, postura = null))
        )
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
