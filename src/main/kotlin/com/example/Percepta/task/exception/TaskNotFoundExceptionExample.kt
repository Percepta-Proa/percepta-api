package com.example.Percepta.task.exception

class TaskNotFoundExceptionExample(id: String) : RuntimeException("Task with id '$id' was not found")
