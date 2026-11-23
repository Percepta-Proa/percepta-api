package com.example.Percepta.repository

import com.example.Percepta.model.ModelUsuario
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository
import java.util.Optional

@Repository
interface RepositoryUsuarioMongo : MongoRepository<ModelUsuario, String> {
    fun findByAtivoTrue(): List<ModelUsuario>
    fun findByIdAndAtivoTrue(id: String): Optional<ModelUsuario>
    fun findByEmailAndAtivoTrue(email: String): Optional<ModelUsuario>
    fun existsByEmail(email: String): Boolean
}
