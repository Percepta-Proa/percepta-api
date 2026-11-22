package com.example.Percepta.contexto

import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.ContextoRequest
import com.example.Percepta.dto.ContextoResponse
import com.example.Percepta.service.ServiceContexto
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
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RequestMapping("/api/contexto")
@RestController
class ControllerContexto(
    private val serviceContexto: ServiceContexto
) {

    @Operation(
        summary = "Listar contextos",
        description = "Retorna todos os contextos disponíveis."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Contextos listados com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(responseCode = "404", description = "Recurso não encontrado")
    )
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    fun listAllContexto(): ApiResponse<List<ContextoResponse>> {
        val data = serviceContexto.toList()
        return ApiResponse(
            status = "success",
            message = "Contextos listados com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Criar contexto",
        description = "Cria um novo contexto."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "201",
            description = "Contexto criado com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(responseCode = "409", description = "Contexto já existe")
    )
    @PostMapping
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
}