package com.example.Percepta.exception

import com.example.Percepta.task.exception.TaskNotFoundExceptionExample
import org.springframework.http.HttpStatus
import org.springframework.web.bind.MethodArgumentNotValidException
import org.springframework.web.bind.annotation.ExceptionHandler
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestControllerAdvice

@RestControllerAdvice
class GlobalExceptionHandler {
    @ResponseStatus(HttpStatus.NOT_FOUND)
    @ExceptionHandler(TaskNotFoundExceptionExample::class)
    fun handleTaskExampleNotFound(exception: TaskNotFoundExceptionExample) =
        ApiError(exception.message ?: "Task not found")

    @ResponseStatus(HttpStatus.BAD_REQUEST)
    @ExceptionHandler(MethodArgumentNotValidException::class)
    fun handleValidation(exception: MethodArgumentNotValidException): ApiError {
        val errors = exception.bindingResult.fieldErrors.map { it.defaultMessage ?: "Invalid value" }
        return ApiError("Validation failed", errors)
    }
}
