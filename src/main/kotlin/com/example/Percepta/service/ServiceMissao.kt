package com.example.Percepta.service

import com.example.Percepta.analise.repository.RepositoryAnaliseMongo
import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.NotasAnalise
import com.example.Percepta.exception.FotoInutilizavelException
import com.example.Percepta.exception.RecursoNaoEncontradoException
import com.example.Percepta.model.Missao
import com.example.Percepta.repository.MissaoRepository
import org.springframework.stereotype.Service
import java.util.UUID
import kotlin.collections.emptyList

@Service
class ServiceMissao(
    private val analiseRepository: RepositoryAnaliseMongo,
    private val missaoRepository: MissaoRepository,
    private val clienteIa: ClienteIa
) {
    fun gerarMissoes(idAnalise: UUID): List<Missao> {
        val analise = analiseRepository.findById(idAnalise)
            .orElseThrow {
                RecursoNaoEncontradoException("Analise não encontrada")
            }

        val resposta = analise.respostaIa

        if (resposta == null || !resposta.fotoUtilizavel) {
            throw FotoInutilizavelException(
                "a análise não possui uma foto utilizável"
            )
        }

        val request = GerarMissoesRequest(
            objetivo = analise.objetivo.nome,
            contexto = analise.contexto.nome,
            notas = NotasAnalise(
                profissinalismo = resposta.roupa?.profissionalismo,
                confiancaVisualPercebida = resposta.roupa?.confianca,
                criatividadeVisual = resposta.roupa?.criatividade,
                versatilidade = resposta.roupa?.versatilidade,
            ),
            situacaoDoObjetivo =
                "Roupa: ${resposta.situacaoObjetivo?.roupa}," +
                        " Postura: ${resposta.situacaoObjetivo?.postura}",
            recomendacoes = emptyList(),
            pistas = emptyList(),
            feedback = resposta.feedback.orEmpty(),
        )

        val missoesGerais = clienteIa.gerarMissoes(request)

        val missoes = missoesGerais.missoes.map {
            Missao(
                analiseId = idAnalise.toString(),
                titulo = it.titulo,
                descricao = it.texto,
                orientacaoPratica = it.orientacaoPratica
            )
        }
        return missaoRepository.saveAll(missoes)
    }

        fun listarMissoes(idAnalise: UUID): List<Missao> {

            if (!analiseRepository.existsById(idAnalise)) {
                throw RecursoNaoEncontradoException("Análise não encontrada")
            }

            return missaoRepository.findByAnaliseId(idAnalise.toString())
        }
    }

