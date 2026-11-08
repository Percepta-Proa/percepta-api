package com.example.Percepta.service

import com.example.Percepta.dto.CriarUsuarioRequest
import com.example.Percepta.dto.UsuarioResponse
import com.example.Percepta.model.UsuarioModel
import com.example.Percepta.repository.RepositoryUsuarioMongo
import org.springframework.stereotype.Service

@Service
class ServiceUsuario (
    private val repository: RepositoryUsuarioMongo
){
    fun criarUsuario(
        request: CriarUsuarioRequest
    ): UsuarioResponse {
        if (request.nome.isBlank() || request.nome.trim() == "") {
            println("Erro: nome vazio")
            throw IllegalArgumentException("O nome não pode ser vazio")
        }
        if (request.idade <=0)

        {
            println("Erro: idade inválida")
            throw IllegalArgumentException("Idade inválida")
        }
        val usuario = UsuarioModel(
            nome = request.nome,
            idade = request.idade
        )
        val usuarioSalvo = repository.save(usuario)

       // println("USUARIO ORIGINAL = $usuario")
       // println("USUARIO SALVO = $usuarioSalvo")

        return UsuarioResponse(
            id = usuarioSalvo.id,
            nome = usuarioSalvo.nome,
            idade = usuarioSalvo.idade
        )
    }
}