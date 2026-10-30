package com.example.Percepta.repository

import com.example.Percepta.model.ContextoModel
import com.example.Percepta.model.ObjetivoModel
import org.springframework.data.mongodb.repository.MongoRepository

interface RepositoryObjetivoMongo: MongoRepository<ObjetivoModel, String> {
    fun findByAtivoTrue(): List<ObjetivoModel>
    fun existsByCodigo(codigo: String): Boolean
}