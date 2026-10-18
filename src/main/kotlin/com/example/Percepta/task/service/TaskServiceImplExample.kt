package com.example.Percepta.task.service

import com.example.Percepta.task.dto.TaskRequestExample
import com.example.Percepta.task.dto.TaskResponseExample
import com.example.Percepta.task.exception.TaskNotFoundExceptionExample
import com.example.Percepta.task.model.TaskExample
import com.example.Percepta.task.repository.TaskRepositoryExample
import org.springframework.stereotype.Service

@Service
class TaskServiceImplExample(
    private val taskRepository: TaskRepositoryExample
) : TaskServiceExample {
    override fun findAll(): List<TaskResponseExample> =
        taskRepository.findAll().map { it.toResponse() }

    override fun findById(id: String): TaskResponseExample =
        taskRepository.findById(id)?.toResponse() ?: throw TaskNotFoundExceptionExample(id)

    override fun create(request: TaskRequestExample): TaskResponseExample {
        val task = TaskExample(title = request.title, description = request.description)
        return taskRepository.save(task).toResponse()
    }

    override fun delete(id: String) {
        findById(id)
        taskRepository.deleteById(id)
    }

    private fun TaskExample.toResponse() = TaskResponseExample(id, title, description, completed)
}
