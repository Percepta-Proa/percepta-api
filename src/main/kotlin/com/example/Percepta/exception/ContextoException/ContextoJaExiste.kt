package com.example.Percepta.exception.ContextoException

import com.example.Percepta.exception.RecursoJaExisteException

class ContextoJaExiste(id: String) : RecursoJaExisteException("Contexto com o código '$id' já existe.")