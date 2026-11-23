package com.example.Percepta.ia.exception

class IaLimiteExcedidoException(
    message: String = "A IA está com muitas requisições no momento. Tente novamente em instantes",
    erro: Throwable? = null
) :
    RuntimeException(message, erro)
