package com.example.Percepta

import com.example.Percepta.controller.AnaliseController
import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.dto.EstadoPrincipal
import com.example.Percepta.service.ServiceAnalise
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders

class AnaliseControllerTest {
    private val service = mock<ServiceAnalise>()
    private val mockMvc = MockMvcBuilders.standaloneSetup(AnaliseController(service)).build()

    @Test
    fun `recebe objetivo contexto e foto como multipart`() {
        whenever(service.criar(eq("objetivo-1"), eq("contexto-1"), any())).thenReturn(
            AnaliseResponse(
                id = "analise-1",
                contextoId = "contexto-1",
                objetivoId = "objetivo-1",
                fotoUtilizavel = true,
                motivoSeNao = null,
                roupa = null,
                postura = null,
                compatibilidade = null,
                feedback = null,
                estadoPrincipal = EstadoPrincipal.OUTRO,
                situacaoObjetivo = null
            )
        )

        mockMvc.perform(
            multipart("/api/analises")
                .file(MockMultipartFile("foto", "foto.jpg", MediaType.IMAGE_JPEG_VALUE, byteArrayOf(1, 2, 3)))
                .param("objetivoId", "objetivo-1")
                .param("contextoId", "contexto-1")
        )
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.id").value("analise-1"))
            .andExpect(jsonPath("$.contextoId").value("contexto-1"))
            .andExpect(jsonPath("$.objetivoId").value("objetivo-1"))
            .andExpect(jsonPath("$.fotoUtilizavel").value(true))
    }
}
