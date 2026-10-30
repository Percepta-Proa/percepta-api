package com.example.Percepta.exception.ContextoException

import com.example.Percepta.exception.RecursoNaoEncontradoException

class ContextoNaoEncontrado(id: String) : RecursoNaoEncontradoException("Contexto com id $id não encontrado")