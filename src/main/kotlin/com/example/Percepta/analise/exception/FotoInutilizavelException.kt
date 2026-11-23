package com.example.Percepta.genericExceptions


class FotoInutilizavelException(
    message: String,
    cause: Throwable? = null
) : RuntimeException(message, cause)