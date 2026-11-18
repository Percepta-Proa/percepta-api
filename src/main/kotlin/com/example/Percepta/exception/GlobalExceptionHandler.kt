package com.example.Percepta.exception

import org.springframework.http.HttpStatus
import org.springframework.http.ResponseEntity
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.HttpMediaTypeNotSupportedException
import org.springframework.web.bind.MissingServletRequestParameterException
import org.springframework.web.multipart.support.MissingServletRequestPartException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(
        IllegalArgumentException::class,
        HttpMessageNotReadableException::class,
        MethodArgumentNotValidException::class,
        MissingServletRequestParameterException::class,
        MissingServletRequestPartException::class
    )
    fun handleArgumentoInvalido(exception: Exception): ApiError {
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

    @ResponseStatus(HttpStatus.CONFLICT)
    @ExceptionHandler(RecursoJaExisteException::class)
    fun handleJaExiste(exception: RecursoJaExisteException): ApiError {
        return ApiError(message = exception.message ?: "Recurso já existe")
    }

    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(RecursoNaoEncontradoException::class)
    fun handleNaoEncontrado(exception: RecursoNaoEncontradoException): ApiError {
        return ApiError(message = exception.message ?: "Recurso não encontrado")
    }

    @ResponseStatus(HttpStatus.PAYLOAD_TOO_LARGE)
    @ExceptionHandler(FotoMuitoGrandeException::class, MaxUploadSizeExceededException::class)
    fun handleFotoMuitoGrande(exception: Exception): ApiError {
        return ApiError(message = exception.message ?: "A foto excede o limite permitido")
    }

    @ResponseStatus(HttpStatus.UNSUPPORTED_MEDIA_TYPE)
    @ExceptionHandler(
        TipoFotoNaoSuportadoException::class,
        HttpMediaTypeNotSupportedException::class
    )
    fun handleTipoFotoNaoSuportado(exception: Exception): ApiError {
        return ApiError(message = exception.message ?: "Tipo de foto não aceito")
    }

    @ResponseStatus(HttpStatus.BAD_GATEWAY)
    @ExceptionHandler(FalhaAnaliseIaException::class)
    fun handleFalhaAnaliseIa(exception: FalhaAnaliseIaException): ApiError {
        return ApiError(message = exception.message ?: "A IA não conseguiu processar a análise")
    }

    @ResponseStatus(HttpStatus.SERVICE_UNAVAILABLE)
    @ExceptionHandler(IaIndisponivelException::class)
    fun handleIaIndisponivel(exception: IaIndisponivelException): ApiError {
        return ApiError(message = exception.message ?: "A IA está indisponível no momento")
    }

    @ResponseStatus(HttpStatus.UNPROCESSABLE_ENTITY)
    @ExceptionHandler(FotoInutilizavelException::class)
    fun handleFotoInutilizavel(
        exception: FotoInutilizavelException
    ): ApiError {
        return ApiError(
            message = exception.message ?: "Foto inutilizável"
        )
    }
}