package com.example.Percepta.genericExceptions

open class RecursoJaExisteException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)