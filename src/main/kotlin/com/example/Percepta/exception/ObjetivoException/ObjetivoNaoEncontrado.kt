package com.example.Percepta.exception.ObjetivoException

import com.example.Percepta.exception.RecursoNaoEncontradoException

class ObjetivoNaoEncontrado(id: String) : RecursoNaoEncontradoException("Objetivo com id $id não encontrado")