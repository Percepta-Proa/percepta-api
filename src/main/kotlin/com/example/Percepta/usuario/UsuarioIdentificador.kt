package com.example.Percepta.usuario

import com.example.Percepta.genericExceptions.IdentificadorUsuarioInvalidoException
import org.springframework.stereotype.Component
import java.util.UUID

interface UsuarioIdentificador {
    fun meIdOuThrow(deviceIdHeader: String?): String
}

@Component
class DispositivoUsuarioIdentificador : UsuarioIdentificador {
    override fun meIdOuThrow(deviceIdHeader: String?): String {
        if (deviceIdHeader.isNullOrBlank()) {
            throw IdentificadorUsuarioInvalidoException("Identificador do dispositivo ausente ou inválido.")
        }
        return try {
            val uuid = UUID.fromString(deviceIdHeader.trim())
            uuid.toString()
        } catch (e: IllegalArgumentException) {
            throw IdentificadorUsuarioInvalidoException("Identificador do dispositivo ausente ou inválido.")
        }
    }
}
