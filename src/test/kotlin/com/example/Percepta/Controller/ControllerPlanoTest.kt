package com.example.Percepta.controller

import com.example.Percepta.dto.PlanoResponse
import com.example.Percepta.dto.UsoResponse
import com.example.Percepta.genericExceptions.GlobalExceptionHandler
import com.example.Percepta.genericExceptions.IdentificadorUsuarioInvalidoException
import com.example.Percepta.model.PeriodoLimite
import com.example.Percepta.service.ServiceLimiteAnalise
import com.example.Percepta.service.ServicePlano
import com.example.Percepta.usuario.DispositivoUsuarioIdentificador
import com.example.Percepta.usuario.UsuarioIdentificador
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import java.util.UUID

class ControllerPlanoTest {

    private val servicePlano = mock<ServicePlano>()
    private val serviceLimiteAnalise = mock<ServiceLimiteAnalise>()
    private val usuarioIdentificador: UsuarioIdentificador = DispositivoUsuarioIdentificador()

    private lateinit var mockMvc: MockMvc

    @BeforeEach
    fun setup() {
        mockMvc = MockMvcBuilders.standaloneSetup(
            ControllerPlano(servicePlano, serviceLimiteAnalise, usuarioIdentificador)
        ).setControllerAdvice(GlobalExceptionHandler()).build()
    }

    @Test
    fun `GET api-planos lista todos os planos ativos ordenados sem header`() {
        val planos = listOf(
            PlanoResponse(codigo = "freemium", nome = "Freemium", descricao = "Gratuito", beneficios = listOf("2 analises"), limiteAnalises = 2, periodoLimite = PeriodoLimite.TOTAL),
            PlanoResponse(codigo = "pro", nome = "Pro", descricao = "Ilimitado", beneficios = listOf("Ilimitado"), limiteAnalises = null, periodoLimite = null),
            PlanoResponse(codigo = "ultimate", nome = "Ultimate", descricao = "Avancado", beneficios = listOf("Prioritario"), limiteAnalises = null, periodoLimite = null)
        )

        whenever(servicePlano.listarAtivos()).thenReturn(planos)

        mockMvc.perform(get("/api/planos"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.message").value("Planos listados com sucesso"))
            .andExpect(jsonPath("$.data[0].codigo").value("freemium"))
            .andExpect(jsonPath("$.data[0].limiteAnalises").value(2))
            .andExpect(jsonPath("$.data[1].codigo").value("pro"))
            .andExpect(jsonPath("$.data[2].codigo").value("ultimate"))
    }

    @Test
    fun `GET api-planos-meu-uso retorna uso com X-Device-Id valido`() {
        val validDeviceId = UUID.randomUUID().toString()
        val usoResponse = UsoResponse(planoCodigo = "freemium", limite = 2, usadas = 1, restantes = 1)

        whenever(serviceLimiteAnalise.consultarUso(validDeviceId)).thenReturn(usoResponse)

        mockMvc.perform(get("/api/planos/meu-uso").header("X-Device-Id", validDeviceId))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.message").value("Uso consultado com sucesso"))
            .andExpect(jsonPath("$.data.planoCodigo").value("freemium"))
            .andExpect(jsonPath("$.data.limite").value(2))
            .andExpect(jsonPath("$.data.usadas").value(1))
            .andExpect(jsonPath("$.data.restantes").value(1))
    }

    @Test
    fun `GET api-planos-meu-uso retorna 400 IDENTIFICADOR_INVALIDO sem header X-Device-Id`() {
        mockMvc.perform(get("/api/planos/meu-uso"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value("error"))
            .andExpect(jsonPath("$.codigo").value("IDENTIFICADOR_INVALIDO"))
            .andExpect(jsonPath("$.message").value("Identificador do dispositivo ausente ou inválido."))
    }

    @Test
    fun `GET api-planos-meu-uso retorna 400 IDENTIFICADOR_INVALIDO com header X-Device-Id invalido`() {
        mockMvc.perform(get("/api/planos/meu-uso").header("X-Device-Id", "not-a-uuid"))
            .andExpect(status().isBadRequest)
            .andExpect(jsonPath("$.status").value("error"))
            .andExpect(jsonPath("$.codigo").value("IDENTIFICADOR_INVALIDO"))
            .andExpect(jsonPath("$.message").value("Identificador do dispositivo ausente ou inválido."))
    }
}
