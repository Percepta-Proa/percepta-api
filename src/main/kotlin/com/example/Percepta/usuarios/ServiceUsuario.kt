package com.example.Percepta.service

import com.example.Percepta.dto.CriarUsuarioRequest
import com.example.Percepta.dto.UsuarioResponse
import com.example.Percepta.genericExceptions.RecursoJaExisteException
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.ModelUsuario
import com.example.Percepta.repository.RepositoryUsuarioMongo
import org.springframework.stereotype.Service

@Service
class ServiceUsuario(
    private val repository: RepositoryUsuarioMongo
) {
    fun criarUsuario(request: CriarUsuarioRequest): UsuarioResponse {
        val email = request.email.trim()
        if (email.isBlank()) {
            throw IllegalArgumentException("O e-mail não pode ser vazio")
        }
        if (repository.existsByEmail(email)) {
            throw RecursoJaExisteException("Usuário com o e-mail '$email' já existe.")
        }
        if (request.nome.isBlank()) {
            throw IllegalArgumentException("O nome não pode ser vazio")
        }
        if (request.idade <= 0) {
            throw IllegalArgumentException("Idade inválida")
        }

        val usuario = ModelUsuario(
            email = email,
            nome = request.nome.trim(),
            idade = request.idade
        )
        val usuarioSalvo = repository.save(usuario)

        return usuarioSalvo.toResponse()
    }

    fun listarUsuarios(): List<UsuarioResponse> {
        return repository.findByAtivoTrue().map { it.toResponse() }
    }

    fun buscarPorId(id: String): UsuarioResponse {
        val usuario = repository.findByIdAndAtivoTrue(id)
            .orElseThrow { RecursoNaoEncontradoException("Usuário com id '$id' não encontrado") }
        return usuario.toResponse()
    }

    fun buscarPorEmail(email: String): UsuarioResponse {
        val usuario = repository.findByEmailAndAtivoTrue(email.trim())
            .orElseThrow { RecursoNaoEncontradoException("Usuário com e-mail '$email' não encontrado") }
        return usuario.toResponse()
    }

    fun deletarUsuario(id: String) {
        val usuario = repository.findByIdAndAtivoTrue(id)
            .orElseThrow { RecursoNaoEncontradoException("Usuário com id '$id' não encontrado") }
        repository.save(usuario.copy(ativo = false))
    }

    private fun ModelUsuario.toResponse() = UsuarioResponse(
        id = id,
        email = email,
        nome = nome,
        idade = idade
    )
}
