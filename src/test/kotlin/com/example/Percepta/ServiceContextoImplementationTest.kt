package com.example.Percepta.service

import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.ModelContexto
import com.example.Percepta.repository.RepositoryContextoMongo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Disabled
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional

/**
 * Feito Por IA
 * TESTE UNITÁRIO: não usa banco, não sobe o Spring. É o mais rápido e o melhor para começar.
 *
 * Ideia: o service precisa de um repository. Em vez do repository de verdade (que fala com o
 * Mongo), usamos um "repository de mentira" (mock) e dizemos o que ele deve responder.
 * Assim testamos só as regras do service.
 *
 * Padrão de cada teste:
 *   1. preparar (dizer o que o mock responde)
 *   2. executar (chamar o service)
 *   3. conferir (assert)
 */
class ServiceContextoImplementationTest {

    private val repository: RepositoryContextoMongo = mock()
    private val service = ServiceContextoImplementation(repository)

    @Test
    fun `toList devolve id e nome de todos os contextos`() {
        // 1. preparar
        whenever(repository.findAll()).thenReturn(
            listOf(
                ModelContexto(id = "1", nome = "Acadêmico", codigo = "academico"),
                ModelContexto(id = "2", nome = "Profissional", codigo = "profissional")
            )
        )

        // 2. executar
        val resultado = service.toList()

        // 3. conferir
        assertEquals(2, resultado.size)
        assertEquals("1", resultado[0].id)
        assertEquals("Acadêmico", resultado[0].nome)
    }

    @Test
    fun `toListActive devolve so o que o repository trouxe como ativo`() {
        whenever(repository.findByAtivoTrue()).thenReturn(
            listOf(ModelContexto(id = "1", nome = "Acadêmico", codigo = "academico")),
            listOf(ModelContexto(id = "1", nome = "Profissional", codigo = "profissional", ativo = true)),
        )

        val resultado = service.toListActive()

        assertEquals(1, resultado.size)
        assertEquals("Acadêmico", resultado[0].nome)
    }

    @Test
    fun `toFindById devolve o contexto quando o id existe`() {
        whenever(repository.findById("1")).thenReturn(
            Optional.of(ModelContexto(id = "1", nome = "Acadêmico", codigo = "academico"))
        )

        val resultado = service.toFindById("1")

        assertEquals("Acadêmico", resultado.nome)
    }

    @Test
    fun `toFindById lanca erro 404 quando o id nao existe`() {
        whenever(repository.findById("nao-existe")).thenReturn(Optional.empty())

        // ContextoNaoEncontrado é "filho" de RecursoNaoEncontradoException,
        // então este assertThrows também passa para ele.
        assertThrows(RecursoNaoEncontradoException::class.java) {
            service.toFindById("nao-existe")
        }
    }

    @Test
    fun `toCreate salva com codigo em minusculo e sem espacos nas pontas`() {
        // faz o save de mentira devolver o próprio objeto que recebeu
        whenever(repository.save(any<ModelContexto>())).thenAnswer { it.arguments[0] }

        service.toCreate("  Academico ")

        // "captor" = captura o que foi enviado ao repository para a gente conferir
        val captor = argumentCaptor<ModelContexto>()
        verify(repository).save(captor.capture())
        assertEquals("academico", captor.firstValue.codigo)
    }

    // Este teste começa DESLIGADO de propósito: só vai passar depois que o toCodigo()
    // (sem acento) for implementado. Quando fizer isso, remova o @Disabled e rode.
    @Disabled("Ativar quando toCodigo() remover acentos")
    @Test
    fun `toCreate gera codigo sem acento`() {
        whenever(repository.save(any<ModelContexto>())).thenAnswer { it.arguments[0] }

        service.toCreate("Acadêmico")

        val captor = argumentCaptor<ModelContexto>()
        verify(repository).save(captor.capture())
        assertEquals("academico", captor.firstValue.codigo)
    }
}