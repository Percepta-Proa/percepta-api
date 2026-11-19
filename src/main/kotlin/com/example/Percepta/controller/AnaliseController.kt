package com.example.Percepta.controller

import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.ContextoRequest
import com.example.Percepta.dto.ContextoResponse
import com.example.Percepta.dto.ObjetivoRequest
import com.example.Percepta.dto.ObjetivoResponse
import com.example.Percepta.service.ServiceAnalise
import com.example.Percepta.service.ServiceContexto
import com.example.Percepta.service.ServiceObjetivo
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/analise")
class AnaliseController(
    private val serviceAnalise: ServiceAnalise,
    private val serviceContexto: ServiceContexto,
    private val serviceObjetivo: ServiceObjetivo
) {

    @Operation(
        summary = "Criar análise",
        description = "Analisa uma foto usando o objetivo e o contexto informados."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Análise criada com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(responseCode = "404", description = "Recurso não encontrado")
    )
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.OK)
    fun criar(
        @RequestParam(required = false) objetivoId: String?,
        @RequestParam(required = false) contextoId: String?,
        @RequestParam(required = false) foto: MultipartFile?
    ): ApiResponse<AnaliseResponse> {
        val data = serviceAnalise.criar(objetivoId, contextoId, foto)

        return ApiResponse(
            status = "success",
            message = "Análise criada com sucesso",
            data = data
        )
    }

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
    @GetMapping("/contexto")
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
    @PostMapping("/contexto")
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
    @GetMapping("/objetivo")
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
    @PostMapping("/objetivo")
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
