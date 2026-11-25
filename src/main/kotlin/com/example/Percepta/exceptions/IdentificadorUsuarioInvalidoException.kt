package com.example.Percepta.genericExceptions

class IdentificadorUsuarioInvalidoException(
    message: String = "Identificador do dispositivo ausente ou inválido."
) : RuntimeException(message)
