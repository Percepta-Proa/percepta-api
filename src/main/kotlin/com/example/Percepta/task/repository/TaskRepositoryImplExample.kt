package com.example.Percepta.task.repository

import com.example.Percepta.task.model.TaskExample
import org.springframework.stereotype.Repository

@Repository
class TaskRepositoryImplExample(
    private val taskMongoRepository: TaskMongoRepositoryExample
) : TaskRepositoryExample {
    override fun findAll(): List<TaskExample> = taskMongoRepository.findAll()

    override fun findById(id: String): TaskExample? = taskMongoRepository.findById(id).orElse(null)

    override fun save(task: TaskExample): TaskExample = taskMongoRepository.save(task)

    override fun deleteById(id: String) = taskMongoRepository.deleteById(id)
}
