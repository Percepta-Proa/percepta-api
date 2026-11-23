package com.example.Percepta.analise.repository

import com.example.Percepta.model.ModelAnalise
import org.springframework.data.mongodb.repository.MongoRepository
import java.util.Optional

interface RepositoryMongoAnalise : MongoRepository<ModelAnalise, String> {
    fun findByAtivoTrue(): List<ModelAnalise>
    fun findByIdAndAtivoTrue(id: String): Optional<ModelAnalise>
    fun findAllByIdUsuarioAndAtivoTrue(idUsuario: String): List<ModelAnalise>
}