package com.example.Percepta.exception

open class FalhaAnaliseIaException(
    message: String = "A IA não conseguiu processar a análise",
    cause: Throwable? = null
) : RuntimeException(message, cause)
