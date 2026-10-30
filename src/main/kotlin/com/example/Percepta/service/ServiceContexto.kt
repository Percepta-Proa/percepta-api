package com.example.Percepta.service

import com.example.Percepta.dto.ContextoResponse

interface ServiceContexto {
    fun toCreate(nome: String): ContextoResponse
    fun toList(): List<ContextoResponse>
    fun toListActive(): List<ContextoResponse>
    fun toFindById(id: String): ContextoResponse
}