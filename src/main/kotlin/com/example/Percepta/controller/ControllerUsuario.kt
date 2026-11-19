package com.example.Percepta.controller

import com.example.Percepta.dto.CriarUsuarioRequest
import com.example.Percepta.dto.UsuarioResponse
import com.example.Percepta.service.ServiceUsuario
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.responses.ApiResponses
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController


@RestController
@RequestMapping("/api/usuarios")
class ControllerUsuario
    (
private val serviceUsuario: ServiceUsuario
){
    @Operation(
        summary = "Criar usuário",
        description = "Cria um novo usuário."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "201",
            description = "Usuário criado com sucesso"
        ),
        SwaggerApiResponse(
            responseCode = "409",
            description = "Usuário já existe"
        )
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criarUsuario(
        @Valid @RequestBody request : CriarUsuarioRequest): UsuarioResponse
    {
return serviceUsuario.criarUsuario(request)
    }
}