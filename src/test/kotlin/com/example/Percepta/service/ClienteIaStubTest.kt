package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.SituacaoDimensao
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ClienteIaStubTest {
    private val objectMapper = JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .build()
    private val parser = RespostaIaParser(objectMapper)

    @Test
    fun `analisar retorna resposta completa para foto utilizavel`() {
        val json = ClienteIaStub(fotoUtilizavel = true, objectMapper = objectMapper)
            .analisar(byteArrayOf(1), "image/jpeg", "profissional", "confianca")
        val resposta = parser.parse(json)

        assertTrue(resposta.fotoUtilizavel)
        assertNull(resposta.motivoSeNao)
        assertEquals(78, resposta.roupa?.confianca)
        assertEquals(70, resposta.roupa?.versatilidade)
        assertEquals(60, resposta.postura?.profissionalismo)
        assertEquals(72, resposta.compatibilidade)
        assertEquals(EstadoPrincipal.CONFIANCA, resposta.estadoPrincipal)
        assertEquals(SituacaoDimensao.PERTO, resposta.situacaoObjetivo?.roupa)
        assertEquals(SituacaoDimensao.A_CAMINHO, resposta.situacaoObjetivo?.postura)
        assertNotNull(resposta.feedback)
        assertFalse(resposta.feedback.orEmpty().contains("```"))
    }

    @Test
    fun `analisar retorna resposta completa para foto inutilizavel`() {
        val json = ClienteIaStub(fotoUtilizavel = false, objectMapper = objectMapper)
            .analisar(byteArrayOf(1), "image/jpeg", "profissional", "confianca")
        val resposta = parser.parse(json)

        assertFalse(resposta.fotoUtilizavel)
        assertNotNull(resposta.motivoSeNao)
        assertNull(resposta.roupa)
        assertNull(resposta.postura)
        assertNull(resposta.compatibilidade)
        assertNull(resposta.feedback)
        assertEquals(EstadoPrincipal.OUTRO, resposta.estadoPrincipal)
        assertNull(resposta.situacaoObjetivo)
        assertFalse(resposta.motivoSeNao.orEmpty().contains("```"))
    }
}
