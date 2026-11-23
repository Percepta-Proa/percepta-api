package com.example.Percepta.analise.exception

import com.example.Percepta.genericExceptions.RecursoNaoEncontradoException

class AnaliseNaoEncontrada(id: String) : RecursoNaoEncontradoException("Análise não encontrada: $id")