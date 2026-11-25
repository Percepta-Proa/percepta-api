package com.example.Percepta.service

import com.example.Percepta.dto.UsoResponse
import com.example.Percepta.genericExceptions.LimiteAnalisesAtingidoException
import com.example.Percepta.model.ConsumoAnaliseModel
import com.example.Percepta.model.PeriodoLimite
import com.example.Percepta.repository.RepositoryConsumoAnaliseMongo
import org.springframework.dao.DuplicateKeyException
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Criteria
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.Update
import org.springframework.stereotype.Service
import java.time.Instant
import java.time.LocalDate
import java.time.YearMonth

interface ServiceLimiteAnalise {
    fun consumir(usuarioId: String)
    fun devolver(usuarioId: String)
    fun consultarUso(usuarioId: String): UsoResponse
}

@Service
class ServiceLimiteAnaliseImplementation(
    private val servicePlano: ServicePlano,
    private val mongoTemplate: MongoTemplate,
    private val repositoryConsumoAnalise: RepositoryConsumoAnaliseMongo
) : ServiceLimiteAnalise {

    override fun consumir(usuarioId: String) {
        val plano = servicePlano.planoDe(usuarioId)
        val limite = plano.limiteAnalises ?: return
        val periodo = chavePeriodo(plano.periodoLimite)
        val porUsuario = Criteria.where("usuarioId").`is`(usuarioId).and("periodo").`is`(periodo)

        try {
            mongoTemplate.upsert(
                Query.query(porUsuario),
                Update().setOnInsert("quantidade", 0).setOnInsert("atualizadoEm", Instant.now()),
                ConsumoAnaliseModel::class.java
            )
        } catch (_: DuplicateKeyException) {
            // Document already created concurrently
        }

        val result = mongoTemplate.updateFirst(
            Query.query(porUsuario.and("quantidade").lt(limite)),
            Update().inc("quantidade", 1).set("atualizadoEm", Instant.now()),
            ConsumoAnaliseModel::class.java
        )

        if (result.modifiedCount == 0L) {
            throw LimiteAnalisesAtingidoException("Você usou suas $limite análises gratuitas. Conheça nossos planos.")
        }
    }

    override fun devolver(usuarioId: String) {
        val plano = servicePlano.planoDe(usuarioId)
        if (plano.limiteAnalises == null) return
        val periodo = chavePeriodo(plano.periodoLimite)
        val porUsuario = Criteria.where("usuarioId").`is`(usuarioId).and("periodo").`is`(periodo)

        mongoTemplate.updateFirst(
            Query.query(porUsuario.and("quantidade").gt(0)),
            Update().inc("quantidade", -1).set("atualizadoEm", Instant.now()),
            ConsumoAnaliseModel::class.java
        )
    }

    override fun consultarUso(usuarioId: String): UsoResponse {
        val plano = servicePlano.planoDe(usuarioId)
        val limite = plano.limiteAnalises
        if (limite == null) {
            return UsoResponse(
                planoCodigo = plano.codigo,
                limite = null,
                usadas = 0,
                restantes = null
            )
        }
        val periodo = chavePeriodo(plano.periodoLimite)
        val consumo = repositoryConsumoAnalise.findByUsuarioIdAndPeriodo(usuarioId, periodo).orElse(null)
        val usadas = consumo?.quantidade ?: 0
        val restantes = (limite - usadas).coerceAtLeast(0)

        return UsoResponse(
            planoCodigo = plano.codigo,
            limite = limite,
            usadas = usadas,
            restantes = restantes
        )
    }

    private fun chavePeriodo(periodoLimite: PeriodoLimite?): String {
        return when (periodoLimite) {
            PeriodoLimite.TOTAL -> "TOTAL"
            PeriodoLimite.DIARIO -> LocalDate.now().toString()
            PeriodoLimite.MENSAL -> YearMonth.now().toString()
            null -> "TOTAL"
        }
    }
}
