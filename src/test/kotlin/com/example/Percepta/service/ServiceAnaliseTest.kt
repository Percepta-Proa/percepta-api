package com.example.Percepta.service

import com.example.Percepta.analise.repository.RepositoryMongoAnalise
import com.example.Percepta.genericExceptions.LimitePlanoExcedidoException
import com.example.Percepta.genericExceptions.TipoFotoNaoSuportadoException
import com.example.Percepta.ia.dto.AjustesSugeridos
import com.example.Percepta.ia.dto.AlternativaInvestimento
import com.example.Percepta.ia.dto.EstadoPrincipal
import com.example.Percepta.ia.dto.Investimento
import com.example.Percepta.ia.dto.NotasPostura
import com.example.Percepta.ia.dto.NotasRoupa
import com.example.Percepta.ia.dto.Observacoes
import com.example.Percepta.ia.dto.RespostaIa
import com.example.Percepta.ia.dto.SituacaoDimensao
import com.example.Percepta.ia.dto.SituacaoObjetivo
import com.example.Percepta.model.ModelAnalise
import com.example.Percepta.model.ModelContexto
import com.example.Percepta.model.ModelUsuario
import com.example.Percepta.model.ObjetivoModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.repository.RepositoryObjetivoMongo
import com.example.Percepta.repository.RepositoryUsuarioMongo
import com.example.Percepta.service.ClienteIa
import com.example.Percepta.service.ServiceAnalise
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.argumentCaptor
import org.mockito.kotlin.eq
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.mock.web.MockMultipartFile
import java.util.Optional

class ServiceAnaliseTest {
    private val repositoryAnalise = org.mockito.kotlin.mock<RepositoryMongoAnalise>()
    private val repositoryObjetivo = org.mockito.kotlin.mock<RepositoryObjetivoMongo>()
    private val repositoryContexto = org.mockito.kotlin.mock<RepositoryContextoMongo>()
    private val repositoryUsuario = org.mockito.kotlin.mock<RepositoryUsuarioMongo>()
    private val clienteIa = org.mockito.kotlin.mock<ClienteIa>()
    private val service = ServiceAnalise(
        repositoryAnalise,
        repositoryObjetivo,
        repositoryContexto,
        repositoryUsuario,
        clienteIa
    )
    private val objetivo = ObjetivoModel(id = "objetivo-1", nome = "Confiança", codigo = "confianca")
    private val contexto = ModelContexto(id = "contexto-1", nome = "Entrevista", codigo = "entrevista")

    private fun respostaIa() = RespostaIa(
        fotoUtilizavel = true,
        motivoSeNao = null,
        compatibilidadeContextoAlvo = 72,
        roupa = NotasRoupa(78, 64, 85, 70),
        postura = NotasPostura(55, 60, null),
        observacoes = Observacoes(listOf("Camiseta lisa."), listOf("Ombros alinhados.")),
        interpretacaoContextual = "Interpretação.",
        pontosFortes = listOf("Cores harmônicas."),
        ajustesSugeridos = AjustesSugeridos(listOf("Feche a jaqueta."), listOf("Abra o peito.")),
        investimento = Investimento(
            semCusto = AlternativaInvestimento("Use o que já tem.", "alta"),
            baixoCusto = AlternativaInvestimento("Um cinto simples.", "media")
        )
    )

