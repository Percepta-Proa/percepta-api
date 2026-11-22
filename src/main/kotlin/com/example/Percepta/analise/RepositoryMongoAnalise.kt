package com.example.Percepta.analise.repository

import com.example.Percepta.model.ModelAnalise
import org.springframework.data.mongodb.repository.MongoRepository

interface RepositoryMongoAnalise : MongoRepository<ModelAnalise, String>