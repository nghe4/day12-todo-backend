package org.example.todo.service;

import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
import org.springframework.ai.tool.annotation.Tool;
import org.springframework.http.HttpStatus;
import org.springframework.stereotype.Service;
import org.springframework.web.server.ResponseStatusException;

import java.util.List;
import java.util.Optional;

@Service
public class TodoService {
    private final TodoRepository todoRepository;

    public TodoService(TodoRepository todoRepository) {
        this.todoRepository = todoRepository;
    }

    @Tool(description = "Get all todo items")
    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    @Tool(description = "Create a new todo item")
    public Todo createTodo(Todo todo) {
        return todoRepository.save(todo);
    }

    @Tool(description = "Update an existing todo item by ID")
    public Todo updateTodo(String id, Todo updatedTodo) {
        findTodoById(id);
        updatedTodo.setId(id);
        return todoRepository.save(updatedTodo);
    }

    @Tool(description = "Find a todo item by ID")
    public Todo findTodoById(String id) {
        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found with id: " + id);
        return todo.get();
    }

    @Tool(description = "Delete a todo item by ID")
    public void deleteTodoById(String id) {
        Todo todo = findTodoById(id);
        todoRepository.delete(todo);
    }
}
