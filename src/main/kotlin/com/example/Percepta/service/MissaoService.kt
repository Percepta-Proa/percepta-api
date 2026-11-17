package com.example.Percepta.service

import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.exception.RecursoNaoEncontradoException
import com.example.Percepta.model.EstadoMissao
import com.example.Percepta.model.Missao
import com.example.Percepta.repository.MissaoRepository
import org.springframework.stereotype.Service
import java.time.Instant

@Service
class MissaoService(
    private val repository: MissaoRepository
) {

    fun concluir(id: String): MissaoResponse {
      //vai buscar ou dar error
        val missao = repository.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Missão $id não encontrada") }

     // verifica se ja foi concluida, se nao , mantem a primeira data
        if (missao.estado == EstadoMissao.CONCLUIDA) {
            return missao.toResponse()
        }

        // agr sim vai marcar
        val atualizada = missao.copy(
            estado = EstadoMissao.CONCLUIDA,
            concluidaEm = Instant.now().toString()
        )

        // devolution
        return repository.save(atualizada).toResponse()
    }

    private fun Missao.toResponse() = MissaoResponse(
        id = requireNotNull(id),
        titulo = titulo,
        descricao = descricao,
        estado = estado,
        concluidaEm = concluidaEm
    )
}