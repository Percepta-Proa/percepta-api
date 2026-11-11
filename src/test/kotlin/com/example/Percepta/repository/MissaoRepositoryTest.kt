package com.example.Percepta.repository

import com.example.Percepta.model.Missao
import org.springframework.beans.factory.annotation.Autowired
import org.junit.jupiter.api.Test
import kotlin.test.assertEquals

class MissaoRepositoryTest {

    @Autowired
    lateinit var repository: MissaoRepository

    @Test
    fun deveSalvarEBuscarMissao() {
        val missao = Missao(
            titulo = "Melhorar a postura",
            descricao = "Pratique uma postura confiante."
        )
        val salva = repository.save(missao)
        val id = requireNotNull(salva.id)
        try {
            val encontrada = repository.findById(id).orElseThrow()
            assertEquals(missao.titulo, encontrada.titulo)
            assertEquals(missao.descricao, encontrada.descricao)
        } finally {
            repository.deleteById(id)
        }
    }
}