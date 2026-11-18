package com.example.Percepta.service

import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.dto.SituacaoDimensao
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test

class ClienteIaStubTest {

    @Test
    fun `analisar retorna resposta completa para foto utilizavel`() {
        val resposta = ClienteIaStub(fotoUtilizavel = true)
            .analisar(byteArrayOf(1), "image/jpeg", "profissional", "confianca")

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
        assertFalse(resposta.feedback!!.startsWith("```"))
        assertFalse(resposta.feedback!!.contains("```"))
    }

    @Test
    fun `analisar retorna resposta completa para foto inutilizavel`() {
        val resposta = ClienteIaStub(fotoUtilizavel = false)
            .analisar(byteArrayOf(1), "image/jpeg", "profissional", "confianca")

        assertFalse(resposta.fotoUtilizavel)
        assertNotNull(resposta.motivoSeNao)
        assertNull(resposta.roupa)
        assertNull(resposta.postura)
        assertNull(resposta.compatibilidade)
        assertNull(resposta.feedback)
        assertEquals(EstadoPrincipal.OUTRO, resposta.estadoPrincipal)
        assertNull(resposta.situacaoObjetivo)
        assertNotNull(resposta.motivoSeNao)
        assertFalse(resposta.motivoSeNao!!.startsWith("```"))
        assertFalse(resposta.motivoSeNao!!.contains("```"))
    }
}
