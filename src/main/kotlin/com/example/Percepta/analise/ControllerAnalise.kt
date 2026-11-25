package com.example.Percepta.controller

import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.service.ServiceAnalise
import com.example.Percepta.service.ServiceLimiteAnalise
import com.example.Percepta.usuario.UsuarioIdentificador
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestHeader
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import org.springframework.web.multipart.MultipartFile

@RestController
@RequestMapping("/api/analise", "/api/analise-foto")
class ControllerAnalise(
    private val serviceAnalise: ServiceAnalise,
    private val serviceLimiteAnalise: ServiceLimiteAnalise? = null,
    private val usuarioIdentificador: UsuarioIdentificador? = null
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
        SwaggerApiResponse(responseCode = "400", description = "Identificador do dispositivo inválido ou ausente"),
        SwaggerApiResponse(responseCode = "403", description = "Limite de análises atingido"),
        SwaggerApiResponse(responseCode = "404", description = "Recurso não encontrado")
    )
    @PostMapping(consumes = [MediaType.MULTIPART_FORM_DATA_VALUE])
    @ResponseStatus(HttpStatus.OK)
    fun criar(
        @RequestHeader("X-Device-Id", required = false) deviceId: String?,
        @RequestParam(required = false) idUsuario: String?,
        @RequestParam(required = false) objetivoId: String?,
        @RequestParam(required = false) contextoId: String?,
        @RequestParam(required = false) foto: MultipartFile?,
        @RequestParam(required = false) analiseOrigemId: String?
    ): ApiResponse<AnaliseResponse> {
        val usuarioId = when {
            usuarioIdentificador != null -> {
                if (!deviceId.isNullOrBlank()) {
                    usuarioIdentificador.meIdOuThrow(deviceId)
                } else if (!idUsuario.isNullOrBlank()) {
                    idUsuario
                } else {
                    usuarioIdentificador.meIdOuThrow(null)
                }
            }
            else -> deviceId ?: idUsuario ?: ""
        }

        serviceLimiteAnalise?.consumir(usuarioId)

        val data = try {
            serviceAnalise.criar(usuarioId, objetivoId, contextoId, foto, analiseOrigemId)
        } catch (e: Exception) {
            serviceLimiteAnalise?.devolver(usuarioId)
            throw e
        }

        return ApiResponse(
            status = "success",
            message = "Análise criada com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Listar todas as analises",
        description = "Retorna todas as analises."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Análises listadas com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        )
    )
    @GetMapping
    fun listarTodos(): ApiResponse<List<AnaliseResponse>> {
        val data = serviceAnalise.listar()

        return ApiResponse(
            status = "success",
            message = "Análises listadas com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Listar análises por usuário",
        description = "Retorna as análises de um usuário específico."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Análises listadas com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        )
    )
    @GetMapping("/usuario/{id}")
    fun listarPorUsuarioId(
        @PathVariable(required = true) id: String
    ): ApiResponse<List<AnaliseResponse>> {
        val data = serviceAnalise.listarAnalisesDoUsuarioId(id)

        return ApiResponse(
            status = "success",
            message = "Análises listadas com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Listar análise por id",
        description = "Retorna uma análise específica."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Análise listada com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        )
    )
    @GetMapping("/id/{id}")
    fun listarPorId(
        @PathVariable(required = true) id: String
    ): ApiResponse<AnaliseResponse> {
        val data = serviceAnalise.listarAnaliseId(id)

        return ApiResponse(
            status = "success",
            message = "Análise listada com sucesso",
            data = data
        )
    }

    @GetMapping("/{id}")
    fun buscarPorId(
        @PathVariable(required = true) id: String
    ): ApiResponse<AnaliseResponse> {
        return listarPorId(id)
    }

    @Operation(
        summary = "Deletar análise (Soft Delete)",
        description = "Desativa uma análise específica."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Análise deletada com sucesso"
        ),
        SwaggerApiResponse(
            responseCode = "404",
            description = "Análise não encontrada"
        )
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun deletar(
        @PathVariable id: String
    ): ApiResponse<Unit> {
        serviceAnalise.deletar(id)

        return ApiResponse(
            status = "success",
            message = "Análise deletada com sucesso"
        )
    }
}
