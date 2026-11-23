package com.example.Percepta.service

import com.example.Percepta.analise.repository.RepositoryMongoAnalise
import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.MissaoResponse
import com.example.Percepta.dto.NotasAnalise
import com.example.Percepta.genericExceptions.FotoInutilizavelException
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.model.EstadoMissao
import com.example.Percepta.model.ModelMissao
import com.example.Percepta.repository.RepositoryMissao
import org.springframework.stereotype.Service
import java.time.Instant
import kotlin.collections.emptyList

@Service
class ServiceMissao(
    private val analiseRepository: RepositoryMongoAnalise,
    private val repositoryMissao: RepositoryMissao,
    private val clienteIa: ClienteIa
) {
    fun gerarMissoes(idAnalise: String): List<ModelMissao> {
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

        val derivados = derivar(analise.objetivo.codigo, resposta)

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
                "Roupa: ${derivados.situacao?.roupa}," +
                        " Postura: ${derivados.situacao?.postura}",
            recomendacoes = emptyList(),
            pistas = emptyList(),
            feedback = resposta.interpretacaoContextual.orEmpty(),
        )

        val missoesGerais = clienteIa.gerarMissoes(request)

        val missoes = missoesGerais.missoes.map {
            ModelMissao(
                analiseId = idAnalise.toString(),
                titulo = it.titulo,
                descricao = it.texto,
                orientacaoPratica = it.orientacaoPratica
            )
        }
        return repositoryMissao.saveAll(missoes)
    }

    fun listarMissoes(idAnalise: String): List<ModelMissao> {

        if (!analiseRepository.existsById(idAnalise)) {
            throw RecursoNaoEncontradoException("Análise não encontrada")
        }

        return repositoryMissao.findByAnaliseId(idAnalise)
    }

    fun concluir(id: String): MissaoResponse {
        val missao = repositoryMissao.findById(id)
            .orElseThrow { RecursoNaoEncontradoException("Missão $id não encontrada") }

        if (missao.estado == EstadoMissao.CONCLUIDA) {
            return missao.toResponse()
        }

        val atualizada = missao.copy(
            estado = EstadoMissao.CONCLUIDA,
            concluidaEm = Instant.now().toString()
        )

        return repositoryMissao.save(atualizada).toResponse()
    }

    private fun ModelMissao.toResponse() = MissaoResponse(
        id = id,
        analiseId = analiseId,
        titulo = titulo,
        estado = estado,
        descricao = descricao,
        orientacaoPratica = orientacaoPratica,
        concluida = concluidaEm != null,
        concluidaEm = concluidaEm
    )
}