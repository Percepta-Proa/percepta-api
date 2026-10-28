package com.example.Percepta.repository
import com.example.Percepta.model.ContextoModel

interface RepositoryContexto{
    fun save(ContextoModel: ContextoModel): ContextoModel
    fun listAll(): List<ContextoModel>
    fun findById(id: String): ContextoModel?
}