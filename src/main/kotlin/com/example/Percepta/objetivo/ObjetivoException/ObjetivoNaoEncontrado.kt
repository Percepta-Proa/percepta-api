package com.example.Percepta.objetivo.ObjetivoException

import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException

class ObjetivoNaoEncontrado(id: String) : RecursoNaoEncontradoException("Objetivo com id $id não encontrado")