package com.example.Percepta.repository

import com.example.Percepta.model.ContextoModel
import com.example.Percepta.model.ObjetivoModel

interface RepositoryObjetivo {
    fun save(ObjetivoModel: ObjetivoModel): ObjetivoModel
    fun listAll(): List<ObjetivoModel>
}