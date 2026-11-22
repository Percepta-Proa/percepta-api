package com.example.Percepta.service

import com.example.Percepta.dto.AnaliseResponse
import com.example.Percepta.exception.ContextoException.ContextoNaoEncontrado
import com.example.Percepta.exception.FotoMuitoGrandeException
import com.example.Percepta.exception.ObjetivoException.ObjetivoNaoEncontrado
import com.example.Percepta.exception.TipoFotoNaoSuportadoException
import com.example.Percepta.model.AnaliseModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.repository.RepositoryObjetivoMongo
import com.example.Percepta.analise.repository.RepositoryAnaliseMongo
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import java.util.UUID

@Service
class ServiceAnalise(
    private val repositoryAnalise: RepositoryAnaliseMongo,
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
            foto = foto.bytes,
            tipoFoto = tipoFoto,
            contextoAlvo = contexto.nome,
            objetivoAlvo = objetivo.nome
        )
        val analiseSalva = repositoryAnalise.save(
            AnaliseModel(
                objetivo = objetivo,
                contexto = contexto,
                respostaIa = respostaIa
            )
        )
        val id = requireNotNull(analiseSalva.id) {
            "A análise salva não retornou um identificador"
        }

        return AnaliseResponse(
            id = id.toString(),
            contextoId = contexto.id,
            objetivoId = objetivo.id,

            fotoUtilizavel = respostaIa.fotoUtilizavel,
            motivoSeNao = respostaIa.motivoSeNao,

            compatibilidadeContextoAlvo =
                respostaIa.compatibilidadeContextoAlvo,

            metricas = respostaIa.metricas,

            roupa = respostaIa.roupa,
            postura = respostaIa.postura,

            observacoes = respostaIa.observacoes,
            interpretacaoContextual = respostaIa.interpretacaoContextual,
            pontosFortes = respostaIa.pontosFortes,
            ajustesSugeridos = respostaIa.ajustesSugeridos,
            investimento = respostaIa.investimento,

            estadoPrincipal = respostaIa.estadoPrincipal,
            situacaoObjetivo = respostaIa.situacaoObjetivo
        )
    }

    private companion object {
        const val TAMANHO_MAXIMO_FOTO = 5L * 1024 * 1024
        val TIPOS_FOTO_ACEITOS = setOf("image/jpeg", "image/png", "image/webp")
    }
}
