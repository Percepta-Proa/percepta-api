package com.example.Percepta.dto

data class ApiResponse<T>(
    val status: String,
    val message: String,
    val data: T? = null
)
