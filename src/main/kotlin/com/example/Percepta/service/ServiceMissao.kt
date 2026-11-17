package com.example.Percepta.service

import com.example.Percepta.analise.repository.RepositoryAnaliseMongo
import com.example.Percepta.exception.RecursoNaoEncontradoException
import com.example.Percepta.model.Missao
import com.example.Percepta.repository.MissaoRepository
import org.springframework.stereotype.Service
import java.util.UUID

@Service
class ServiceMissao(
    private val analiseRepository: RepositoryAnaliseMongo,
    private val missaoRepository: MissaoRepository,
    private val clienteIa: ClienteIa
) {
    fun gerarMissoes(idAnalise: UUID) {
        val analise = analiseRepository.findById(idAnalise)
            .orElseThrow {
                RecursoNaoEncontradoException("Analise não encontrada")
            }
    }

    fun listarMissoes(idAnalise: UUID): List<Missao> {

        if (!analiseRepository.existsById(idAnalise)) {
            throw RecursoNaoEncontradoException("Análise não encontrada")
        }

        return missaoRepository.findByAnaliseId(idAnalise.toString())
    }
}

