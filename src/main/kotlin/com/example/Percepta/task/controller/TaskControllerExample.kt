package com.example.Percepta.task.controller

import com.example.Percepta.task.dto.TaskRequestExample
import com.example.Percepta.task.dto.TaskResponseExample
import com.example.Percepta.task.service.TaskServiceExample
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController

@RestController
@RequestMapping("/api/tasks")
class   TaskControllerExample(
    private val taskService: TaskServiceExample
) {
    @GetMapping
    fun findAll(): List<TaskResponseExample> = taskService.findAll()

    @GetMapping("/{id}")
    fun findById(@PathVariable id: String): TaskResponseExample = taskService.findById(id)

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(@Valid @RequestBody request: TaskRequestExample): TaskResponseExample =
        taskService.create(request)

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(@PathVariable id: String) = taskService.delete(id)
}
