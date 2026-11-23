
package com.example.Percepta

import com.example.Percepta.dto.CriarUsuarioRequest
import com.example.Percepta.genericExceptions.RecursoJaExisteException
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.ModelUsuario
import com.example.Percepta.repository.RepositoryUsuarioMongo
import com.example.Percepta.service.ServiceUsuario
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import java.util.Optional

class ServiceUsuarioTest {

    private val repository = mock<RepositoryUsuarioMongo>()
    private val service = ServiceUsuario(repository)

    @Test
    fun `cria usuario com sucesso se email nao existir`() {
        val request = CriarUsuarioRequest(
            email = "teste@exemplo.com",
            nome = "João",
            idade = 25
        )

        whenever(repository.existsByEmail("teste@exemplo.com"))
            .thenReturn(false)

        whenever(repository.save(any<ModelUsuario>())).thenAnswer {
            it.getArgument(0)
        }

        val response = service.criarUsuario(request)

        assertEquals("teste@exemplo.com", response.email)
        assertEquals("João", response.nome)
        assertEquals(25, response.idade)
    }

    @Test
    fun `lanca excecao ao criar usuario com email ja existente`() {
        val request = CriarUsuarioRequest(
            email = "duplicado@exemplo.com",
            nome = "Maria",
            idade = 30
        )

        whenever(repository.existsByEmail("duplicado@exemplo.com"))
            .thenReturn(true)

        assertThrows(RecursoJaExisteException::class.java) {
            service.criarUsuario(request)
        }
    }

    @Test
    fun `listar usuarios retorna somente usuarios ativos`() {
        val u1 = ModelUsuario(
            id = "1",
            email = "u1@test.com",
            nome = "User 1",
            idade = 20
        )

        whenever(repository.findByAtivoTrue()).thenReturn(listOf(u1))

        val lista = service.listarUsuarios()

        assertEquals(1, lista.size)
        assertEquals("u1@test.com", lista[0].email)
    }

    @Test
    fun `buscar por id retorna usuario quando existe e esta ativo`() {
        val usuario = ModelUsuario(
            id = "123",
            email = "busca@test.com",
            nome = "Busca",
            idade = 40
        )

        whenever(repository.findByIdAndAtivoTrue("123"))
            .thenReturn(Optional.of(usuario))

        val res = service.buscarPorId("123")

        assertEquals("123", res.id)
        assertEquals("busca@test.com", res.email)
    }

    @Test
    fun `buscar por id lanca excecao quando usuario nao existe ou esta inativo`() {
        whenever(repository.findByIdAndAtivoTrue("999"))
            .thenReturn(Optional.empty())

        assertThrows(RecursoNaoEncontradoException::class.java) {
            service.buscarPorId("999")
        }
    }

    @Test
    fun `buscar por email retorna usuario quando existe e esta ativo`() {
        val usuario = ModelUsuario(
            id = "123",
            email = "busca@test.com",
            nome = "Busca",
            idade = 40
        )

        whenever(repository.findByEmailAndAtivoTrue("busca@test.com"))
            .thenReturn(Optional.of(usuario))

        val res = service.buscarPorEmail("busca@test.com")

        assertEquals("busca@test.com", res.email)
    }

    @Test
    fun `buscar por email lanca excecao quando usuario nao existe ou esta inativo`() {
        whenever(repository.findByEmailAndAtivoTrue("naoexiste@test.com"))
            .thenReturn(Optional.empty())

        assertThrows(RecursoNaoEncontradoException::class.java) {
            service.buscarPorEmail("naoexiste@test.com")
        }
    }

    @Test
    fun `deleta usuario alterando ativo para false`() {
        val usuario = ModelUsuario(
            id = "123",
            email = "deletar@test.com",
            nome = "Deletar",
            idade = 25
        )

        whenever(repository.findByIdAndAtivoTrue("123"))
            .thenReturn(Optional.of(usuario))

        whenever(repository.save(any<ModelUsuario>())).thenAnswer {
            it.getArgument(0)
        }

        service.deletarUsuario("123")

        verify(repository).save(
            usuario.copy(ativo = false)
        )
    }

    @Test
    fun `lanca excecao ao tentar deletar usuario inexistente ou inativo`() {
        whenever(repository.findByIdAndAtivoTrue("999"))
            .thenReturn(Optional.empty())

        assertThrows(RecursoNaoEncontradoException::class.java) {
            service.deletarUsuario("999")
        }
    }
}
