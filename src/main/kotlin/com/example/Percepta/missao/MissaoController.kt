package com.example.Percepta.controller

import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.model.ModelMissao
import com.example.Percepta.service.ServiceMissao
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/missoes")
@Tag(name = "Missões")
class MissaoController(
    private val serviceMissao: ServiceMissao
) {

    @Operation(summary = "Concluir missão", description = "Marca uma missão como concluída.")
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Missão concluída com sucesso",
            content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ApiResponse::class))]
        ),
        SwaggerApiResponse(responseCode = "404", description = "Missão não encontrada")
    )
    @PatchMapping("/{id}/concluir")
    @ResponseStatus(HttpStatus.OK)
    fun concluir(@PathVariable id: String): ApiResponse<MissaoResponse> {
        val data = serviceMissao.concluir(id)
        return ApiResponse(
            status = "success",
            message = "Missão concluída com sucesso",
            data = data
        )
    }

    @Operation(summary = "Gerar missões", description = "Gera missões para uma análise.")
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "201",
            description = "Missões geradas com sucesso",
            content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ApiResponse::class))]
        ),
        SwaggerApiResponse(responseCode = "404", description = "Análise não encontrada"),
        SwaggerApiResponse(responseCode = "422", description = "A análise não tem foto utilizável")
    )
    @PostMapping("/gerar/{analiseId}")
    @ResponseStatus(HttpStatus.CREATED)
    fun gerarMissoes(@PathVariable analiseId: String): ApiResponse<List<MissaoResponse>> {
        val data = serviceMissao.gerarMissoes(analiseId).map { converter(it) }
        return ApiResponse(
            status = "success",
            message = "Missões geradas com sucesso",
            data = data
        )
    }

    @Operation(summary = "Listar missões", description = "Lista as missões de uma análise.")
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Missões listadas com sucesso",
            content = [Content(mediaType = MediaType.APPLICATION_JSON_VALUE, schema = Schema(implementation = ApiResponse::class))]
        ),
        SwaggerApiResponse(responseCode = "404", description = "Análise não encontrada")
    )
    @GetMapping("/{analiseId}")
    @ResponseStatus(HttpStatus.OK)
    fun listarMissoes(@PathVariable analiseId: String): ApiResponse<List<MissaoResponse>> {
        val data = serviceMissao.listarMissoes(analiseId).map { converter(it) }
        return ApiResponse(
            status = "success",
            message = "Missões listadas com sucesso",
            data = data
        )
    }

    private fun converter(modelMissao: ModelMissao) = MissaoResponse(
        id = modelMissao.id,
        analiseId = modelMissao.analiseId,
        titulo = modelMissao.titulo,
        estado = modelMissao.estado,
        descricao = modelMissao.descricao,
        orientacaoPratica = modelMissao.orientacaoPratica,
        concluida = modelMissao.concluidaEm != null,
        concluidaEm = modelMissao.concluidaEm
    )
}