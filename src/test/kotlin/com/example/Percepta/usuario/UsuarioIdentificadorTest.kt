package com.example.Percepta.usuario

import com.example.Percepta.genericExceptions.IdentificadorUsuarioInvalidoException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

class UsuarioIdentificadorTest {

    private val usuarioIdentificador: UsuarioIdentificador = DispositivoUsuarioIdentificador()

    @Test
    fun `aceita UUID valido no header X-Device-Id`() {
        val validUuid = UUID.randomUUID().toString()
        val result = usuarioIdentificador.meIdOuThrow(validUuid)
        assertEquals(validUuid, result)
    }

    @Test
    fun `lança exceção quando header ausente ou nulo`() {
        assertThrows<IdentificadorUsuarioInvalidoException> {
            usuarioIdentificador.meIdOuThrow(null)
        }
    }

    @Test
    fun `lança exceção quando header vazio`() {
        assertThrows<IdentificadorUsuarioInvalidoException> {
            usuarioIdentificador.meIdOuThrow("   ")
        }
    }

    @Test
    fun `lança exceção quando formato do UUID for invalido`() {
        assertThrows<IdentificadorUsuarioInvalidoException> {
            usuarioIdentificador.meIdOuThrow("codigo-invalido-123")
        }
    }
}
