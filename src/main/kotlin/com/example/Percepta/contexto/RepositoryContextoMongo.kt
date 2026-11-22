package com.example.Percepta.repository

import com.example.Percepta.model.ModelContexto
import org.springframework.data.mongodb.repository.MongoRepository

interface RepositoryContextoMongo: MongoRepository<ModelContexto, String> {
    fun findByAtivoTrue(): List<ModelContexto>
    fun existsByCodigo(codigo: String): Boolean
}