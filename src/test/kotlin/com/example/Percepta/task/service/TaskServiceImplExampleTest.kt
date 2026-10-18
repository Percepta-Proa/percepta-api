package com.example.Percepta.task.service

import com.example.Percepta.task.dto.TaskRequestExample
import com.example.Percepta.task.exception.TaskNotFoundExceptionExample
import com.example.Percepta.task.model.TaskExample
import com.example.Percepta.task.repository.TaskRepositoryExample
import kotlin.test.Test
import kotlin.test.assertEquals
import kotlin.test.assertFailsWith
import org.mockito.kotlin.any
import org.mockito.kotlin.whenever

class TaskServiceImplExampleTest {
    private val repository = org.mockito.kotlin.mock<TaskRepositoryExample>()
    private val service = TaskServiceImplExample(repository)

    @Test
    fun `creates a task`() {
        whenever(repository.save(any())).thenReturn(TaskExample("1", "Study", "Spring"))

        val response = service.create(TaskRequestExample("Study", "Spring"))

        assertEquals("1", response.id)
        assertEquals("Study", response.title)
    }

    @Test
    fun `throws when task does not exist`() {
        whenever(repository.findById("missing")).thenReturn(null)

        assertFailsWith<TaskNotFoundExceptionExample> {
            service.findById("missing")
        }
    }
}
