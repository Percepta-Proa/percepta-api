package com.example.Percepta.controller

import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.service.MissaoService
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
    private val service: MissaoService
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
}