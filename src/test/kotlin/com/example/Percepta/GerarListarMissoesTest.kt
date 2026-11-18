package com.example.Percepta

import com.example.Percepta.analise.repository.RepositoryAnaliseMongo
import com.example.Percepta.controller.MissaoController
import com.example.Percepta.exception.GlobalExceptionHandler
import com.example.Percepta.model.*
import com.example.Percepta.repository.MissaoRepository
import com.example.Percepta.service.*
import org.junit.jupiter.api.Test
import org.mockito.kotlin.*
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.*
import java.util.Optional
import java.util.UUID

class GerarListarMissoesTest {

    private val analiseRepository = mock<RepositoryAnaliseMongo>()
    private val missaoRepository = mock<MissaoRepository>()
    private val clienteIa = ClienteIaStub(true)

    private val service = ServiceMissao(
        analiseRepository, missaoRepository, clienteIa
    )

    private val mvc = MockMvcBuilders
        .standaloneSetup(MissaoController(service))
        .setControllerAdvice(GlobalExceptionHandler())
        .build()

    private val id = UUID.randomUUID()
    private val rota = "/api/analises/$id/missoes"

    private fun prepararAnalise(utilizavel: Boolean) {
        val resposta = ClienteIaStub(utilizavel).analisar(
            byteArrayOf(1),
            "image/jpeg",
            "Profissional",
            "Confiança"
        )

        val analise = AnaliseModel(
            id = id,
            objetivo = ObjetivoModel(
                nome = "Confiança",
                codigo = "confianca"
            ),
            contexto = ContextoModel(
                nome = "Profissional",
                codigo = "profissional"
            ),
            respostaIa = resposta
        )

        whenever(analiseRepository.findById(id))
            .thenReturn(Optional.of(analise))

        whenever(analiseRepository.existsById(id))
            .thenReturn(true)
    }

    @Test
    fun deveGerarTresMissoes() {
        prepararAnalise(true)

        whenever(missaoRepository.saveAll(any<Iterable<Missao>>()))
            .thenAnswer {
                it.getArgument<Iterable<Missao>>(0).toList()
            }

        mvc.perform(post(rota))
            .andExpect(status().isCreated)
            .andExpect(jsonPath("$.length()").value(3))
            .andExpect(jsonPath("$[0].concluida").value(false))

        verify(missaoRepository).saveAll(any<Iterable<Missao>>())
    }

    @Test
    fun deveListarMissoes() {
        prepararAnalise(true)

        val missao = Missao(
            analiseId = id.toString(),
            titulo = "Postura",
            descricao = "Melhore sua postura",
            orientacaoPratica = "Pratique no espelho"
        )

        whenever(missaoRepository.findByAnaliseId(id.toString()))
            .thenReturn(listOf(missao))

        mvc.perform(get(rota))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(1))
    }

    @Test
    fun deveRetornarListaVazia() {
        prepararAnalise(true)

        whenever(missaoRepository.findByAnaliseId(id.toString()))
            .thenReturn(emptyList())

        mvc.perform(get(rota))
            .andExpect(status().isOk)
            .andExpect(jsonPath("$.length()").value(0))
    }

    @Test
    fun deveRetornar404() {
        whenever(analiseRepository.findById(id))
            .thenReturn(Optional.empty())

        mvc.perform(post(rota))
            .andExpect(status().isNotFound)

        mvc.perform(get(rota))
            .andExpect(status().isNotFound)
    }

    @Test
    fun deveRetornar422() {
        prepararAnalise(false)

        mvc.perform(post(rota))
            .andExpect(status().isUnprocessableEntity)

        verifyNoInteractions(missaoRepository)
    }
}