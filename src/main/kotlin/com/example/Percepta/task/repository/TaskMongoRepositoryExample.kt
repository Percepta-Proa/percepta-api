package com.example.Percepta.task.repository

import com.example.Percepta.task.model.TaskExample
import org.springframework.data.mongodb.repository.MongoRepository

interface TaskMongoRepositoryExample : MongoRepository<TaskExample, String>
