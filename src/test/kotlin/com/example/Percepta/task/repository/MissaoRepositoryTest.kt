package com.example.Percepta.task.repository

import com.example.Percepta.task.model.Missao
import org.springframework.beans.factory.annotation.Autowired
import org.junit.jupiter.api.Test
import org.springframework.boot.test.autoconfigure.data.mongo.DataMongoTest
import kotlin.test.assertEquals

@DataMongoTest(
    properties = [
        "spring.data.mongodb.uri=mongodb://localhost:27017/percepta_test"
    ]
)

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