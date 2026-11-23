package com.example.Percepta.genericExceptions

class TipoFotoNaoSuportadoException(
    message: String = "Tipo de foto não aceito. Envie JPEG, PNG ou WebP",
    cause: Throwable? = null
) : RuntimeException(message, cause)
