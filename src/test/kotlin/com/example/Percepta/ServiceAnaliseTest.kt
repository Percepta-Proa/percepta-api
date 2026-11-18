package com.example.Percepta

import com.example.Percepta.analise.repository.RepositoryAnaliseMongo
import com.example.Percepta.dto.EstadoPrincipal as EstadoPrincipalDto
import com.example.Percepta.dto.NotasPostura
import com.example.Percepta.dto.NotasRoupa
import com.example.Percepta.dto.RespostaIa
import com.example.Percepta.dto.SituacaoObjetivo
import com.example.Percepta.exception.TipoFotoNaoSuportadoException
import com.example.Percepta.model.ContextoModel
import com.example.Percepta.model.ObjetivoModel
import com.example.Percepta.repository.RepositoryContextoMongo
import com.example.Percepta.repository.RepositoryObjetivoMongo
import com.example.Percepta.service.ClienteIa
import com.example.Percepta.service.RespostaIaParser
import com.example.Percepta.service.ServiceAnalise
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertThrows
import org.junit.jupiter.api.Test
import org.mockito.kotlin.any
import org.mockito.kotlin.verify
import org.mockito.kotlin.whenever
import org.springframework.mock.web.MockMultipartFile
import tools.jackson.databind.json.JsonMapper
import tools.jackson.module.kotlin.KotlinModule
import java.util.Optional

class ServiceAnaliseTest {
    private val repositoryAnalise = org.mockito.kotlin.mock<RepositoryAnaliseMongo>()
    private val repositoryObjetivo = org.mockito.kotlin.mock<RepositoryObjetivoMongo>()
    private val repositoryContexto = org.mockito.kotlin.mock<RepositoryContextoMongo>()
    private val clienteIa = org.mockito.kotlin.mock<ClienteIa>()
    private val objectMapper = JsonMapper.builder()
        .addModule(KotlinModule.Builder().build())
        .build()
    private val service = ServiceAnalise(
        repositoryAnalise,
        repositoryObjetivo,
        repositoryContexto,
        clienteIa,
        RespostaIaParser(objectMapper)
    )
    private val objetivo = ObjetivoModel(id = "objetivo-1", nome = "Trabalho", codigo = "trabalho")
    private val contexto = ContextoModel(id = "contexto-1", nome = "Entrevista", codigo = "entrevista")

    @Test
    fun `analisa e persiste o resultado sem guardar foto`() {
        val fotoBytes = byteArrayOf(1, 2, 3)
        val foto = MockMultipartFile("foto", "foto.jpg", "image/jpeg", fotoBytes)
        val resultadoIa = RespostaIa(
            fotoUtilizavel = true,
            motivoSeNao = null,
            roupa = NotasRoupa(78, 64, 85, 70),
            postura = NotasPostura(55, 60, null),
            compatibilidade = 72,
            feedback = "Feedback",
            estadoPrincipal = EstadoPrincipalDto.CONFIANCA,
            situacaoObjetivo = SituacaoObjetivo(null, null)
        )
        whenever(repositoryObjetivo.findById(objetivo.id)).thenReturn(Optional.of(objetivo))
        whenever(repositoryContexto.findById(contexto.id)).thenReturn(Optional.of(contexto))
        whenever(clienteIa.analisar(fotoBytes, "image/jpeg", contexto.nome, objetivo.nome))
            .thenReturn(objectMapper.writeValueAsString(resultadoIa))
        whenever(repositoryAnalise.save(any())).thenAnswer { invocation ->
            invocation.getArgument(0)
        }

        val resposta = service.criar(objetivo.id, contexto.id, foto)

        assertEquals(objetivo.id, resposta.objetivoId)
        assertEquals(contexto.id, resposta.contextoId)
        assertEquals(resultadoIa.fotoUtilizavel, resposta.fotoUtilizavel)
        assertEquals(resultadoIa.roupa, resposta.roupa)
        assertEquals(resultadoIa.estadoPrincipal, resposta.estadoPrincipal)
        verify(clienteIa).analisar(fotoBytes, "image/jpeg", contexto.nome, objetivo.nome)
    }

    @Test
    fun `recusa tipo de foto nao suportado`() {
        val foto = MockMultipartFile("foto", "foto.gif", "image/gif", byteArrayOf(1))

        assertThrows(TipoFotoNaoSuportadoException::class.java) {
            service.criar("objetivo-1", "contexto-1", foto)
        }
    }
}
