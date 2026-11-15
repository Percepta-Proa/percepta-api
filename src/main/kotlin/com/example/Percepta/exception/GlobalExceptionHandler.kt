package com.example.Percepta.exception

import org.springframework.http.HttpStatus
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.http.converter.HttpMessageNotReadableException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice
import org.springframework.web.multipart.MaxUploadSizeExceededException

@RestControllerAdvice
class GlobalExceptionHandler {

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(IllegalArgumentException::class)
    fun handleArgumentoInvalido(exception: IllegalArgumentException): ApiError {
        return ApiError(message = exception.message ?: "Dados inválidos")
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(HttpMessageNotReadableException::class)
    fun handleJsonInvalido(exception: HttpMessageNotReadableException): ApiError {
        return ApiError(message = "Corpo da requisição inválido")
    }

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(exception: MethodArgumentNotValidException): ApiError {
        val errors = exception.bindingResult.fieldErrors.map { it.defaultMessage ?: "Valor inválido" }
        return ApiError(message = "Falha na validação", errors = errors)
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
    @ExceptionHandler(TipoFotoNaoSuportadoException::class)
    fun handleTipoFotoNaoSuportado(exception: TipoFotoNaoSuportadoException): ApiError {
        return ApiError(message = exception.message ?: "Tipo de foto não aceito")
    }
}