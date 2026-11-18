package com.example.Percepta.controller


import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.service.MissaoService
import com.example.Percepta.service.ServiceMissao
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import com.example.Percepta.model.Missao
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@RestController
@RequestMapping("/api/missoes")
@Tag(name = "Missões")
class MissaoController(
    private val service: MissaoService,
    private val serviceMissao: ServiceMissao
) {

    @PatchMapping("/{id}/concluir")
    @Operation(
        summary = "Conclui uma missão",
        description = "Marca a missão como CONCLUIDA e grava a data/hora. Se já estiver concluída, mantém a data original."
    )
    @ApiResponses(
        ApiResponse(responseCode = "200", description = "Missão concluída"),
        ApiResponse(responseCode = "404", description = "Missão não encontrada")
    )
    fun concluir(@PathVariable id: String): MissaoResponse = service.concluir(id)

    @Operation(summary = "Gerar três missôes de uma análise")
    @ApiResponses(value = [
        ApiResponse(responseCode = "201", description = "Missões geradas com sucesso"),
        ApiResponse(responseCode = "404", description = "Análise não encontrada"),
        ApiResponse(responseCode = "422", description = "A análise não tem foto utilizável")
    ])

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun gerarMissoes(
        @PathVariable analiseId: UUID
    ): List<MissaoResponse> {
        return serviceMissao.gerarMissoes(analiseId)
            .map { converter(it) }
    }

    @Operation(summary = "Listar missões de uma análise")
    @ApiResponses(value = [
        ApiResponse(responseCode = "200", description = "Missões listadas com sucesso"),
        ApiResponse(responseCode = "404", description = "Análise não encontrada")
    ])

    @GetMapping
    fun listarMissoes(
        @PathVariable analiseId: UUID
    ): List<MissaoResponse> {
        return serviceMissao.listarMissoes(analiseId)
            .map { converter(it) }
    }

    private fun converter(missao: Missao): MissaoResponse {
        return MissaoResponse(
            id = missao.id,
            analiseId = missao.analiseId,
            titulo = missao.titulo,
            estado = missao.estado,
            descricao = missao.descricao,
            orientacaoPratica = missao.orientacaoPratica,
            concluida = missao.concluidaEm != null,
            concluidaEm = missao.concluidaEm
        )
    }

}