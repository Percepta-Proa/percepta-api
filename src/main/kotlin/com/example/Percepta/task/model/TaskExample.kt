package com.example.Percepta.task.model

import org.springframework.data.annotation.Id
import org.springframework.data.mongodb.core.mapping.Document

@Document("tasks")
data class TaskExample(
    @Id
    val id: String? = null,
    val title: String,
    val description: String,
    val completed: Boolean = false
)
