package com.example.Percepta.contexto.ContextoException

import com.example.Percepta.genericExceptions.RecursoJaExisteException

class ContextoJaExiste(id: String) : RecursoJaExisteException("Contexto com o código '$id' já existe.")