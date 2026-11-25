package com.example.Percepta.repository

import com.example.Percepta.model.ConsumoAnaliseModel
import org.springframework.data.mongodb.repository.MongoRepository
import java.util.Optional

interface RepositoryConsumoAnaliseMongo : MongoRepository<ConsumoAnaliseModel, String> {
    fun findByUsuarioIdAndPeriodo(usuarioId: String, periodo: String): Optional<ConsumoAnaliseModel>
}
