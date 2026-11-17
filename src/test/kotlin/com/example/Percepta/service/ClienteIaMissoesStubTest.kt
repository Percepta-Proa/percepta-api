package com.example.Percepta.service

import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.NotasAnalise
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClienteIaMissoesStubTest {

    @Test
    fun deveGerarTresMissoes() {
        val entrada = GerarMissoesRequest(
            objetivo = "Objetivo",
            contexto = "Contexto",
            notas = NotasAnalise(
                profissinalismo = 5,
                confiancaVisualPercebida = 5,
                criatividadeVisual = 5,
                versatilidade = 5,
                ),
            situacaoDoObjetivo = "Situação do objetivo",
            recomendacoes1 = "Roupa: ${resposta.situacaoObjetivo?.roupa}," +
                    " Postura: ${resposta.situacaoObjetivo?.postura}",
            recomendacoes = listOf("Recomendação 1", "Recomendação 2"),
            pistas = listOf("Pista 1", "Pista 2"),
            feedback = "Feedback"
        )
        val clienteIa = ClienteIaStub(fotoUtilizavel = true)
        val resultado = clienteIa.gerarMissoes(entrada)
        assertEquals(3, resultado.missoes.size)
        resultado.missoes.forEach { missao ->
            assertTrue(missao.titulo.length <= 60)
            assertTrue(missao.texto.length <= 240)
        }
        val outraEntrada = entrada.copy(
            objetivo = "Mlehorar apresentações"
        )
        val outroResultado = clienteIa.gerarMissoes(outraEntrada)
        assertEquals(
            resultado.missoes,
            outroResultado.missoes
        )
    }
}
