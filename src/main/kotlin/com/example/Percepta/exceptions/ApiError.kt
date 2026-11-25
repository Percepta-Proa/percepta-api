package com.example.Percepta.genericExceptions

data class ApiError(
    val status: String = "error",
    val message: String,
    val codigo: String? = null,
    val errors: List<String> = emptyList()
)
