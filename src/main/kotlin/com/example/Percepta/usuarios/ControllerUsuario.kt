package com.example.Percepta.controller

import com.example.Percepta.dto.ApiResponse
import com.example.Percepta.dto.CriarUsuarioRequest
import com.example.Percepta.dto.UsuarioResponse
import com.example.Percepta.service.ServiceUsuario
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.media.Content
import io.swagger.v3.oas.annotations.media.Schema
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse
import io.swagger.v3.oas.annotations.responses.ApiResponses
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.http.MediaType
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/usuarios")
class ControllerUsuario(
    private val serviceUsuario: ServiceUsuario
) {

    @Operation(
        summary = "Criar usuário",
        description = "Cria um novo usuário."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "201",
            description = "Usuário criado com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(
            responseCode = "409",
            description = "Usuário já existe (e-mail duplicado)"
        )
    )
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun criarUsuario(
        @Valid @RequestBody request: CriarUsuarioRequest
    ): ApiResponse<UsuarioResponse> {
        val data = serviceUsuario.criarUsuario(request)
        return ApiResponse(
            status = "success",
            message = "Usuário criado com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Listar ou buscar usuários por e-mail",
        description = "Retorna todos os usuários cadastrados ou busca pelo e-mail caso o parâmetro seja informado."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Usuários listados/buscados com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(
            responseCode = "404",
            description = "Usuário não encontrado"
        )
    )
    @GetMapping
    @ResponseStatus(HttpStatus.OK)
    fun listarOuBuscarPorEmail(
        @RequestParam(required = false) email: String?
    ): ApiResponse<List<UsuarioResponse>> {
        val data = if (!email.isNullOrBlank()) {
            listOf(serviceUsuario.buscarPorEmail(email))
        } else {
            serviceUsuario.listarUsuarios()
        }
        return ApiResponse(
            status = "success",
            message = if (!email.isNullOrBlank()) "Usuário encontrado com sucesso" else "Usuários listados com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Buscar usuário por ID",
        description = "Retorna o usuário correspondente ao ID fornecido."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Usuário encontrado com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(
            responseCode = "404",
            description = "Usuário não encontrado"
        )
    )
    @GetMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun buscarPorId(
        @PathVariable id: String
    ): ApiResponse<UsuarioResponse> {
        val data = serviceUsuario.buscarPorId(id)
        return ApiResponse(
            status = "success",
            message = "Usuário encontrado com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Buscar usuário por e-mail no path",
        description = "Retorna o usuário correspondente ao e-mail informado no path."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Usuário encontrado com sucesso",
            content = [
                Content(
                    mediaType = MediaType.APPLICATION_JSON_VALUE,
                    schema = Schema(implementation = ApiResponse::class)
                )
            ]
        ),
        SwaggerApiResponse(
            responseCode = "404",
            description = "Usuário não encontrado"
        )
    )
    @GetMapping("/email/{email}")
    @ResponseStatus(HttpStatus.OK)
    fun buscarPorEmailPath(
        @PathVariable email: String
    ): ApiResponse<UsuarioResponse> {
        val data = serviceUsuario.buscarPorEmail(email)
        return ApiResponse(
            status = "success",
            message = "Usuário encontrado com sucesso",
            data = data
        )
    }

    @Operation(
        summary = "Deletar usuário (Soft Delete)",
        description = "Desativa um usuário existente."
    )
    @ApiResponses(
        SwaggerApiResponse(
            responseCode = "200",
            description = "Usuário deletado com sucesso"
        ),
        SwaggerApiResponse(
            responseCode = "404",
            description = "Usuário não encontrado"
        )
    )
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    fun deletarUsuario(
        @PathVariable id: String
    ): ApiResponse<Unit> {
        serviceUsuario.deletarUsuario(id)
        return ApiResponse(
            status = "success",
            message = "Usuário deletado com sucesso"
        )
    }
}
