package com.example.Percepta.controller

import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.genericExceptions.GlobalExceptionHandler
import com.example.Percepta.genericExceptions.LimiteAnalisesAtingidoException
import com.example.Percepta.ia.dto.EstadoPrincipal
import com.example.Percepta.service.ServiceAnalise
import com.example.Percepta.service.ServiceLimiteAnalise
import com.example.Percepta.usuario.DispositivoUsuarioIdentificador
import com.example.Percepta.usuario.UsuarioIdentificador
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.anyOrNull
import org.mockito.kotlin.doThrow
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.multipart
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.util.UUID

class AnaliseLimiteControllerTest {

    private val serviceAnalise = mock<ServiceAnalise>()
    private val serviceLimiteAnalise = mock<ServiceLimiteAnalise>()
    private val usuarioIdentificador: UsuarioIdentificador = DispositivoUsuarioIdentificador()

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(
            ControllerAnalise(serviceAnalise, serviceLimiteAnalise, usuarioIdentificador)
        ).setControllerAdvice(GlobalExceptionHandler()).build()
    }

    @Test
    fun `bloqueia 3a analise com 403 e codigo LIMITE_ANALISES_ATINGIDO`() {
        val validDeviceId = UUID.randomUUID().toString()

        doThrow(LimiteAnalisesAtingidoException("Você usou suas 2 análises gratuitas. Conheça nossos planos."))
            .whenever(serviceLimiteAnalise).consumir(validDeviceId)

        mockMvc.perform(
            multipart("/api/analise")
                .file(MockMultipartFile("foto", "foto.jpg", MediaType.IMAGE_JPEG_VALUE, byteArrayOf(1, 2, 3)))
                .header("X-Device-Id", validDeviceId)
                .param("objetivoId", "obj-1")
                .param("contextoId", "ctx-1")
        )
            .andExpect(status().isForbidden)
            .andExpect(jsonPath("$.status").value("error"))
            .andExpect(jsonPath("$.codigo").value("LIMITE_ANALISES_ATINGIDO"))
            .andExpect(jsonPath("$.message").value("Você usou suas 2 análises gratuitas. Conheça nossos planos."))
    }

    @Test
    fun `devolve uso quando execucao da analise falhar`() {
        val validDeviceId = UUID.randomUUID().toString()

        whenever(serviceAnalise.criar(eq(validDeviceId), anyOrNull(), anyOrNull(), any(), anyOrNull()))
            .thenThrow(RuntimeException("Falha ao processar foto"))

        mockMvc.perform(
            multipart("/api/analise")
                .file(MockMultipartFile("foto", "foto.jpg", MediaType.IMAGE_JPEG_VALUE, byteArrayOf(1, 2, 3)))
                .header("X-Device-Id", validDeviceId)
                .param("objetivoId", "obj-1")
                .param("contextoId", "ctx-1")
        )
            .andExpect(status().isInternalServerError)

        verify(serviceLimiteAnalise).consumir(validDeviceId)
        verify(serviceLimiteAnalise).devolver(validDeviceId)
    }
}
