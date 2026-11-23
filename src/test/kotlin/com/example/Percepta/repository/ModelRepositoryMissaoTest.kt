package com.example.Percepta.repository

import com.example.Percepta.model.ModelMissao
import org.springframework.beans.factory.annotation.Autowired
import org.junit.jupiter.api.Test
import org.springframework.boot.test.context.SpringBootTest
import kotlin.test.assertEquals

@SpringBootTest
class ModelRepositoryMissaoTest {

    @Autowired
    lateinit var repository: RepositoryMissao

    @Test
    fun deveSalvarEBuscarMissao() {
        val modelMissao = ModelMissao(
            analiseId = "Analise-teste-001",
            titulo = "Melhorar a postura",
            descricao = "Pratique uma postura confiante.",
            orientacaoPratica = "Pratique em frente ao espelho."
        )
        val salva = repository.save(modelMissao)
        val id = requireNotNull(salva.id)
        try {
            val encontrada = repository.findById(id).orElseThrow()
            assertEquals(modelMissao.titulo, encontrada.titulo)
            assertEquals(modelMissao.descricao, encontrada.descricao)
        } finally {
            repository.deleteById(id)
        }
    }
}