package com.example.Percepta.service

import com.example.Percepta.analise.exception.AnaliseNaoEncontrada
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
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.repository.RepositoryUsuarioMongo
import org.springframework.stereotype.Service
import org.springframework.web.multipart.MultipartFile
import kotlin.math.roundToInt
import com.example.Percepta.genericExceptions.LimitePlanoExcedidoException
import java.time.YearMonth
import java.time.ZoneId

@Service
class ServiceAnalise(
    private val repositoryAnalise: RepositoryMongoAnalise,
    private val repositoryObjetivo: RepositoryObjetivoMongo,
    private val repositoryContexto: RepositoryContextoMongo,
    private val repositoryUsuario: RepositoryUsuarioMongo,
    private val clienteIa: ClienteIa
) {
    fun criar(
        idUsuario: String?,
        objetivoId: String?,
        contextoId: String?,
        foto: MultipartFile?,
        analiseOrigemId: String? = null
    ): AnaliseResponse {
        require(!idUsuario.isNullOrBlank()) { "Campo idUsuario é obrigatório" }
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

        // Verifica o plano e o limite mensal do usuário
        val usuario = repositoryUsuario.findByIdAndAtivoTrue(idUsuario)
            .orElseThrow {
                RecursoNaoEncontradoException("Usuário não encontrado")
            }

        val limiteMensal = when (usuario.plano.uppercase()) {
            "PREMIUM" -> 30
            else -> 3
        }

        val fusoHorario = ZoneId.of("America/Sao_Paulo")
        val mesAtual = YearMonth.now(fusoHorario)

        val inicioMes = mesAtual.atDay(1)
            .atStartOfDay(fusoHorario)
            .toInstant()

        val inicioProximoMes = mesAtual.plusMonths(1)
            .atDay(1)
            .atStartOfDay(fusoHorario)
            .toInstant()

        val analisesUtilizadas =
            repositoryAnalise.countByIdUsuarioAndAtivoTrueAndCriadaEmGreaterThanEqualAndCriadaEmLessThan(
                idUsuario,
                inicioMes,
                inicioProximoMes
            )

        if (analisesUtilizadas >= limiteMensal) {
            throw LimitePlanoExcedidoException(
                "Você atingiu o limite de $limiteMensal análises do seu plano ${usuario.plano} neste mês."
            )
        }



        val objetivo = repositoryObjetivo.findById(objetivoId)
            .orElseThrow { ObjetivoNaoEncontrado(objetivoId) }
        val contexto = repositoryContexto.findById(contextoId)
            .orElseThrow { ContextoNaoEncontrado(contextoId) }

        val respostaIa = clienteIa.analisar(
            AnaliseRequest(foto, tipoFoto, contexto.nome, objetivo.nome)
        )

        val analiseSalva = repositoryAnalise.save(
            ModelAnalise(
                idUsuario = idUsuario,
                objetivo = objetivo,
                contexto = contexto,
                respostaIa = respostaIa,
                analiseOrigemId = analiseOrigemId
            )
        )

        val id = requireNotNull(analiseSalva.id) {
            "A análise salva não retornou um identificador"
        }

        return analiseSalva.copy(id= id).toResponse()
    }

    fun listar(): List<AnaliseResponse> {
        return repositoryAnalise.findByAtivoTrue().map { it.toResponse() }
    }

    fun listarAnaliseId(id: String): AnaliseResponse {
        return repositoryAnalise.findByIdAndAtivoTrue(id).orElseThrow { AnaliseNaoEncontrada(id) }.toResponse()
    }

    fun listarAnalisesDoUsuarioId(idUsuario: String): List<AnaliseResponse> {
        return repositoryAnalise.findAllByIdUsuarioAndAtivoTrue(idUsuario).map { it.toResponse() }
    }

    fun listarAnalisesDoUsuarioEmail(emailUsuario: String): List<AnaliseResponse> {
        val usuario = repositoryUsuario
            .findByEmailAndAtivoTrue(emailUsuario.trim())
            .orElseThrow {
                RecursoNaoEncontradoException(
                    "Usuário com e-mail '$emailUsuario' não encontrado"
                )
            }

        return repositoryAnalise
            .findAllByIdUsuarioAndAtivoTrue(usuario.id)
            .map { it.toResponse() }
    }

    fun deletar(id: String) {
        val analise = repositoryAnalise.findByIdAndAtivoTrue(id)
            .orElseThrow { AnaliseNaoEncontrada(id) }
        repositoryAnalise.save(analise.copy(ativo = false))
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
            idUsuario = idUsuario,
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
            situacaoObjetivo = d.situacao,
            analiseOrigemId = analiseOrigemId,
            criadaEm = criadaEm.toString()
        )
    }
}