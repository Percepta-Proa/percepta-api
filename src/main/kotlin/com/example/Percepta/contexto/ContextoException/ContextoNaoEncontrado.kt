package com.example.Percepta.contexto.ContextoException

import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException

class ContextoNaoEncontrado(id: String) : RecursoNaoEncontradoException("Contexto com id $id não encontrado")