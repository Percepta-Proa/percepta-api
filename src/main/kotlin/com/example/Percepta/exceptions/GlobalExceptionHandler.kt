package com.example.Percepta.genericExceptions

import com.example.Percepta.ia.exception.IaLimiteExcedidoException
import org.slf4j.LoggerFactory
import org.springframework.dao.DataAccessException
import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.ErrorResponse
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice
class GlobalExceptionHandler {

    private val log = LoggerFactory.getLogger(javaClass)

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(
        IllegalArgumentException::class,
        HttpMessageNotReadableException::class,
        MethodArgumentNotValidException::class,
        MissingServletRequestParameterException::class,
        MissingServletRequestPartException::class
    )
    fun handleArgumentoInvalido(exception: Exception): ApiError {
        log.warn("Argumento inválido", exception)
        val errors = if (exception is MethodArgumentNotValidException) {
            exception.bindingResult.fieldErrors.map { it.defaultMessage ?: "Valor inválido" }
        } else {
            emptyList()
        }
        val message = when (exception) {
            is MethodArgumentNotValidException -> "Falha na validação"
            is HttpMessageNotReadableException -> "Corpo da requisição inválido"
            is MissingServletRequestParameterException -> "Parâmetro obrigatório ausente: ${exception.parameterName}"
            is MissingServletRequestPartException -> "Parte obrigatória ausente: ${exception.requestPartName}"
            else -> exception.message ?: "Dados inválidos"
        }
        return ApiError(message = message, errors = errors)
    }

    @ResponseStatus(HttpStatus.TOO_MANY_REQUESTS)
    @ExceptionHandler(IaLimiteExcedidoException::class)
    fun handleIaLimiteExcedido(exception: IaLimiteExcedidoException): ApiError {
        log.warn("Limite de uso da IA excedido", exception)
        return ApiError(message = exception.message ?: "Tente novamente em alguns instantes")
    }

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(RecursoJaExisteException::class)
    fun handleJaExiste(exception: RecursoJaExisteException): ApiError {
        log.warn("Recurso já existe", exception)
        return ApiError(message = exception.message ?: "Recurso já existe")
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(RecursoNaoEncontradoException::class)
    fun handleNaoEncontrado(exception: RecursoNaoEncontradoException): ApiError {
        log.warn("Recurso não encontrado", exception)
        return ApiError(message = exception.message ?: "Recurso não encontrado")
    }

    @ResponseStatus(HttpStatus.CONTENT_TOO_LARGE)
    @ExceptionHandler(FotoMuitoGrandeException::class, MaxUploadSizeExceededException::class)
    fun handleFotoMuitoGrande(exception: Exception): ApiError {
        log.warn("Foto muito grande", exception)
        return ApiError(message = exception.message ?: "A foto excede o limite permitido")
    }

    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ExceptionHandler(
        TipoFotoNaoSuportadoException::class,
        HttpMediaTypeNotSupportedException::class
    )
    fun handleTipoFotoNaoSuportado(exception: Exception): ApiError {
        log.warn("Tipo de foto não suportado", exception)
        return ApiError(message = exception.message ?: "Tipo de foto não aceito")
    }

    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    @ExceptionHandler(FalhaAnaliseIaException::class)
    fun handleFalhaAnaliseIa(exception: FalhaAnaliseIaException): ApiError {
        log.error("Falha na análise da IA", exception)
        return ApiError(message = exception.message ?: "A IA não conseguiu processar a análise")
    }

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(IaIndisponivelException::class)
    fun handleIaIndisponivel(exception: IaIndisponivelException): ApiError {
        log.warn("IA indisponível", exception)
        return ApiError(message = exception.message ?: "A IA está indisponível no momento")
    }

    @ResponseStatus(HttpStatus.UNPROCESSABLE_CONTENT)
    @ExceptionHandler(FotoInutilizavelException::class)
    fun handleFotoInutilizavel(
        exception: FotoInutilizavelException
    ): ApiError {
        log.warn("Foto inutilizável", exception)
        return ApiError(
            message = exception.message ?: "Foto inutilizável"
        )
    }

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(DataAccessException::class)
    fun handleBanco(exception: DataAccessException): ApiError {
        log.error("Erro no banco de dados", exception)
        return ApiError(message = "Banco de dados indisponível no momento")
    }

    @ExceptionHandler(Exception::class)
    fun handleInesperado(exception: Exception): ResponseEntity<ApiError> {
        if (exception is ErrorResponse) {
            return ResponseEntity.status(exception.statusCode)
                .headers(exception.headers)
                .body(ApiError(message = exception.body.detail ?: "Requisição inválida"))
        }

        log.error("Erro inesperado", exception)
        return ResponseEntity.status(HttpStatus.INTERNAL_SERVER_ERROR)
            .body(ApiError(message = "Erro interno. Tente novamente mais tarde"))
    }
}