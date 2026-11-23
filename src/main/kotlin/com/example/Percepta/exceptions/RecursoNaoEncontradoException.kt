package com.example.Percepta.genericExceptions

open class RecursoNaoEncontradoException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)