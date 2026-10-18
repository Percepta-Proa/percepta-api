package com.example.Percepta.task.service

import com.example.Percepta.task.dto.TaskRequestExample
import com.example.Percepta.task.dto.TaskResponseExample

interface TaskServiceExample {
    fun findAll(): List<TaskResponseExample>
    fun findById(id: String): TaskResponseExample
    fun create(request: TaskRequestExample): TaskResponseExample
    fun delete(id: String)
}
