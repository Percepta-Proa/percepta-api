package com.example.Percepta.task.repository

import com.example.Percepta.task.model.TaskExample

interface TaskRepositoryExample {
    fun findAll(): List<TaskExample>
    fun findById(id: String): TaskExample?
    fun save(task: TaskExample): TaskExample
    fun deleteById(id: String)
}
