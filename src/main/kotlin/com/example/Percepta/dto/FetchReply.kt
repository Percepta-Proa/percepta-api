package com.example.Percepta.dto

import jakarta.validation.constraints.NotBlank

data class ApiResponse<T>(
    @NotBlank
    val status: String,
    @NotBlank
    val message: String,
    val data: T? = null
)
