package com.example.Percepta.controller

import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.genericExceptions.GlobalExceptionHandler
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.EstadoMissao
import com.example.Percepta.service.ServiceMissao
import org.junit.jupiter.api.Test
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class ModelMissaoControllerTest {

    // Service FALSO: aqui não testamos a regra, só a rota HTTP.
    private val service: ServiceMissao = mock(ServiceMissao::class.java)

    // "Cliente HTTP de mentira": simula requisições sem subir o servidor.
    private val mockMvc = MockMvcBuilders
        .standaloneSetup(MissaoController(service))
        .setControllerAdvice(GlobalExceptionHandler())
        .build()

    @Test
    fun `PATCH concluir devolve 200 com a missao atualizada`() {
        // PREPARAR
        val resposta = MissaoResponse(
            id = "1",
            analiseId = "analise-1",
            titulo = "Teste",
            descricao = "Descrição",
            orientacaoPratica = "Orientação prática",
            concluida = true,
            estado = EstadoMissao.CONCLUIDA,
            concluidaEm = "2026-11-16T14:30:00Z"
        )
        Mockito.`when`(service.concluir("1")).thenReturn(resposta)

        // EXECUTAR + CONFERIR
        mockMvc.perform(patch("/api/missoes/1/concluir"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.id").value("1"))
            .andExpect(jsonPath("$.data.estado").value("CONCLUIDA"))
    }

    @Test
    fun `PATCH concluir com id inexistente devolve 404`() {
        // PREPARAR: o service "grita" a exception
        Mockito.`when`(service.concluir("x"))
            .thenThrow(RecursoNaoEncontradoException("Missão x não encontrada"))

        // EXECUTAR + CONFERIR
        mockMvc.perform(patch("/api/missoes/x/concluir"))
            .andExpect(status().isNotFound)
            .andExpect(jsonPath("$.message").value("Missão x não encontrada"))
    }
}