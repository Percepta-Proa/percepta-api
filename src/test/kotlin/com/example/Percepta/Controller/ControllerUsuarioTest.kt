package com.example.Percepta

import com.example.Percepta.controller.ControllerUsuario
import com.example.Percepta.dto.CriarUsuarioRequest
import com.example.Percepta.dto.UsuarioResponse
import com.example.Percepta.service.ServiceUsuario
import com.fasterxml.jackson.databind.ObjectMapper
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.http.MediaType
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.mockito.kotlin.verify
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete

class ControllerUsuarioTest {

    private val service = mock<ServiceUsuario>()
    private val objectMapper = ObjectMapper()
    private val mockMvc = MockMvcBuilders.standaloneSetup(
        ControllerUsuario(service)
    ).build()

    @Test
    fun `cria usuario com sucesso`() {
        val request = CriarUsuarioRequest(email = "novo@test.com", nome = "Novo", idade = 22)
        val response = UsuarioResponse(id = "1", email = "novo@test.com", nome = "Novo", idade = 22)
        whenever(service.criarUsuario(any())).thenReturn(response)

        mockMvc.perform(
            post("/api/usuarios")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request))
        )
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.id").value("1"))
            .andExpect(jsonPath("$.data.email").value("novo@test.com"))
    }

    @Test
    fun `listar todos usuarios`() {
        val u1 = UsuarioResponse(id = "1", email = "u1@test.com", nome = "User 1", idade = 20)
        whenever(service.listarUsuarios()).thenReturn(listOf(u1))

        mockMvc.perform(get("/api/usuarios"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data[0].email").value("u1@test.com"))
    }

    @Test
    fun `buscar usuario por id`() {
        val u1 = UsuarioResponse(id = "123", email = "u1@test.com", nome = "User 1", idade = 20)
        whenever(service.buscarPorId("123")).thenReturn(u1)

        mockMvc.perform(get("/api/usuarios/123"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.id").value("123"))
    }

    @Test
    fun `buscar usuario por email no path`() {
        val u1 = UsuarioResponse(id = "123", email = "u1@test.com", nome = "User 1", idade = 20)
        whenever(service.buscarPorEmail("u1@test.com")).thenReturn(u1)

        mockMvc.perform(get("/api/usuarios/email/u1@test.com"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.email").value("u1@test.com"))
    }

    @Test
    fun `deleta usuario com sucesso`() {
        mockMvc.perform(delete("/api/usuarios/123"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))

        verify(service).deletarUsuario("123")
    }
}
