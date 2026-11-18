package com.example.Percepta.exception

class RespostaIaInvalidaException(
    message: String = "A resposta da IA é inválida",
    cause: Throwable? = null
) : FalhaAnaliseIaException(message, cause)