    @Test
    fun `analisa e persiste somente o que a ia devolveu`() {
        val foto = MockMultipartFile("foto", "foto.jpg", "image/jpeg", byteArrayOf(1, 2, 3))
        val resultadoIa = respostaIa()
        val usuario =
            ModelUsuario(id = "user-1", email = "test@example.com", nome = "Test", idade = 25, plano = "PREMIUM")
        whenever(repositoryUsuario.findByIdAndAtivoTrue("user-1")).thenReturn(Optional.of(usuario))
        whenever(repositoryObjetivo.findById(objetivo.id)).thenReturn(Optional.of(objetivo))
        whenever(repositoryContexto.findById(contexto.id)).thenReturn(Optional.of(contexto))
        whenever(clienteIa.analisar(any())).thenReturn(resultadoIa)
        whenever(repositoryAnalise.save(any<ModelAnalise>())).thenAnswer { invocation ->
            invocation.getArgument(0)
        }

        val resposta = service.criar("user-1", objetivo.id, contexto.id, foto)

        val salvo = argumentCaptor<ModelAnalise>()
        verify(repositoryAnalise).save(salvo.capture())
        assertEquals(resultadoIa, salvo.firstValue.respostaIa)

        assertEquals(objetivo.id, resposta.objetivoId)
        assertEquals(contexto.id, resposta.contextoId)
        assertEquals(true, resposta.fotoUtilizavel)
        assertEquals(resultadoIa.roupa, resposta.roupa)
        assertEquals(EstadoPrincipal.CRIATIVIDADE, resposta.estadoPrincipal)
        assertEquals(
            SituacaoObjetivo(SituacaoDimensao.PERTO, SituacaoDimensao.A_CAMINHO),
            resposta.situacaoObjetivo
        )
        assertEquals(67, resposta.metricas?.confianca)
        assertEquals(62, resposta.metricas?.profissionalismo)
        assertEquals(85, resposta.metricas?.criatividade)
        assertEquals(70, resposta.metricas?.versatilidade)
        assertEquals(resultadoIa.investimento?.semCusto, resposta.investimento?.semCusto)
        assertEquals(resultadoIa.investimento?.baixoCusto, resposta.investimento?.baixoCusto)
    }

    @Test
    fun `listar deriva estado e situacao de analises antigas sem valores guardados`() {
        val antiga = ModelAnalise(
            idUsuario = "user-1",
            objetivo = objetivo,
            contexto = contexto,
            respostaIa = RespostaIa(
                fotoUtilizavel = true,
                roupa = NotasRoupa(60, 60, 20, 50),
                postura = NotasPostura(60, 60, null)
            )
        )
        whenever(repositoryAnalise.findByAtivoTrue()).thenReturn(listOf(antiga))

        val resposta = service.listar().single()

        assertEquals(EstadoPrincipal.CONFIANCA, resposta.estadoPrincipal)
        assertEquals(
            SituacaoObjetivo(SituacaoDimensao.A_CAMINHO, SituacaoDimensao.A_CAMINHO),
            resposta.situacaoObjetivo
        )
        assertEquals(60, resposta.metricas?.confianca)
    }

    @Test
    fun `listar devolve outro sem metricas para foto inutilizavel`() {
        val inutilizavel = ModelAnalise(
            idUsuario = "user-1",
            objetivo = objetivo,
            contexto = contexto,
            respostaIa = RespostaIa(fotoUtilizavel = false, motivoSeNao = "Foto escura.")
        )
        whenever(repositoryAnalise.findByAtivoTrue()).thenReturn(listOf(inutilizavel))

        val resposta = service.listar().single()

        assertEquals(EstadoPrincipal.OUTRO, resposta.estadoPrincipal)
        assertNull(resposta.situacaoObjetivo)
        assertNull(resposta.metricas)
        assertNull(resposta.investimento)
    }

    @Test
    fun `recusa tipo de foto nao suportado`() {
        val foto = MockMultipartFile("foto", "foto.gif", "image/gif", byteArrayOf(1))

        assertThrows(TipoFotoNaoSuportadoException::class.java) {
            service.criar("user-1", "objetivo-1", "contexto-1", foto)
        }
    }

    @Test
    fun `recusa criacao se limite mensal do plano for excedido`() {
        val foto = MockMultipartFile("foto", "foto.jpg", "image/jpeg", byteArrayOf(1, 2, 3))
        val usuarioFree =
            ModelUsuario(id = "user-1", email = "test@example.com", nome = "Test", idade = 25, plano = "FREE")
        whenever(repositoryUsuario.findByIdAndAtivoTrue("user-1")).thenReturn(Optional.of(usuarioFree))
        whenever(
            repositoryAnalise.countByIdUsuarioAndAtivoTrueAndCriadaEmGreaterThanEqualAndCriadaEmLessThan(
                eq("user-1"),
                any(),
                any()
            )
        ).thenReturn(3L)

        assertThrows(LimitePlanoExcedidoException::class.java) {
            service.criar("user-1", objetivo.id, contexto.id, foto)
        }
    }
}