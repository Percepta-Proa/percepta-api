package com.example.Percepta.objetivo

import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.ObjetivoRequest
import com.example.Percepta.dto.ObjetivoResponse
import com.example.Percepta.service.ServiceObjetivo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus

@RequestMapping("/api/objetivo")
@RestController
class ControllerObjetivo(
    private val serviceObjetivo: ServiceObjetivo
) {
    @Operation(
        summary = "Listar objetivos",
        description = "Retorna todos os objetivos disponíveis."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Objetivos listados com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        )
    )
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    fun listAllObjetivo(): ApiResponse<List<ObjetivoResponse>> {
        val data = serviceObjetivo.toList()
        return ApiResponse(
            status = "success",
            message = "Objetivos listados com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Criar objetivo",
        description = "Cria um novo objetivo."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "201",
            description = "Objetivo criado com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(responseCode = "409", description = "Objetivo já existe")
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createObjetivo(@Valid @RequestBody objetivo: ObjetivoRequest): ApiResponse<ObjetivoResponse> {
        val data = serviceObjetivo.toCreate(objetivo.nome)

        return ApiResponse(
            status = "success",
            message = "Objetivo criado com sucesso",
            data = ObjetivoResponse(
                id = data.id,
                nome = data.nome
            )
        )
    }
}