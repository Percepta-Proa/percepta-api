package com.example.Percepta.service

import com.example.Percepta.model.ContextoModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.dto.ContextoResponse
import com.example.Percepta.exception.ContextoException.ContextoJaExiste
import com.example.Percepta.exception.ContextoException.ContextoNaoEncontrado
import org.springframework.stereotype.Service

@Service
class ServiceContextoImplementation(
    private val repository: RepositoryContextoMongo
) : ServiceContexto {
    override fun toCreate(
        nome: String,
    ): ContextoResponse {
        val contexto = ContextoModel(
            nome = nome,
            codigo = nome.lowercase().trim()
        )

        if(repository.existsByCodigo(contexto.codigo)) {
            throw ContextoJaExiste(contexto.codigo)
        }

        val data = repository.save(contexto)
         return ContextoResponse(
            id = data.id,
            nome = data.nome
         )
    }

    override fun toList(): List<ContextoResponse> {
        val data = repository.findAll()
        return data.map{
            ContextoResponse(
                id = it.id,
                nome = it.nome
            )
        }
    }

    override fun toListActive(): List<ContextoResponse> =
        repository.findByAtivoTrue().map { it.toResponse() }

    override fun toFindById(id: String): ContextoResponse =
        repository.findById(id)
            .orElseThrow { ContextoNaoEncontrado(id) }
            .toResponse()

    private fun ContextoModel.toResponse() = ContextoResponse(
        id = this.id,
        nome = this.nome
    )
}