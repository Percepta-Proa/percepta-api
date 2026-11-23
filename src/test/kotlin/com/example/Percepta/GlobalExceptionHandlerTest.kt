package com.example.Percepta

import com.example.Percepta.genericExceptions.FalhaAnaliseIaException
import com.example.Percepta.genericExceptions.FotoMuitoGrandeException
import com.example.Percepta.genericExceptions.GlobalExceptionHandler
import com.example.Percepta.genericExceptions.IaIndisponivelException
import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException
import com.example.Percepta.ia.exception.IaLimiteExcedidoException
import com.example.Percepta.genericExceptions.TipoFotoNaoSuportadoException
import org.junit.jupiter.api.Test
import org.springframework.dao.DataAccessResourceFailureException
import org.springframework.http.HttpStatus
import org.springframework.test.web.servlet.MockMvc
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get
import org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath
import org.springframework.test.web.servlet.result.MockMvcResultMatchers.status
import org.springframework.test.web.servlet.setup.MockMvcBuilders
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RestController

class GlobalExceptionHandlerTest {
    private val mockMvc: MockMvc = MockMvcBuilders
        .standaloneSetup(HandlerErrorTestController())
        .setControllerAdvice(GlobalExceptionHandler())
        .build()

    @Test
    fun `mapeia os erros previstos para seus status HTTP e formato ApiError`() {
        assertError("/400", HttpStatus.BAD_REQUEST, "Dados inválidos")
        assertError("/404", HttpStatus.NOT_FOUND, "Recurso não encontrado")
        assertError("/413", HttpStatus.PAYLOAD_TOO_LARGE, "A foto excede o limite de 5 MB")
        assertError("/415", HttpStatus.UNSUPPORTED_MEDIA_TYPE, "Tipo de foto não aceito. Envie JPEG, PNG ou WebP")
        assertError("/502", HttpStatus.BAD_GATEWAY, "A IA não conseguiu processar a análise")
        assertError("/503", HttpStatus.SERVICE_UNAVAILABLE, "A IA está indisponível no momento")
    }

    @Test
    fun `limite de uso da ia retorna 429`() {
        assertError(
            "/429",
            HttpStatus.TOO_MANY_REQUESTS,
            "A IA está com muitas requisições no momento. Tente novamente em instantes"
        )
    }

    @Test
    fun `falha do banco retorna 503 sem expor detalhes internos`() {
        assertError("/banco", HttpStatus.SERVICE_UNAVAILABLE, "Banco de dados indisponível no momento")
    }

    @Test
    fun `erro inesperado retorna 500 sem expor a mensagem original`() {
        assertError("/500", HttpStatus.INTERNAL_SERVER_ERROR, "Erro interno. Tente novamente mais tarde")
    }

    @Test
    fun `erros do proprio spring mantem o status original`() {
        mockMvc.perform(post("/400"))
            .andExpect(status().`is`(HttpStatus.METHOD_NOT_ALLOWED.value()))
            .andExpect(jsonPath("$.status").value("error"))
    }

    private fun assertError(path: String, httpStatus: HttpStatus, message: String) {
        mockMvc.perform(get(path))
            .andExpect(status().`is`(httpStatus.value()))
            .andExpect(jsonPath("$.status").value("error"))
            .andExpect(jsonPath("$.message").value(message))
            .andExpect(jsonPath("$.errors").isArray)
    }
}

@RestController
private class HandlerErrorTestController {
    @GetMapping("/400")
    fun badRequest(): Nothing = throw IllegalArgumentException("Dados inválidos")

    @GetMapping("/404")
    fun notFound(): Nothing = throw RecursoNaoEncontradoException("Recurso não encontrado")

    @GetMapping("/413")
    fun tooLarge(): Nothing = throw FotoMuitoGrandeException()

    @GetMapping("/415")
    fun unsupportedMediaType(): Nothing = throw TipoFotoNaoSuportadoException()

    @GetMapping("/502")
    fun badGateway(): Nothing = throw FalhaAnaliseIaException()

    @GetMapping("/503")
    fun unavailable(): Nothing = throw IaIndisponivelException()

    @GetMapping("/429")
    fun tooManyRequests(): Nothing = throw IaLimiteExcedidoException()

    @GetMapping("/banco")
    fun banco(): Nothing = throw DataAccessResourceFailureException("mongodb://usuario:senha@host-interno")

    @GetMapping("/500")
    fun inesperado(): Nothing = throw IllegalStateException("detalhe interno")
}