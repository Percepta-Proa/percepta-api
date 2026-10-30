package com.example.Percepta.service

import com.example.Percepta.dto.ObjetivoResponse

interface ServiceObjetivo{
    fun toCreate(nome: String): ObjetivoResponse
    fun toList(): List<ObjetivoResponse>
    fun toListActive(): List<ObjetivoResponse>
    fun toFindById(id: String): ObjetivoResponse
}