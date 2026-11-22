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
class ControllerAnalise(
    private val serviceAnalise: ServiceAnalise,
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

    @GetMapping
    fun listarTodos(): ApiResponse<List<AnaliseResponse>> {
        val data = serviceAnalise.listar()

        return ApiResponse(
            status = "success",
            message = "Análises listadas com sucesso",
            data = data
        )
    }
}
