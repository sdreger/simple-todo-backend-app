package com.simplesystem.simpletodo.mapper;

import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.entity.ToDoList;
import org.mapstruct.Mapper;

@Mapper(componentModel = "spring")
public interface ToDoListMapper {

    ToDoListResponse toDto(ToDoList source);
}
