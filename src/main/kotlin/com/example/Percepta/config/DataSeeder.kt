package com.example.Percepta.config

import com.example.Percepta.model.ContextoModel
import com.example.Percepta.model.ObjetivoModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.repository.RepositoryObjetivoMongo
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class DataSeeder(
    private val contextos: RepositoryContextoMongo,
    private val objetivos: RepositoryObjetivoMongo
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        seedContextos()
        seedObjetivos()
    }

    private fun seedContextos() {
        listOf(
            "profissional" to "Profissional",
            "social" to "Social",
            "academico" to "Acadêmico"
        ).forEach { (codigo, nome) ->
            if (!contextos.existsByCodigo(codigo)) {
                contextos.save(ContextoModel(nome = nome, codigo = codigo))
            }
        }
    }

    private fun seedObjetivos() {
        listOf(
            "confianca" to "Confiança",
            "profissionalismo" to "Profissionalismo",
            "criatividade" to "Criatividade"
        ).forEach { (codigo, nome) ->
            if (!objetivos.existsByCodigo(codigo)) {
                objetivos.save(ObjetivoModel(nome = nome, codigo = codigo))
            }
        }
    }
}