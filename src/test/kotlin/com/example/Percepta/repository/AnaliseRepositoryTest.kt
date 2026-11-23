package com.example.Percepta.repository

import com.example.Percepta.analise.repository.RepositoryMongoAnalise
import com.example.Percepta.model.*
import java.util.Optional
import kotlin.reflect.full.declaredMemberProperties
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFalse
import kotlin.test.assertNotNull
import kotlin.test.assertNull
import kotlin.test.assertTrue
import org.mockito.kotlin.any
import org.mockito.kotlin.mock
import org.mockito.kotlin.whenever
import org.springframework.data.mongodb.core.mapping.Document

/**
 * Teste do MODEL da análise.
 *
 * ATENÇÃO: este teste NÃO conecta ao MongoDB. Não usa Spring, @DataMongoTest
 * nem @SpringBootTest. O repository é um mock (Mockito), então só validamos o
 * model e o contrato "salvar e buscar por id". A persistência real no Mongo
 * fica para um teste de integração separado.
 */
class AnaliseRepositoryTest {

    private val repository = mock<RepositoryMongoAnalise>()
    private val objetivo = ObjetivoModel(nome = "Objetivo", codigo = "objetivo")
    private val contexto = ModelContexto(nome = "Contexto", codigo = "contexto")

    private fun resultadoCompleto() = Resultado(
        resumo = "Pessoa aparenta confiança",
        notaGeral = 8,
        roupa = Roupa("social", NivelInvestimento.ALTO, 9),
        postura = Postura(Coluna.ERETA, Ombros.ALINHADOS, Cabeca.ALINHADA, Bracos.ABERTOS, 7),
        recomendacoes = Recomendacoes(
            roupa = listOf(RecomendacaoRoupa("Blazer", "Combina com o contexto")),
            postura = listOf("Manter ombros relaxados")
        ),
        pistas = PistasObservadas(
            roupa = listOf("Camisa passada"),
            postura = listOf("Coluna alinhada")
        )
    )

    private fun resultadoComNotasNulas() = Resultado(
        roupa = Roupa(nivelInvestimento = NivelInvestimento.NAO_OBSERVAVEL),
        postura = Postura(
            Coluna.NAO_OBSERVAVEL, Ombros.NAO_OBSERVAVEL,
            Cabeca.NAO_OBSERVAVEL, Bracos.NAO_OBSERVAVEL
        )
    )

    @Test
    fun `salva e busca analise por id`() {
        val analise = ModelAnalise(
            id = "123e4567-e89b-12d3-a456-426614174000",
            objetivo = objetivo,
            contexto = contexto,
            estadoPrincipal = EstadoPrincipal.CONFIANTE,
            resultado = resultadoCompleto(),
            ilustracao = "ilustracao",
            idUsuario = "user-1",
            analiseOrigemId = "analise-1",
        )
        whenever(repository.save(any<ModelAnalise>())).thenReturn(analise)
        whenever(repository.findById(analise.id)).thenReturn(Optional.of(analise))

        val salva = repository.save(analise)
        val encontrada = assertNotNull(repository.findById(assertNotNull(salva.id)).orElse(null))

        assertEquals(EstadoPrincipal.CONFIANTE, encontrada.estadoPrincipal)
        assertEquals(resultadoCompleto(), encontrada.resultado)
    }

    @Test
    fun `analise com notas null mantem null`() {
        val analise = ModelAnalise(
            id = "123e4567-e89b-12d3-a456-426614174001",
            objetivo = objetivo,
            contexto = contexto,
            estadoPrincipal = EstadoPrincipal.OUTRO,
            resultado = resultadoComNotasNulas(),
            ilustracao = "ilustracao",
            idUsuario = "user-1",
            analiseOrigemId = "analise-1",
        )
        whenever(repository.findById(analise.id)).thenReturn(Optional.of(analise))

        val encontrada = assertNotNull(repository.findById(analise.id).orElse(null))

        assertNull(assertNotNull(encontrada.resultado).notaGeral)
        assertNull(assertNotNull(encontrada.resultado).roupa.nota)
        assertNull(assertNotNull(encontrada.resultado).postura.nota)
        assertEquals(EstadoPrincipal.OUTRO, encontrada.estadoPrincipal)
    }

    @Test
    fun `campos opcionais tem valores padrao seguros`() {
        val resultado = Resultado()

        assertNull(resultado.resumo)
        assertNull(resultado.notaGeral)
        assertNull(resultado.roupa.estilo)
        assertNull(resultado.postura.coluna)
        assertTrue(resultado.recomendacoes.roupa.isEmpty())
        assertTrue(resultado.recomendacoes.postura.isEmpty())
        assertTrue(resultado.pistas.roupa.isEmpty())
        assertTrue(resultado.pistas.postura.isEmpty())
    }

    @Test
    fun `enums possuem OUTRO e NAO_OBSERVAVEL`() {
        assertTrue(EstadoPrincipal.OUTRO in EstadoPrincipal.entries)
        assertTrue(Coluna.OUTRO in Coluna.entries && Coluna.NAO_OBSERVAVEL in Coluna.entries)
        assertTrue(Ombros.OUTRO in Ombros.entries && Ombros.NAO_OBSERVAVEL in Ombros.entries)
        assertTrue(Cabeca.OUTRO in Cabeca.entries && Cabeca.NAO_OBSERVAVEL in Cabeca.entries)
        assertTrue(Bracos.OUTRO in Bracos.entries && Bracos.NAO_OBSERVAVEL in Bracos.entries)
        assertTrue(NivelInvestimento.NAO_OBSERVAVEL in NivelInvestimento.entries)
    }

    @Test
    fun `analise e salva na colecao analises`() {
        val document = ModelAnalise::class.java.getAnnotation(Document::class.java)

        assertNotNull(document)
        assertEquals("analises", document.value.ifEmpty { document.collection })
    }

    @Test
    fun `resultado nao tem id nem estadoPrincipal`() {
        val campos = Resultado::class.declaredMemberProperties.map { it.name }

        assertFalse("id" in campos)
        assertFalse("estadoPrincipal" in campos)
    }

    @Test
    fun `nenhum model guarda foto base64 ou bytes`() {
        val models = listOf(
            ModelAnalise::class, Resultado::class, Roupa::class, Postura::class,
            Recomendacoes::class, RecomendacaoRoupa::class, PistasObservadas::class
        )
        val nomesProibidos = listOf("foto", "imagem", "image", "base64", "bytes")

        models.forEach { model ->
            model.declaredMemberProperties.forEach { prop ->
                val nome = prop.name.lowercase()
                assertTrue(
                    nomesProibidos.none { nome.contains(it) },
                    "${model.simpleName}.${prop.name} parece guardar imagem"
                )
                assertFalse(
                    prop.returnType.toString().contains("ByteArray"),
                    "${model.simpleName}.${prop.name} não pode ser ByteArray"
                )
            }
        }
    }
}