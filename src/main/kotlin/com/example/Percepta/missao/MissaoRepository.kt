package com.example.Percepta.repository

import com.example.Percepta.model.Missao
import org.springframework.data.mongodb.repository.MongoRepository

interface MissaoRepository : MongoRepository<Missao, String>{
    fun findByAnaliseId(analiseId: String): List<Missao>
}

