package com.example.Percepta.service

import com.example.Percepta.model.ContextoModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.dto.ContextoResponse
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

    override fun toFindById(id: String): ContextoResponse? {
        val data = repository.findById(id).orElseThrow({ RuntimeException("Erro ao procurar o contexo") })
        return ContextoResponse(
            id = data.id,
            nome = data.nome
        )
    }
}