package com.example.Percepta.repository

import com.example.Percepta.model.ModelContexto
import org.springframework.data.mongodb.repository.MongoRepository
import java.util.Optional

interface RepositoryContextoMongo: MongoRepository<ModelContexto, String> {
    fun findByAtivoTrue(): List<ModelContexto>
    fun findByIdAndAtivoTrue(id: String): Optional<ModelContexto>
    fun existsByCodigo(codigo: String): Boolean
}
