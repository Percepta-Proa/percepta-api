package com.example.Percepta.repository

import com.example.Percepta.model.PlanoModel
import org.springframework.data.mongodb.repository.MongoRepository
import java.util.Optional

interface RepositoryPlanoMongo : MongoRepository<PlanoModel, String> {
    fun findByAtivoTrueOrderByOrdemAsc(): List<PlanoModel>
    fun findByCodigo(codigo: String): Optional<PlanoModel>
    fun existsByCodigo(codigo: String): Boolean
}
