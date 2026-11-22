package com.example.Percepta.service

import com.example.Percepta.dto.AnaliseRequest
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.Test
import org.springframework.mock.web.MockMultipartFile

class ClienteIaStubTest {

    private fun request() = AnaliseRequest(
        foto = MockMultipartFile("foto", "foto.jpg", "image/jpeg", byteArrayOf(1)),
        tipoFoto = "image/jpeg",
        contextoAlvo = "profissional",
        objetivoAlvo = "confianca"
    )

    @Test
    fun `analisar retorna resposta completa para foto utilizavel`() {
        val resposta = ClienteIaStub(fotoUtilizavel = true).analisar(request())

        assertTrue(resposta.fotoUtilizavel)
        assertNull(resposta.motivoSeNao)
        assertEquals(72, resposta.compatibilidadeContextoAlvo)
        assertEquals(78, resposta.roupa?.confianca)
        assertEquals(70, resposta.roupa?.versatilidade)
        assertEquals(60, resposta.postura?.profissionalismo)
        assertNotNull(resposta.observacoes)
        assertNotNull(resposta.interpretacaoContextual)
        assertFalse(resposta.pontosFortes.isNullOrEmpty())
        assertNotNull(resposta.ajustesSugeridos)
        assertNotNull(resposta.investimento)
    }

    @Test
    fun `analisar nao devolve estado nem situacao porque sao derivados pelo backend`() {
        val campos = com.example.Percepta.ia.dto.RespostaIa::class.java.declaredFields.map { it.name }

        assertFalse("estadoPrincipal" in campos)
        assertFalse("situacaoObjetivo" in campos)
        assertFalse("metricas" in campos)
    }

    @Test
    fun `analisar retorna apenas o motivo para foto inutilizavel`() {
        val resposta = ClienteIaStub(fotoUtilizavel = false).analisar(request())

        assertFalse(resposta.fotoUtilizavel)
        assertNotNull(resposta.motivoSeNao)
        assertNull(resposta.roupa)
        assertNull(resposta.postura)
        assertNull(resposta.compatibilidadeContextoAlvo)
        assertNull(resposta.observacoes)
        assertNull(resposta.interpretacaoContextual)
        assertNull(resposta.pontosFortes)
        assertNull(resposta.ajustesSugeridos)
        assertNull(resposta.investimento)
    }
}