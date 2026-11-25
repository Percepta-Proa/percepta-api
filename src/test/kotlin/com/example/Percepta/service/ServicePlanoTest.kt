package com.example.Percepta.service

import com.example.Percepta.model.PeriodoLimite
import com.example.Percepta.model.PlanoModel
import com.example.Percepta.repository.RepositoryPlanoMongo
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import java.util.Optional

class ServicePlanoTest {

    private val repositoryPlano = mock<RepositoryPlanoMongo>()
    private val servicePlano: ServicePlano = ServicePlanoImplementation(repositoryPlano)

    @Test
    fun `listarAtivos retorna todos os planos ativos ordenados`() {
        val freemium = PlanoModel(codigo = "freemium", nome = "Freemium", descricao = "Desc", limiteAnalises = 2, periodoLimite = PeriodoLimite.TOTAL, ordem = 1)
        val pro = PlanoModel(codigo = "pro", nome = "Pro", descricao = "Desc", limiteAnalises = null, periodoLimite = null, ordem = 2)
        val ultimate = PlanoModel(codigo = "ultimate", nome = "Ultimate", descricao = "Desc", limiteAnalises = null, periodoLimite = null, ordem = 3)

        whenever(repositoryPlano.findByAtivoTrueOrderByOrdemAsc()).thenReturn(listOf(freemium, pro, ultimate))

        val result = servicePlano.listarAtivos()

        assertEquals(3, result.size)
        assertEquals("freemium", result[0].codigo)
        assertEquals("pro", result[1].codigo)
        assertEquals("ultimate", result[2].codigo)
    }

    @Test
    fun `planoDe retorna plano freemium para usuario anonimo`() {
        val freemium = PlanoModel(codigo = "freemium", nome = "Freemium", descricao = "Desc", limiteAnalises = 2, periodoLimite = PeriodoLimite.TOTAL, ordem = 1)

        whenever(repositoryPlano.findByCodigo("freemium")).thenReturn(Optional.of(freemium))

        val plano = servicePlano.planoDe("device-123")

        assertEquals("freemium", plano.codigo)
        assertEquals(2, plano.limiteAnalises)
    }
}
