package com.example.Percepta

import com.example.Percepta.exception.RespostaIaInvalidaException
import com.example.Percepta.service.RespostaIaParser
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RespostaIaJsonTest {
    private val mapper = JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .build()
    private val parser = RespostaIaParser(mapper)

    @Test
    fun `desserializa compatibilidade_contexto_alvo como compatibilidade`() {
        val json = """
            {
              "foto_utilizavel": false,
              "motivo_se_nao": null,
              "roupa": null,
              "postura": null,
              "compatibilidade_contexto_alvo": 73,
              "feedback": null,
              "estado_principal": "OUTRO",
              "situacao_objetivo": null
            }
        """.trimIndent()

        val resposta = parser.parse(json)

        assertEquals(73, resposta.compatibilidade)
    }

    @Test
    fun `aceita foto inutilizavel sem os demais campos`() {
        val resposta = parser.parse("""{"foto_utilizavel":false}""")

        assertEquals(false, resposta.fotoUtilizavel)
    }

    @Test
    fun `exige blocos roupa e postura para foto utilizavel`() {
        assertFailsWith<RespostaIaInvalidaException> { parser.parse("""{"foto_utilizavel":true}""") }
    }

    @Test
    fun `validar notas de roupa postura e compatibilidade entre zero e cem`() {
        val json = """
            {
              "foto_utilizavel": true,
              "roupa": {
                "confianca": 0,
                "profissionalismo": 100,
                "criatividade": null,
                "versatilidade": 50
              },
              "postura": {
                "confianca": null,
                "profissionalismo": 80,
                "criatividade": 1
              },
              "compatibilidade_contexto_alvo": 100
            }
        """.trimIndent()

        val resposta = parser.parse(json)

        assertEquals(true, resposta.fotoUtilizavel)
    }

    @Test
    fun `rejeita nota fora do intervalo permitido`() {
        val json = """
            {
              "foto_utilizavel": true,
              "roupa": {
                "confianca": 101,
                "profissionalismo": null,
                "criatividade": null,
                "versatilidade": null
              },
              "postura": {
                "confianca": null,
                "profissionalismo": null,
                "criatividade": null
              }
            }
        """.trimIndent()

        assertFailsWith<RespostaIaInvalidaException> { parser.parse(json) }
    }

    @Test
    fun `lanca excecao propria para json malformado`() {
        assertFailsWith<RespostaIaInvalidaException> {
            parser.parse("""{"foto_utilizavel":true""")
        }
    }

    @Test
    fun `lanca excecao propria quando json nao e um objeto`() {
        assertFailsWith<RespostaIaInvalidaException> { parser.parse("null") }
    }

    @Test
    fun `lanca excecao propria para enum desconhecido`() {
        val json = """
            {
              "foto_utilizavel": true,
              "estado_principal": "DESCONHECIDO",
              "roupa": {},
              "postura": {}
            }
        """.trimIndent()

        assertFailsWith<RespostaIaInvalidaException> { parser.parse(json) }
    }
}
