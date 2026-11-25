package com.example.Percepta.genericExceptions

class LimiteAnalisesAtingidoException(
    message: String = "Você usou suas 2 análises gratuitas. Conheça nossos planos."
) : RuntimeException(message)
