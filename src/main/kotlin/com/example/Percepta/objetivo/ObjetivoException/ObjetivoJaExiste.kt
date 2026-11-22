package com.example.Percepta.objetivo.ObjetivoException

import com.example.Percepta.genericExceptions.RecursoJaExisteException

class ObjetivoJaExiste(id: String) : RecursoJaExisteException("Objetivo com o código '$id' já existe.")