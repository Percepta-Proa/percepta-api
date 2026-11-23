package com.example.Percepta.genericExceptions

class FotoMuitoGrandeException(
    message: String = "A foto excede o limite de 5 MB",
    cause: Throwable? = null
) : RuntimeException(message, cause)
