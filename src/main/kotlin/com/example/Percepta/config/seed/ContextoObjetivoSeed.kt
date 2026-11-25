package com.example.Percepta.config

import com.example.Percepta.model.ModelContexto
import com.example.Percepta.model.ObjetivoModel
import com.example.Percepta.model.PeriodoLimite
import com.example.Percepta.model.PlanoModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.repository.RepositoryObjetivoMongo
import com.example.Percepta.repository.RepositoryPlanoMongo
import org.springframework.boot.ApplicationArguments
import org.springframework.boot.ApplicationRunner
import org.springframework.stereotype.Component

@Component
class ContextoObjetivoSeed(
    private val contextos: RepositoryContextoMongo,
    private val objetivos: RepositoryObjetivoMongo,
    private val planos: RepositoryPlanoMongo
) : ApplicationRunner {

    override fun run(args: ApplicationArguments) {
        seedContextos()
        seedObjetivos()
        seedPlanos()
    }

    private fun seedContextos() {
        listOf(
            "entrevista" to "Entrevista",
            "apresentacao_social" to "Apresentação social",
            "apresentacao_profissional" to "Apresentação profissional",
            "pitch" to "Pitch",
            "apresentacao_pessoal" to "Apresentação pessoal"
        ).forEach { (codigo, nome) ->
            if (!contextos.existsByCodigo(codigo)) {
                contextos.save(ModelContexto(nome = nome, codigo = codigo))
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

    private fun seedPlanos() {
        listOf(
            PlanoModel(
                codigo = "freemium",
                nome = "Freemium",
                descricao = "Plano gratuito com limite de análises.",
                beneficios = listOf("2 análises gratuitas", "Feedback de IA"),
                limiteAnalises = 2,
                periodoLimite = PeriodoLimite.TOTAL,
                ordem = 1
            ),
            PlanoModel(
                codigo = "pro",
                nome = "Pro",
                descricao = "Plano completo para usuários frequentes.",
                beneficios = listOf("Análises ilimitadas", "Acesso a todos os recursos"),
                limiteAnalises = null,
                periodoLimite = null,
                ordem = 2
            ),
            PlanoModel(
                codigo = "ultimate",
                nome = "Ultimate",
                descricao = "Plano avançado com suporte prioritário.",
                beneficios = listOf("Análises ilimitadas", "Prioridade de processamento"),
                limiteAnalises = null,
                periodoLimite = null,
                ordem = 3
            )
        ).forEach { plano ->
            if (!planos.existsByCodigo(plano.codigo)) {
                planos.save(plano)
            }
        }
    }
}
