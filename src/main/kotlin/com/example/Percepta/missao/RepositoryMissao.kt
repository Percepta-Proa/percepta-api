package com.example.Percepta.repository

import com.example.Percepta.model.ModelMissao
import org.springframework.data.mongodb.repository.MongoRepository

interface RepositoryMissao : MongoRepository<ModelMissao, String>{
    fun findByAnaliseId(analiseId: String): List<ModelMissao>
}

