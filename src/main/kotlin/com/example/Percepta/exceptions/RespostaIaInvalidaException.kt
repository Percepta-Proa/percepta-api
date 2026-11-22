package com.example.Percepta.exceptions

import com.example.Percepta.genericExceptions.FalhaAnaliseIaException

class RespostaIaInvalidaException(
    message: String = "A resposta da IA é inválida",
    cause: Throwable? = null
) : FalhaAnaliseIaException(message, cause)
