package com.example.Percepta.service

import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.NotasAnalise
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals
import kotlin.test.assertTrue

class ClienteIaMissoesStubTest {

    @Test
    fun deveGerarTresMissoes() {
        val request = GerarMissoesRequest(
            objetivo = "Confiança",
            contexto = "Profissional",
            notas = NotasAnalise(
                profissinalismo = 64,
                confiancaVisualPercebida = 78,
                criatividadeVisual = 85,
                versatilidade = 70
            ),
            situacaoDoObjetivo = "PERTO",
            recomendacoes = emptyList(),
            pistas = emptyList(),
            feedback = "Melhore sua postura"
        )

        val clienteIa = ClienteIaStub(fotoUtilizavel = true)
        val resultado = clienteIa.gerarMissoes(request)
        assertEquals(3, resultado.missoes.size)
        resultado.missoes.forEach { missao ->
            assertTrue(missao.titulo.length <= 60)
            assertTrue(missao.texto.length <= 240)
        }
        val outraEntrada = request.copy(
            objetivo = "Mlehorar apresentações"
        )
        val outroResultado = clienteIa.gerarMissoes(outraEntrada)
        assertEquals(
            resultado.missoes,
            outroResultado.missoes
        )
    }
}
