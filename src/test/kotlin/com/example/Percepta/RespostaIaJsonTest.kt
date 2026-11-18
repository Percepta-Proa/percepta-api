package com.example.Percepta

import com.example.Percepta.dto.RespostaIa
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import kotlin.test.Test
import kotlin.test.assertEquals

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
}
