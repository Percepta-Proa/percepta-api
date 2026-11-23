package com.example.Percepta

import com.example.Percepta.analise.repository.RepositoryMongoAnalise
import com.example.Percepta.controller.MissaoController
import com.example.Percepta.dto.AnaliseRequest
import com.example.Percepta.genericExceptions.GlobalExceptionHandler
import com.example.Percepta.model.*
import com.example.Percepta.repository.RepositoryMissao
import com.example.Percepta.service.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.mock.web.MockMultipartFile
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.util.Optional
import java.util.UUID

class GerarListarMissoesTest {

    private val analiseRepository = mock<RepositoryMongoAnalise>()
    private val repositoryMissao = mock<RepositoryMissao>()
    private val clienteIa = ClienteIaStub(true)

    private val service = ServiceMissao(
        analiseRepository, repositoryMissao, clienteIa
    )
    private val mvc = MockMvcBuilders
        .standaloneSetup(MissaoController(service))
        .setControllerAdvice(GlobalExceptionHandler())
        .build()

    private val id = UUID.randomUUID().toString()
    private val rota = "/api/analises/$id/missoes"

    private fun prepararAnalise(utilizavel: Boolean) {
        val resposta = ClienteIaStub(utilizavel).analisar(
            AnaliseRequest(
                foto = MockMultipartFile("foto", "foto.jpg", "image/jpeg", byteArrayOf(1)),
                tipoFoto = "image/jpeg",
                contextoAlvo = "Profissional",
                objetivoAlvo = "Confiança"
            )
        )

        val analise = ModelAnalise(
            id = id,
            idUsuario = UUID.randomUUID().toString(),
            objetivo = ObjetivoModel(
                nome = "Confiança",
                codigo = "confianca"
            ),
            contexto = ModelContexto(
                nome = "Profissional",
                codigo = "profissional"
            ),
            respostaIa = resposta,
        )

        whenever(analiseRepository.findById(id))
            .thenReturn(Optional.of(analise))

        whenever(analiseRepository.existsById(id))
            .thenReturn(true)
    }

    @Test
    fun deveGerarTresMissoes() {
        prepararAnalise(true)

        whenever(repositoryMissao.saveAll(any<Iterable<ModelMissao>>()))
            .thenAnswer {
                it.getArgument<Iterable<ModelMissao>>(0).toList()
            }

        mvc.perform(post("/api/missoes/gerar/$id"))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.length()").value(3))
            .andExpect(jsonPath("$.data[0].concluida").value(false))

        verify(repositoryMissao).saveAll(any<Iterable<ModelMissao>>())
    }

    @Test
    fun deveListarMissoes() {
        prepararAnalise(true)

        val modelMissao = ModelMissao(
            analiseId = id,
            titulo = "Postura",
            descricao = "Melhore sua postura",
            orientacaoPratica = "Pratique no espelho"
        )

        whenever(repositoryMissao.findByAnaliseId(id))
            .thenReturn(listOf(modelMissao))

        mvc.perform(get("/api/missoes/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.length()").value(1))
    }

    @Test
    fun deveRetornarListaVazia() {
        prepararAnalise(true)

        whenever(repositoryMissao.findByAnaliseId(id))
            .thenReturn(emptyList())

        mvc.perform(get("/api/missoes/$id"))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.status").value("success"))
            .andExpect(jsonPath("$.data.length()").value(0))
    }

    @Test
    fun deveRetornar404() {
        whenever(analiseRepository.findById(id))
            .thenReturn(Optional.empty())

        mvc.perform(post("/api/missoes/gerar/$id"))
            .andExpect(status().isNotFound)

        mvc.perform(get("/api/missoes/$id"))
            .andExpect(status().isNotFound)
    }

    @Test
    fun deveRetornar422() {
        prepararAnalise(false)

        mvc.perform(post("/api/missoes/gerar/$id"))
            .andExpect(status().isUnprocessableEntity)

        verifyNoInteractions(repositoryMissao)
    }
}