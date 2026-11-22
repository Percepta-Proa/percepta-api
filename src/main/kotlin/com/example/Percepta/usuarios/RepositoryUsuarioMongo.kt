package com.example.Percepta.repository

import com.example.Percepta.model.UsuarioModel
import org.springframework.data.mongodb.repository.MongoRepository
import org.springframework.stereotype.Repository

@Repository
interface RepositoryUsuarioMongo :
    MongoRepository<UsuarioModel, String>

//ganhamos métodos