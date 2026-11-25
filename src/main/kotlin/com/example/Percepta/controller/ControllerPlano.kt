package com.example.Percepta.controller

import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.PlanoResponse
import com.example.Percepta.dto.UsoResponse
import com.example.Percepta.service.ServiceLimiteAnalise
import com.example.Percepta.service.ServicePlano
import com.example.Percepta.usuario.UsuarioIdentificador
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/planos")
class ControllerPlano(
    private val servicePlano: ServicePlano,
    private val serviceLimiteAnalise: ServiceLimiteAnalise,
    private val usuarioIdentificador: UsuarioIdentificador
) {

    @Operation(
        summary = "Listar planos disponíveis",
        description = "Retorna todos os planos ativos ordenados por exibição."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Planos listados com sucesso",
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
    fun listarPlanos(): ApiResponse<List<PlanoResponse>> {
        val data = servicePlano.listarAtivos()
        return ApiResponse(
            status = "success",
            message = "Planos listados com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Consultar uso atual do dispositivo",
        description = "Retorna o plano e o consumo do dispositivo identificado pelo header X-Device-Id."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Uso consultado com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(responseCode = "400", description = "Identificador do dispositivo inválido ou ausente")
    )
    @GetMapping("/meu-uso")
    @ResponseStatus(HttpStatus.OK)
    fun consultarMeuUso(
        @RequestHeader("X-Device-Id", required = false) deviceId: String?
    ): ApiResponse<UsoResponse> {
        val usuarioId = usuarioIdentificador.meIdOuThrow(deviceId)
        val data = serviceLimiteAnalise.consultarUso(usuarioId)
        return ApiResponse(
            status = "success",
            message = "Uso consultado com sucesso",
            data = data
        )
    }
}
