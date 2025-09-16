package org.example.todo.mapper;

import org.example.todo.dto.TodoRequest;
import org.example.todo.entity.Todo;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;
import org.mapstruct.factory.Mappers;

@Mapper
public interface TodoMapper {
    TodoMapper INSTANCE = Mappers.getMapper(TodoMapper.class);

    @Mapping(target = "id", ignore = true)
    Todo toEntity(TodoRequest todoRequestDto);

    TodoRequest toDto(Todo todo);
}
