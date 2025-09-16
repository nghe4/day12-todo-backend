package org.example.todo.service;

import org.example.todo.entity.Todo;
import org.example.todo.repository.TodoRepository;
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

    public List<Todo> getAllTodos() {
        return todoRepository.findAll();
    }

    public Todo createTodo(Todo todo) {
        return todoRepository.save(todo);
    }

    public Todo updateTodo(String id, Todo updatedTodo) {
        findTodoById(id);
        updatedTodo.setId(id);
        return todoRepository.save(updatedTodo);
    }

    public Todo findTodoById(String id) {
        Optional<Todo> todo = todoRepository.findById(id);
        if (todo.isEmpty())
            throw new ResponseStatusException(HttpStatus.NOT_FOUND, "Todo not found with id: " + id);
        return todo.get();
    }

    public void deleteTodoById(String id) {
        Todo todo = findTodoById(id);
        todoRepository.delete(todo);
    }
}
