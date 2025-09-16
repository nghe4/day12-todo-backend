package org.example.todo.dto;

import jakarta.validation.constraints.NotEmpty;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@AllArgsConstructor
@NoArgsConstructor
public class TodoRequest {
    @NotEmpty(message = "Invalid todo: text cannot be empty")
    @NotNull(message = "Invalid todo: text cannot be null")
    private String text;
    private boolean done;
}