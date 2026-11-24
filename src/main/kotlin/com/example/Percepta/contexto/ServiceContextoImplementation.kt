package com.example.Percepta.service

import com.example.Percepta.model.ModelContexto
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.dto.ContextoResponse
import com.example.Percepta.contexto.ContextoException.ContextoJaExiste
import com.example.Percepta.contexto.ContextoException.ContextoNaoEncontrado
import org.springframework.stereotype.Service

@Service
class ServiceContextoImplementation(
    private val repository: RepositoryContextoMongo
) : ServiceContexto {
    override fun toCreate(
        nome: String,
    ): ContextoResponse {
        val contexto = ModelContexto(
            nome = nome,
            codigo = nome.lowercase().trim()
        )

        if(repository.existsByCodigo(contexto.codigo)) {
            throw ContextoJaExiste(contexto.codigo)
        }

        val data = repository.save(contexto)
         return ContextoResponse(
            id = data.id,
            nome = data.nome,
            codigo = data.codigo
         )
    }

    override fun toList(): List<ContextoResponse> {
        val data = repository.findAll()
        return data.map{
            ContextoResponse(
                id = it.id,
                nome = it.nome,
                codigo = it.codigo
            )
        }
    }

    override fun toListActive(): List<ContextoResponse> =
        repository.findByAtivoTrue().map { it.toResponse() }

    override fun toFindById(id: String): ContextoResponse =
        repository.findById(id)
            .orElseThrow { ContextoNaoEncontrado(id) }
            .toResponse()

    private fun ModelContexto.toResponse() = ContextoResponse(
        id = this.id,
        nome = this.nome,
        codigo = this.codigo
    )
}