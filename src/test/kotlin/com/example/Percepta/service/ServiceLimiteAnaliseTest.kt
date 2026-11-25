package com.example.Percepta.service

import com.example.Percepta.genericExceptions.LimiteAnalisesAtingidoException
import com.example.Percepta.model.ConsumoAnaliseModel
import com.example.Percepta.model.PeriodoLimite
import com.example.Percepta.model.PlanoModel
import com.example.Percepta.repository.RepositoryConsumoAnaliseMongo
import com.mongodb.client.result.UpdateResult
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.mockito.kotlin.any
import org.mockito.kotlin.eq
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.data.mongodb.core.MongoTemplate
import org.springframework.data.mongodb.core.query.Query
import org.springframework.data.mongodb.core.query.UpdateDefinition
import java.util.Optional
import java.util.concurrent.Executors
import java.util.concurrent.TimeUnit
import java.util.concurrent.atomic.AtomicInteger

class ServiceLimiteAnaliseTest {

    private val servicePlano = mock<ServicePlano>()
    private val mongoTemplate = mock<MongoTemplate>()
    private val repositoryConsumoAnalise = mock<RepositoryConsumoAnaliseMongo>()

    private lateinit var serviceLimiteAnalise: ServiceLimiteAnalise

    private val freemiumPlan = PlanoModel(
        codigo = "freemium",
        nome = "Freemium",
        descricao = "Desc",
        limiteAnalises = 2,
        periodoLimite = PeriodoLimite.TOTAL,
        ordem = 1
    )

    private val proPlan = PlanoModel(
        codigo = "pro",
        nome = "Pro",
        descricao = "Desc",
        limiteAnalises = null,
        periodoLimite = null,
        ordem = 2
    )

    @BeforeEach
    fun setup() {
        whenever(mongoTemplate.upsert(any<Query>(), any<UpdateDefinition>(), eq(ConsumoAnaliseModel::class.java)))
            .thenReturn(UpdateResult.acknowledged(0, 0L, null))

        serviceLimiteAnalise = ServiceLimiteAnaliseImplementation(
            servicePlano,
            mongoTemplate,
            repositoryConsumoAnalise
        )
    }

    @Test
    fun `consumir permite ate 2 analises e bloqueia na 3a para freemium`() {
        val usuarioId = "device-uuid-1"
        whenever(servicePlano.planoDe(usuarioId)).thenReturn(freemiumPlan)

        val updateSuccess = UpdateResult.acknowledged(1, 1L, null)
        val updateFailure = UpdateResult.acknowledged(0, 0L, null)

        whenever(mongoTemplate.updateFirst(any<Query>(), any<UpdateDefinition>(), eq(ConsumoAnaliseModel::class.java)))
            .thenReturn(updateSuccess)
            .thenReturn(updateSuccess)
            .thenReturn(updateFailure)

        // 1ª análise: OK
        serviceLimiteAnalise.consumir(usuarioId)

        // 2ª análise: OK
        serviceLimiteAnalise.consumir(usuarioId)

        // 3ª análise: Bloqueia e lança exceção
        assertThrows<LimiteAnalisesAtingidoException> {
            serviceLimiteAnalise.consumir(usuarioId)
        }
    }

    @Test
    fun `consumir nao bloqueia plano com limiteAnalises nulo`() {
        val usuarioId = "device-uuid-pro"
        whenever(servicePlano.planoDe(usuarioId)).thenReturn(proPlan)

        serviceLimiteAnalise.consumir(usuarioId)
        serviceLimiteAnalise.consumir(usuarioId)
        serviceLimiteAnalise.consumir(usuarioId)
    }

    @Test
    fun `devolver diminui quantidade quando analise falha`() {
        val usuarioId = "device-uuid-1"
        whenever(servicePlano.planoDe(usuarioId)).thenReturn(freemiumPlan)

        val updateResult = UpdateResult.acknowledged(1, 1L, null)
        whenever(mongoTemplate.updateFirst(any<Query>(), any<UpdateDefinition>(), eq(ConsumoAnaliseModel::class.java)))
            .thenReturn(updateResult)

        serviceLimiteAnalise.devolver(usuarioId)
    }

    @Test
    fun `consultarUso retorna usadas e restantes corretamente`() {
        val usuarioId = "device-uuid-1"
        whenever(servicePlano.planoDe(usuarioId)).thenReturn(freemiumPlan)
        whenever(repositoryConsumoAnalise.findByUsuarioIdAndPeriodo(usuarioId, "TOTAL"))
            .thenReturn(Optional.of(ConsumoAnaliseModel(usuarioId = usuarioId, periodo = "TOTAL", quantidade = 1)))

        val uso = serviceLimiteAnalise.consultarUso(usuarioId)

        assertEquals("freemium", uso.planoCodigo)
        assertEquals(2, uso.limite)
        assertEquals(1, uso.usadas)
        assertEquals(1, uso.restantes)
    }

    @Test
    fun `consultarUso retorna limites nulos para plano pro`() {
        val usuarioId = "device-uuid-pro"
        whenever(servicePlano.planoDe(usuarioId)).thenReturn(proPlan)

        val uso = serviceLimiteAnalise.consultarUso(usuarioId)

        assertEquals("pro", uso.planoCodigo)
        assertNull(uso.limite)
        assertEquals(0, uso.usadas)
        assertNull(uso.restantes)
    }

    @Test
    fun `teste de concorrencia com 1 uso restante garante apenas 1 sucesso`() {
        val usuarioId = "device-concurrent"
        whenever(servicePlano.planoDe(usuarioId)).thenReturn(freemiumPlan)

        val count = AtomicInteger(0)
        whenever(mongoTemplate.updateFirst(any<Query>(), any<UpdateDefinition>(), eq(ConsumoAnaliseModel::class.java)))
            .thenAnswer {
                if (count.getAndIncrement() == 0) {
                    UpdateResult.acknowledged(1, 1L, null)
                } else {
                    UpdateResult.acknowledged(0, 0L, null)
                }
            }

        val executor = Executors.newFixedThreadPool(2)
        val sucessos = AtomicInteger(0)
        val falhas = AtomicInteger(0)

        val futures = (0..1).map {
            executor.submit {
                try {
                    serviceLimiteAnalise.consumir(usuarioId)
                    sucessos.incrementAndGet()
                } catch (_: LimiteAnalisesAtingidoException) {
                    falhas.incrementAndGet()
                }
            }
        }

        futures.forEach { it.get() }
        executor.shutdown()
        executor.awaitTermination(5, TimeUnit.SECONDS)

        assertEquals(1, sucessos.get())
        assertEquals(1, falhas.get())
    }
}
