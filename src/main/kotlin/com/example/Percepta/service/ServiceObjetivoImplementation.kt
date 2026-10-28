package com.example.Percepta.service

import com.example.Percepta.dto.ObjetivoResponse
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
        val data = repository.save(objetivo)
        return ObjetivoResponse(
            id = data.id,
            nome = data.nome
        )
    }

    override fun toList(): List<ObjetivoResponse> {
        val data = repository.findAll()
        return data.map{
            ObjetivoResponse(
                id = it.id,
                nome = it.nome
            )
        }
    }
}