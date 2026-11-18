package com.example.Percepta

import com.example.Percepta.dto.RespostaIa
import com.example.Percepta.exception.FalhaAnaliseIaException
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith

class RespostaIaJsonTest {
    private val mapper = JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .build()

    @Test
    fun `desserializa compatibilidade_contexto_alvo como compatibilidade`() {
        val json = """
            {
              "foto_utilizavel": true,
              "motivo_se_nao": null,
              "roupa": null,
              "postura": null,
              "compatibilidade_contexto_alvo": 73,
              "feedback": null,
              "estado_principal": "OUTRO",
              "situacao_objetivo": null
            }
        """.trimIndent()

        val resposta = mapper.readValue(json, RespostaIa::class.java)

        assertEquals(73, resposta.compatibilidade)
    }

    @Test
    fun `aceita foto inutilizavel sem os demais campos`() {
        val resposta = mapper.readValue(
            """{"foto_utilizavel":false}""",
            RespostaIa::class.java
        )

        assertEquals(false, resposta.validate().fotoUtilizavel)
    }

    @Test
    fun `exige blocos roupa e postura para foto utilizavel`() {
        val resposta = mapper.readValue(
            """{"foto_utilizavel":true}""",
            RespostaIa::class.java
        )

        assertFailsWith<FalhaAnaliseIaException> { resposta.validate() }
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

        val resposta = mapper.readValue(json, RespostaIa::class.java)

        assertEquals(true, resposta.validate().fotoUtilizavel)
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

        val resposta = mapper.readValue(json, RespostaIa::class.java)

        assertFailsWith<FalhaAnaliseIaException> { resposta.validate() }
    }
}
