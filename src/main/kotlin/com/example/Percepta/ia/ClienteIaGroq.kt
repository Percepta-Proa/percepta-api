package com.example.Percepta.service

import com.example.Percepta.dto.AnaliseRequest
import com.example.Percepta.dto.GerarMissoesRequest
import com.example.Percepta.dto.GerarMissoesResponse
import com.example.Percepta.ia.dto.RespostaIa
import com.example.Percepta.genericExceptions.FalhaAnaliseIaException
import com.example.Percepta.genericExceptions.IaIndisponivelException
import com.example.Percepta.util.MarkdownSanitizer
import com.fasterxml.jackson.databind.ObjectMapper
import org.springframework.beans.factory.annotation.Value
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty
import org.springframework.core.io.ClassPathResource
import org.springframework.http.HttpHeaders
import org.springframework.http.MediaType
import org.springframework.stereotype.Service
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
    private val objectMapper: ObjectMapper = ObjectMapper().findAndRegisterModules(),
    @Value("\${groq.api.key:}") apiKey: String = "",
    @Value("\${groq.base.url:https://api.groq.com/openai/v1}") baseUrl: String = "",
    @Value("\${groq.model:qwen/qwen3.8-27b}") private val model: String = ""
) : ClienteIa {
    private val restClient = RestClient.builder()
        .baseUrl(baseUrl)
        .defaultHeader("Authorization", "Bearer $apiKey")
        .defaultHeader(HttpHeaders.CONTENT_TYPE, MediaType.APPLICATION_JSON_VALUE)
        .build()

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

        val json = groq(prompt, conteudo)

        return try {
            return converterParaObjeto(json, RespostaIa::class.java)
        } catch (e: RestClientException) {
            throw IaIndisponivelException()
        } catch (e: Exception) {
            throw FalhaAnaliseIaException(
                "Não foi possível interpretar a resposta da IA."
            )
        }
    }

    override fun gerarMissoes(request: GerarMissoesRequest): GerarMissoesResponse {
        val prompt = lerPrompt("PromptMissao")
        val json = groq(prompt, converterParaJson(request))

        return try {
            converterParaObjeto(json, GerarMissoesResponse::class.java)
        } catch (e: RestClientException) {
            throw IaIndisponivelException()
        } catch (e: Exception) {
            throw FalhaAnaliseIaException(
                "Não foi possível interpretar a resposta da IA."
            )
        }
    }

    private fun groq(system: String, contentUser: Any): String {

        val body = mapOf(
            "model" to model,
            "temperature" to 0.5,
            "response_format" to mapOf("type" to "json_object"),
            "messages" to listOf(
                mapOf("role" to "system", "content" to system),
                mapOf("role" to "user", "content" to contentUser)
            )
        )

        val resposta = restClient.post()
                .uri("/chat/completions")
                .body(body)
                .retrieve()
                .body(GroqResponse::class.java)
        return resposta?.choices?.firstOrNull()?.message?.content ?: ""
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