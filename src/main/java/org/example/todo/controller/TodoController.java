package org.example.todo.controller;

import org.example.todo.dto.TodoRequest;
import org.example.todo.entity.Todo;
import org.example.todo.mapper.TodoMapper;
import org.example.todo.service.TodoService;
import org.springframework.http.HttpStatus;
import org.springframework.validation.annotation.Validated;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/todos")
public class TodoController {
    private final TodoService todoService;
    private final TodoMapper todoMapper;

    public TodoController(TodoService todoService) {
        this.todoService = todoService;
        this.todoMapper = TodoMapper.INSTANCE;
    }

    @GetMapping
    public List<Todo> getAllTodos() {
        return todoService.getAllTodos();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Todo createTodo(@Validated @RequestBody TodoRequest todoRequest) {
        Todo todo = todoMapper.toEntity(todoRequest);
        return todoService.createTodo(todo);
    }

    @PutMapping("/{id}")
    @ResponseStatus(HttpStatus.OK)
    public Todo updateTodo(@PathVariable String id, @Validated @RequestBody TodoRequest todoRequest) {
        Todo todo = todoMapper.toEntity(todoRequest);
        return todoService.updateTodo(id, todo);
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void deleteTodo(@PathVariable String id) {
        todoService.deleteTodoById(id);
    }
}
