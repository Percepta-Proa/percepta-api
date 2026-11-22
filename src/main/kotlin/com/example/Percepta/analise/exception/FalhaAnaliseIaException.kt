package com.example.Percepta.genericExceptions

class FalhaAnaliseIaException(message: String = "A IA não conseguiu processar a análise") :
    RuntimeException(message)
