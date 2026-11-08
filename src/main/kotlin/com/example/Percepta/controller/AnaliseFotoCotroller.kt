package com.example.Percepta.controller

import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.ContextoRequest
import com.example.Percepta.dto.ContextoResponse
import com.example.Percepta.dto.ObjetivoRequest
import com.example.Percepta.dto.ObjetivoResponse
import com.example.Percepta.service.ServiceContexto
import com.example.Percepta.service.ServiceObjetivo
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/analise-foto")
class
AnaliseFotoCotroller(
    private val serviceContexto: ServiceContexto,
    private val serviceObjetivo: ServiceObjetivo
) {
    //Todas essas rotas já podem ser apagadas! Vou deixar apenas para consultas caso necessario.
    // Aqui estou criando endpoints para testar os fluxos iniciais.
    // No futuro vamos centralizar as rotas que envolvem a analise aqui
    // A ideia é utilizar um seed para criar os contetos e objetivos por script
    // @devZevitor
    @GetMapping("/test/contexto")
    @ResponseStatus(HttpStatus.OK)
    fun listAllContexto(): ApiResponse<List<ContextoResponse>> {
        val data = serviceContexto.toList()
        return ApiResponse(
            status = "success",
            message = "Contextos listados com sucesso",
            data = data
        )
    }

    @PostMapping("/test/contexto")
    @ResponseStatus(HttpStatus.CREATED)
    fun createContexto(@Valid @RequestBody contexto: ContextoRequest): ApiResponse<ContextoResponse> {
        val data = serviceContexto.toCreate(contexto.nome)

        return ApiResponse(
            status = "success",
            message = "Contexto criado com sucesso",
            data = ContextoResponse(
                id = data.id,
                nome = data.nome
            )
        )
    }

    @GetMapping("/test/objetivo")
    @ResponseStatus(HttpStatus.OK)
    fun listAllObjetivo(): ApiResponse<List<ObjetivoResponse>> {
        val data = serviceObjetivo.toList()
        return ApiResponse(
            status = "success",
            message = "Objetivos listados com sucesso",
            data = data
        )
    }

    @PostMapping("/test/objetivo")
    @ResponseStatus(HttpStatus.CREATED)
    fun createContexto(@Valid @RequestBody contexto: ObjetivoRequest): ApiResponse<ObjetivoResponse> {
        val data = serviceObjetivo.toCreate(contexto.nome)

        return ApiResponse(
            status = "success",
            message = "Objetivo criado com sucesso",
            data = ObjetivoResponse(
                id = data.id,
                nome = data.nome
            )
        )
    }

    @GetMapping("/test/contexto/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun findContextoById(@PathVariable id: String): ApiResponse<ContextoResponse> {
        val data = serviceContexto.toFindById(id)
        return ApiResponse(
            status = "success",
            message = "Contexto encontrado com sucesso",
            data = data
        )
    }
}