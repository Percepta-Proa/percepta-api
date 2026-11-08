package com.example.Percepta.analise.repository

import com.example.Percepta.model.AnaliseModel
import org.springframework.data.mongodb.repository.MongoRepository

interface RepositoryAnaliseMongo : MongoRepository<AnaliseModel, String>