package com.example.Percepta.service

import com.example.Percepta.dto.RespostaIa
import com.example.Percepta.exception.RespostaIaInvalidaException
import com.example.Percepta.util.MarkdownSanitizer
import org.springframework.stereotype.Component
import tools.jackson.core.JacksonException
import tools.jackson.databind.ObjectMapper

@Component
class RespostaIaParser(
    private val objectMapper: ObjectMapper
) {
    fun parse(json: String): RespostaIa {
        val jsonSemCercas = MarkdownSanitizer.sanitize(json)
            ?.takeIf { it.isNotBlank() }
            ?: throw RespostaIaInvalidaException("A resposta da IA está vazia")

        val resposta: RespostaIa? = try {
            objectMapper.readValue(jsonSemCercas, RespostaIa::class.java)
        } catch (exception: JacksonException) {
            throw RespostaIaInvalidaException("A IA retornou um JSON inválido", exception)
        }

        return (resposta ?: throw RespostaIaInvalidaException("A resposta da IA deve ser um objeto JSON"))
            .validate()
            .sanitized()
    }
}
