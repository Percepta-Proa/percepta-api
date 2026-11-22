package com.example.Percepta.service

import com.example.Percepta.analise.repository.RepositoryMongoAnalise
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.EstadoMissao
import com.example.Percepta.model.Missao
import com.example.Percepta.repository.MissaoRepository
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.Mockito
import org.mockito.Mockito.mock
import org.mockito.Mockito.never
import org.mockito.Mockito.verify
import java.util.Optional
import kotlin.test.assertEquals
import kotlin.test.assertNotNull

class MissaoServiceTest {

    // Repository FALSO (dublê). Não toca no banco.
    private val repository: MissaoRepository = mock(MissaoRepository::class.java)
    private val analiseRepository: RepositoryMongoAnalise = mock(RepositoryMongoAnalise::class.java)
    private val clienteIa: ClienteIa = mock(ClienteIa::class.java)

    // Service REAL, recebendo o repository falso.
    private val service = ServiceMissao(analiseRepository, repository, clienteIa)

    // Função auxiliar: cria uma missão pendente para reaproveitar.
    private fun missaoPendente(id: String) =
        Missao(
            id = id,
            analiseId = "analise-1",
            titulo = "Teste",
            descricao = "Descrição",
            orientacaoPratica = "Orientação prática"
        )

    @Test
    fun `concluir missao pendente marca CONCLUIDA e grava data`() {
        // PREPARAR
        Mockito.`when`(repository.findById("1"))
            .thenReturn(Optional.of(missaoPendente("1")))
        // quando salvar, devolve a própria missão que recebeu
        Mockito.`when`(repository.save(Mockito.any(Missao::class.java) ?: missaoPendente("1")))
            .thenAnswer { it.getArgument<Missao>(0) }

        // EXECUTAR
        val resposta = service.concluir("1")

        // CONFERIR
        assertEquals(EstadoMissao.CONCLUIDA, resposta.estado)
        assertNotNull(resposta.concluidaEm)
    }

    @Test
    fun `concluir id inexistente lanca RecursoNaoEncontradoException`() {
        // PREPARAR: o repository não acha nada
        Mockito.`when`(repository.findById("x")).thenReturn(Optional.empty())

        // EXECUTAR + CONFERIR
        assertThrows<RecursoNaoEncontradoException> { service.concluir("x") }
    }

    @Test
    fun `concluir missao ja concluida mantem a primeira data`() {
        // PREPARAR
        val data = "2026-01-01T10:00:00Z"
        val concluida = missaoPendente("1")
            .copy(estado = EstadoMissao.CONCLUIDA, concluidaEm = data)
        Mockito.`when`(repository.findById("1")).thenReturn(Optional.of(concluida))

        // EXECUTAR
        val resposta = service.concluir("1")

        // CONFERIR
        assertEquals(data, resposta.concluidaEm)           // data original mantida
        verify(repository, never()).save(Mockito.any(Missao::class.java) ?: concluida) // e NÃO salvou
    }
}