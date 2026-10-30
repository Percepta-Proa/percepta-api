package com.example.Percepta.exception.ObjetivoException

import com.example.Percepta.exception.RecursoJaExisteException

class ObjetivoJaExiste(id: String) : RecursoJaExisteException("Objetivo com o código '$id' já existe.")