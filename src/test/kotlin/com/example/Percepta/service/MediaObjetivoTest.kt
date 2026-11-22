package com.example.Percepta.service

import com.example.Percepta.ia.dto.EstadoPrincipal
import com.example.Percepta.ia.dto.NotasPostura
import com.example.Percepta.ia.dto.NotasRoupa
import com.example.Percepta.ia.dto.RespostaIa
import com.example.Percepta.ia.dto.SituacaoDimensao
import com.example.Percepta.ia.dto.SituacaoObjetivo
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
    fun `extrai as notas correspondentes ao codigo do objetivo`() {
        val roupa = NotasRoupa(
            confianca = 70,
            profissionalismo = 60,
            criatividade = 50,
            versatilidade = 40
        )
        val postura = NotasPostura(confianca = 30, profissionalismo = 20, criatividade = 10)

        assertEquals(MediasObjetivo(70.0, 30.0), extrairNotasObjetivo("confianca", roupa, postura))
        assertEquals(MediasObjetivo(60.0, 20.0), extrairNotasObjetivo("profissionalismo", roupa, postura))
        assertEquals(MediasObjetivo(50.0, 10.0), extrairNotasObjetivo("criatividade", roupa, postura))
    }

    @Test
    fun `informa claramente quando o codigo do objetivo e desconhecido`() {
        val erro = org.junit.jupiter.api.Assertions.assertThrows(IllegalArgumentException::class.java) {
            extrairNotasObjetivo("objetivo-inexistente", null, null)
        }

        assertEquals(
            "Código de objetivo desconhecido: 'objetivo-inexistente'. " +
                    "Valores aceitos: confianca, profissionalismo, criatividade.",
            erro.message
        )
    }

    @Test
    fun `classifica a situacao da dimensao pelos limites definidos`() {
        assertEquals(SituacaoDimensao.LONGE, calcularSituacaoDimensao(0.0))
        assertEquals(SituacaoDimensao.LONGE, calcularSituacaoDimensao(33.0))
        assertEquals(SituacaoDimensao.A_CAMINHO, calcularSituacaoDimensao(34.0))
        assertEquals(SituacaoDimensao.A_CAMINHO, calcularSituacaoDimensao(66.9))
        assertEquals(SituacaoDimensao.PERTO, calcularSituacaoDimensao(67.0))
        assertEquals(SituacaoDimensao.PERTO, calcularSituacaoDimensao(100.0))
        assertNull(calcularSituacaoDimensao(null))
    }

    @Test
    fun `calcula situacao do objetivo para roupa e postura`() {
        assertEquals(
            SituacaoObjetivo(
                roupa = SituacaoDimensao.PERTO,
                postura = null
            ),
            calcularSituacaoObjetivo(MediasObjetivo(roupa = 80.0, postura = null))
        )
    }

    @Test
    fun `retorna null para as duas dimensoes quando todas as medias sao null`() {
        assertEquals(
            SituacaoObjetivo(roupa = null, postura = null),
            calcularSituacaoObjetivo(MediasObjetivo(roupa = null, postura = null))
        )
    }

    @Test
    fun `classifica roupa como perto e postura como longe`() {
        assertEquals(
            SituacaoObjetivo(
                roupa = SituacaoDimensao.PERTO,
                postura = SituacaoDimensao.LONGE
            ),
            calcularSituacaoObjetivo(MediasObjetivo(roupa = 80.0, postura = 20.0))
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
    fun `retorna outro quando todas as medias do estado sao null`() {
        assertEquals(EstadoPrincipal.OUTRO, calcularEstadoPrincipal(null, null, null))
    }

    @Test
    fun `retorna outro quando a maior media fica abaixo do minimo de 41`() {
        assertEquals(EstadoPrincipal.OUTRO, calcularEstadoPrincipal(40.0, 30.0, null))
    }

    @Test
    fun `desempata por confianca profissionalismo criatividade quando nao ha objetivo`() {
        assertEquals(EstadoPrincipal.CONFIANCA, calcularEstadoPrincipal(60.0, 60.0, 20.0))
        assertEquals(EstadoPrincipal.PROFISSIONALISMO, calcularEstadoPrincipal(20.0, 60.0, 60.0))
        assertEquals(EstadoPrincipal.CONFIANCA, calcularEstadoPrincipal(60.0, 60.0, 60.0))
    }

    @Test
    fun `desempata pelo objetivo do usuario quando ele esta entre os empatados`() {
        assertEquals(
            EstadoPrincipal.PROFISSIONALISMO,
            calcularEstadoPrincipal(60.0, 60.0, 20.0, EstadoPrincipal.PROFISSIONALISMO)
        )
        assertEquals(
            EstadoPrincipal.CRIATIVIDADE,
            calcularEstadoPrincipal(85.0, 50.0, 85.0, EstadoPrincipal.CRIATIVIDADE)
        )
    }

    @Test
    fun `ignora o objetivo quando ele nao esta entre os empatados`() {
        assertEquals(
            EstadoPrincipal.CONFIANCA,
            calcularEstadoPrincipal(60.0, 60.0, 20.0, EstadoPrincipal.CRIATIVIDADE)
        )
    }

    @Test
    fun `objetivo nao altera o resultado quando nao ha empate`() {
        assertEquals(
            EstadoPrincipal.CRIATIVIDADE,
            calcularEstadoPrincipal(50.0, 60.0, 85.0, EstadoPrincipal.CONFIANCA)
        )
    }

    @Test
    fun `objetivo nao evita outro quando a maior media fica abaixo de 41`() {
        assertEquals(
            EstadoPrincipal.OUTRO,
            calcularEstadoPrincipal(40.0, 40.0, null, EstadoPrincipal.CONFIANCA)
        )
    }

    @Test
    fun `mapeia o codigo do objetivo para o estado`() {
        assertEquals(EstadoPrincipal.CONFIANCA, estadoDoObjetivo("confianca"))
        assertEquals(EstadoPrincipal.PROFISSIONALISMO, estadoDoObjetivo(" Profissionalismo "))
        assertEquals(EstadoPrincipal.CRIATIVIDADE, estadoDoObjetivo("CRIATIVIDADE"))
        assertNull(estadoDoObjetivo("trabalho"))
    }

    @Test
    fun `calcula as medias por dimensao ignorando notas nulas`() {
        val medias = calcularMediasDimensao(
            NotasRoupa(confianca = 78, profissionalismo = 64, criatividade = 85, versatilidade = 70),
            NotasPostura(confianca = 55, profissionalismo = 60, criatividade = null)
        )

        assertEquals(66.5, medias.confianca)
        assertEquals(62.0, medias.profissionalismo)
        assertEquals(85.0, medias.criatividade)
    }

    @Test
    fun `derivar calcula medias estado e situacao a partir da resposta da ia`() {
        val resposta = RespostaIa(
            fotoUtilizavel = true,
            roupa = NotasRoupa(confianca = 78, profissionalismo = 64, criatividade = 85, versatilidade = 70),
            postura = NotasPostura(confianca = 55, profissionalismo = 60, criatividade = null)
        )

        val derivados = derivar("confianca", resposta)

        assertEquals(66.5, derivados.medias.confianca)
        assertEquals(EstadoPrincipal.CRIATIVIDADE, derivados.estado)
        assertEquals(
            SituacaoObjetivo(roupa = SituacaoDimensao.PERTO, postura = SituacaoDimensao.A_CAMINHO),
            derivados.situacao
        )
    }

    @Test
    fun `derivar usa o objetivo para desempatar o estado`() {
        val resposta = RespostaIa(
            fotoUtilizavel = true,
            roupa = NotasRoupa(confianca = 60, profissionalismo = 60, criatividade = 20, versatilidade = 50),
            postura = NotasPostura(confianca = 60, profissionalismo = 60, criatividade = null)
        )

        assertEquals(EstadoPrincipal.CONFIANCA, derivar("confianca", resposta).estado)
        assertEquals(EstadoPrincipal.PROFISSIONALISMO, derivar("profissionalismo", resposta).estado)
    }

    @Test
    fun `derivar retorna outro e situacao nula para foto inutilizavel ou ausente`() {
        val esperado = Derivados(MediasDimensao(null, null, null), EstadoPrincipal.OUTRO, null)

        assertEquals(esperado, derivar("confianca", RespostaIa(fotoUtilizavel = false)))
        assertEquals(esperado, derivar("confianca", null))
    }

    @Test
    fun `derivar retorna outro quando a resposta utilizavel nao tem notas`() {
        val derivados = derivar("confianca", RespostaIa(fotoUtilizavel = true))

        assertEquals(EstadoPrincipal.OUTRO, derivados.estado)
        assertEquals(SituacaoObjetivo(roupa = null, postura = null), derivados.situacao)
    }

    @Test
    fun `derivar nao falha com codigo de objetivo desconhecido`() {
        val resposta = RespostaIa(
            fotoUtilizavel = true,
            roupa = NotasRoupa(confianca = 70, profissionalismo = 50, criatividade = 40, versatilidade = 60),
            postura = NotasPostura(confianca = 70, profissionalismo = 50, criatividade = null)
        )

        val derivados = derivar("trabalho", resposta)

        assertEquals(EstadoPrincipal.CONFIANCA, derivados.estado)
        assertNull(derivados.situacao)
    }
}