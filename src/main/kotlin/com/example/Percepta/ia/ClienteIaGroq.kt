package com.example.Percepta.service

import com.example.Percepta.config.IaRestClientFactory
import com.example.Percepta.dto.AnaliseRequest
import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.GerarMissoesResponse
import com.example.Percepta.ia.dto.RespostaIa
import com.example.Percepta.genericExceptions.FalhaAnaliseIaException
import com.example.Percepta.exceptions.RespostaIaInvalidaException
import com.example.Percepta.genericExceptions.IaIndisponivelException
import com.example.Percepta.ia.exception.IaLimiteExcedidoException
import com.example.Percepta.util.MarkdownSanitizer
import com.fasterxml.jackson.core.JsonProcessingException
import com.fasterxml.jackson.databind.ObjectMapper
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpHeaders
import org.springframework.stereotype.Service
import org.springframework.web.client.HttpClientErrorException
import org.springframework.web.client.HttpServerErrorException
import org.springframework.web.client.ResourceAccessException
import org.springframework.web.client.RestClient
import org.springframework.web.client.RestClientException
import java.nio.charset.StandardCharsets
import java.util.Base64

@Service
@ConditionalOnProperty(
    name = ["percepta.ia.provider"],
    havingValue = "groq"
)
class ClienteIaGroq(
    restClientFactory: IaRestClientFactory,
    private val objectMapper: ObjectMapper = ObjectMapper().findAndRegisterModules(),
    @Value("\${groq.api.key:}") apiKey: String = "",
    @Value("\${groq.base.url:https://api.groq.com/openai/v1}") baseUrl: String = "",
    @Value("\${groq.model:qwen/qwen3.8-27b}") private val model: String = "",
    @Value("\${ia.max.tentativas:3}") private val maxTentativas: Int = 3,
    @Value("\${ia.tentar.novamente.ms:2000}") private val tentarNovamenteMs: Long = 2000
) : ClienteIa {

    private val log = LoggerFactory.getLogger(ClienteIaGroq::class.java)

    private val cleanApiKey = apiKey.substringBefore('#').trim()

    private val restClient = restClientFactory.criar(
        baseUrl,
        mapOf(HttpHeaders.AUTHORIZATION to "Bearer $cleanApiKey")
    )

    override fun analisar(
        request : AnaliseRequest
    ): RespostaIa {
        val (foto, tipoFoto, contextoAlvo, objetivoAlvo) = request
        val prompt = lerPrompt("PromptAnalise")
        val base64 = Base64.getEncoder().encodeToString(foto.bytes)

        val conteudo = listOf(
            mapOf(
                "type" to "text",
                "text" to "contexto_alvo: $contextoAlvo\nobjetivo_alvo: $objetivoAlvo"
            ),
            mapOf(
                "type" to "image_url",
                "image_url" to mapOf("url" to "data:$tipoFoto;base64,$base64")
            )
        )

        return chamarEConverter(prompt, conteudo, RespostaIa::class.java)
    }

    override fun gerarMissoes(request: GerarMissoesRequest): GerarMissoesResponse {
        val prompt = lerPrompt("PromptMissao")

        return chamarEConverter(prompt, converterParaJson(request), GerarMissoesResponse::class.java)
    }

    private fun <T> chamarEConverter(system: String, contentUser: Any, tipo: Class<T>): T =
        try {
            converterParaObjeto(groq(system, contentUser), tipo)
        } catch (e: HttpClientErrorException.TooManyRequests) {
            throw IaLimiteExcedidoException(erro = e)
        } catch (e: HttpClientErrorException.BadRequest) {
            throw RespostaIaInvalidaException(cause = e)
        } catch (e: RestClientException) {
            throw IaIndisponivelException(erro = e)
        } catch (e: JsonProcessingException) {
            throw RespostaIaInvalidaException(cause = e)
        } catch (e: Exception) {
            throw FalhaAnaliseIaException(
                "Não foi possível interpretar a resposta da IA.",
                cause = e
            )
        }

    private fun groq(system: String, contentUser: Any): String {

        val body = mapOf(
            "model" to model,
            "max_completion_tokens" to 2000,
            "temperature" to 0.5,
            "response_format" to mapOf("type" to "json_object"),
            "messages" to listOf(
                mapOf("role" to "system", "content" to system),
                mapOf("role" to "user", "content" to contentUser)
            )
        )

        var tentativas = 0
        while (true){
            tentativas++
            try {
                val resposta = restClient.post()
                    .uri("/chat/completions")
                    .body(body)
                    .retrieve()
                    .body(GroqResponse::class.java)
                return resposta?.choices?.firstOrNull()?.message?.content ?: ""
            } catch (e: RestClientException) {
                val passageiro = e is ResourceAccessException || e is HttpServerErrorException
                if (!passageiro || tentativas >= maxTentativas) throw e

                log.warn("Groq falhou (tentativa {} de {}); tentando novamente", tentativas, maxTentativas)
                Thread.sleep(tentarNovamenteMs)
            }
        }
    }

    private fun <T> converterParaObjeto(json: String, tipo: Class<T>): T {
        val jsonLimpo = MarkdownSanitizer.sanitize(json) ?: json
        return objectMapper.readValue(jsonLimpo, tipo)
    }

    private fun <T> converterParaJson(objeto: T): String =
        objectMapper.writeValueAsString(objeto)

    private fun lerPrompt(nome: String): String =
        ClassPathResource(nome).getContentAsString(StandardCharsets.UTF_8)

    private data class GroqResponse(val choices: List<Choice> = emptyList())
    private data class Choice(val message: Message? = null)
    private data class Message(val content: String? = null)
}