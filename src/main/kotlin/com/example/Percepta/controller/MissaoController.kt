package com.example.Percepta.controller

import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.service.ServiceMissao
import org.springframework.web.bind.annotation.*
import org.springframework.http.HttpStatus
import com.example.Percepta.model.Missao
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import java.util.UUID

@RestController
@RequestMapping("/api/analises/{analiseId}/missoes")
class MissaoController(
    private val serviceMissao: ServiceMissao
){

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
            descricao = missao.descricao,
            orientacaoPratica = missao.orientacaoPratica,
            concluida = missao.concluidaEm != null,
            concluidaEm = missao.concluidaEm
        )
    }
}