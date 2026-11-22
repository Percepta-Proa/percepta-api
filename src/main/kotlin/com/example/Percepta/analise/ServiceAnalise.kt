package com.example.Percepta.service

import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.contexto.ContextoException.ContextoNaoEncontrado
import com.example.Percepta.genericExceptions.FotoMuitoGrandeException
import com.example.Percepta.objetivo.ObjetivoException.ObjetivoNaoEncontrado
import com.example.Percepta.genericExceptions.TipoFotoNaoSuportadoException
import com.example.Percepta.model.ModelAnalise
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.repository.RepositoryObjetivoMongo
import com.example.Percepta.analise.repository.RepositoryMongoAnalise
import com.example.Percepta.dto.AnaliseRequest
import com.example.Percepta.dto.InvestimentoResponse
import com.example.Percepta.dto.MetricasResponse
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import kotlin.math.roundToInt

@Service
class ServiceAnalise(
    private val repositoryAnalise: RepositoryMongoAnalise,
    private val repositoryObjetivo: RepositoryObjetivoMongo,
    private val repositoryContexto: RepositoryContextoMongo,
    private val clienteIa: ClienteIa
) {
    fun criar(objetivoId: String?, contextoId: String?, foto: MultipartFile?): AnaliseResponse {
        require(!objetivoId.isNullOrBlank()) { "Campo objetivoId é obrigatório" }
        require(!contextoId.isNullOrBlank()) { "Campo contextoId é obrigatório" }
        require(foto != null && !foto.isEmpty) { "Campo foto é obrigatório" }

        if (foto.size > TAMANHO_MAXIMO_FOTO) {
            throw FotoMuitoGrandeException()
        }

        val tipoFoto = foto.contentType
            ?.substringBefore(';')
            ?.trim()
            ?.lowercase()
            ?.takeIf { it in TIPOS_FOTO_ACEITOS }
            ?: throw TipoFotoNaoSuportadoException()

        val objetivo = repositoryObjetivo.findById(objetivoId)
            .orElseThrow { ObjetivoNaoEncontrado(objetivoId) }
        val contexto = repositoryContexto.findById(contextoId)
            .orElseThrow { ContextoNaoEncontrado(contextoId) }

        val respostaIa = clienteIa.analisar(
            AnaliseRequest(foto, tipoFoto, contexto.nome, objetivo.nome)
        )

        val analiseSalva = repositoryAnalise.save(
            ModelAnalise(
                objetivo = objetivo,
                contexto = contexto,
                respostaIa = respostaIa
            )
        )

        val id = requireNotNull(analiseSalva.id) {
            "A análise salva não retornou um identificador"
        }

        return analiseSalva.copy(id= id).toResponse()
    }

    fun listar(): List<AnaliseResponse> {
        return repositoryAnalise.findAll().map { it.toResponse() }
    }

    private companion object {
        const val TAMANHO_MAXIMO_FOTO = 5L * 1024 * 1024
        val TIPOS_FOTO_ACEITOS = setOf("image/jpeg", "image/png", "image/webp")
    }

    private fun ModelAnalise.toResponse(): AnaliseResponse {
        val d = derivar(objetivo.codigo, respostaIa)
        val respostaUtilizavel = respostaIa?.takeIf { it.fotoUtilizavel }

        return AnaliseResponse(
            id = id,
            contextoId = contexto.id,
            objetivoId = objetivo.id,

            fotoUtilizavel = respostaIa?.fotoUtilizavel ?: false,
            motivoSeNao = respostaIa?.motivoSeNao,

            compatibilidadeContextoAlvo =
                respostaIa?.compatibilidadeContextoAlvo,

            metricas = respostaUtilizavel?.let {
                MetricasResponse(
                    profissionalismo = d.medias.profissionalismo?.roundToInt(),
                    confianca = d.medias.confianca?.roundToInt(),
                    criatividade = d.medias.criatividade?.roundToInt(),
                    versatilidade = it.roupa?.versatilidade
                )
            },

            roupa = respostaIa?.roupa,
            postura = respostaIa?.postura,

            observacoes = respostaIa?.observacoes,
            interpretacaoContextual = respostaIa?.interpretacaoContextual,
            pontosFortes = respostaIa?.pontosFortes,
            ajustesSugeridos = respostaIa?.ajustesSugeridos,
            investimento = respostaIa?.investimento?.let {
                InvestimentoResponse(semCusto = it.semCusto, baixoCusto = it.baixoCusto)
            },

            estadoPrincipal = d.estado,
            situacaoObjetivo = d.situacao
        )
    }
}