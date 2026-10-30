package com.example.Percepta.repository

import com.example.Percepta.model.ContextoModel
import org.springframework.data.mongodb.repository.MongoRepository

interface RepositoryContextoMongo: MongoRepository<ContextoModel, String> {
    fun findByAtivoTrue(): List<ContextoModel>
    fun existsByCodigo(codigo: String): Boolean
}