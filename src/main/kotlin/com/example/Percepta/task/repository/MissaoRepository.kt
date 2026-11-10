package com.example.Percepta.task.repository

import com.example.Percepta.task.model.Missao
import org.springframework.data.mongodb.repository.MongoRepository


interface MissaoRepository : MongoRepository<Missao, String>

