package com.example.Percepta.genericExceptions

class IaIndisponivelException(
    message: String = "A IA está indisponível no momento",
    erro: Throwable? = null
) :
    RuntimeException(message, erro)
