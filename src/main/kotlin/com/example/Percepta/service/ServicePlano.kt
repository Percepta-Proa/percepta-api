package com.example.Percepta.service

import com.example.Percepta.dto.PlanoResponse
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.PlanoModel
import com.example.Percepta.repository.RepositoryPlanoMongo
import org.springframework.stereotype.Service

interface ServicePlano {
    fun listarAtivos(): List<PlanoResponse>
    fun planoDe(usuarioId: String): PlanoModel
}

@Service
class ServicePlanoImplementation(
    private val repositoryPlano: RepositoryPlanoMongo
) : ServicePlano {

    override fun listarAtivos(): List<PlanoResponse> {
        return repositoryPlano.findByAtivoTrueOrderByOrdemAsc().map { it.toResponse() }
    }

    override fun planoDe(usuarioId: String): PlanoModel {
        // Hoje todo usuário anônimo é Freemium
        return repositoryPlano.findByCodigo("freemium")
            .orElseThrow { RecursoNaoEncontradoException("Plano freemium não encontrado") }
    }

    private fun PlanoModel.toResponse() = PlanoResponse(
        codigo = codigo,
        nome = nome,
        descricao = descricao,
        beneficios = beneficios,
        limiteAnalises = limiteAnalises,
        periodoLimite = periodoLimite
    )
}
