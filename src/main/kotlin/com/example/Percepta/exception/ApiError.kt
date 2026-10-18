package com.example.Percepta.exception

data class ApiError(
    val message: String,
    val errors: List<String> = emptyList()
)
