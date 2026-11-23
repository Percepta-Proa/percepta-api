package com.example.Percepta.controller

import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.service.ServiceMissao
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import com.example.Percepta.model.ModelMissao
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/missoes")
@Tag(name = "Missões")
class MissaoController(
    private val serviceMissao: ServiceMissao
) {

    @PatchMapping("/{id}/concluir")
    @Operation(
        summary = "Concluir missão",
        description = "Marca uma missão como concluída."
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Missão concluída"),
        ApiResponse(responseCode = "404", description = "Missão não encontrada")
    )
    fun concluir(@PathVariable id: String): MissaoResponse = serviceMissao.concluir(id)

    @Operation(
        summary = "Gerar missões",
        description = "Gera missões para uma análise."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Missões geradas com sucesso"),
        ApiResponse(responseCode = "404", description = "Análise não encontrada"),
        ApiResponse(responseCode = "422", description = "A análise não tem foto utilizável")
    ])
    @PostMapping("/gerar/{analiseId}")
    @ResponseStatus(HttpStatus.CREATED)
    fun gerarMissoes(
        @PathVariable analiseId: String
    ): List<MissaoResponse> {
        return serviceMissao.gerarMissoes(analiseId)
            .map { converter(it) }
    }

    @Operation(
        summary = "Listar missões",
        description = "Lista as missões de uma análise."
    )
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Missões listadas com sucesso"),
        ApiResponse(responseCode = "404", description = "Análise não encontrada")
    ])
    @GetMapping("/{analiseId}")
    fun listarMissoes(
        @PathVariable analiseId: String
    ): List<MissaoResponse> {
        return serviceMissao.listarMissoes(analiseId)
            .map { converter(it) }
    }

    private fun converter(modelMissao: ModelMissao): MissaoResponse {
        return MissaoResponse(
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
}