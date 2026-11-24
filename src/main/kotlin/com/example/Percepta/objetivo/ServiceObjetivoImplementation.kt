package com.example.Percepta.service

import com.example.Percepta.dto.ObjetivoResponse
import com.example.Percepta.objetivo.ObjetivoException.ObjetivoJaExiste
import com.example.Percepta.objetivo.ObjetivoException.ObjetivoNaoEncontrado
import com.example.Percepta.model.ObjetivoModel
import com.example.Percepta.repository.RepositoryObjetivoMongo
import org.springframework.stereotype.Service

@Service
class ServiceObjetivoImplementation(
    private val repository: RepositoryObjetivoMongo
) : ServiceObjetivo {
    override fun toCreate(
        nome: String,
    ): ObjetivoResponse {
        val objetivo = ObjetivoModel(
            nome = nome,
            codigo = nome.lowercase().trim()
        )

        if(repository.existsByCodigo(objetivo.codigo)) {
            throw ObjetivoJaExiste(objetivo.codigo)
        }

        val data = repository.save(objetivo)
        return ObjetivoResponse(
            id = data.id,
            nome = data.nome,
            codigo = data.codigo
        )
    }

    override fun toList(): List<ObjetivoResponse> {
        val data = repository.findAll()
        return data.map{
            ObjetivoResponse(
                id = it.id,
                nome = it.nome,
                codigo = it.codigo
            )
        }
    }

    override fun toListActive(): List<ObjetivoResponse> =
        repository.findByAtivoTrue().map { it.toResponse() }

    override fun toFindById(id: String): ObjetivoResponse =
        repository.findById(id)
            .orElseThrow { ObjetivoNaoEncontrado(id) }
            .toResponse()

    private fun ObjetivoModel.toResponse() = ObjetivoResponse(id = id, nome = nome, codigo = codigo)
}