package com.simplesystem.simpletodo.mapper;

import com.simplesystem.simpletodo.dto.ToDoItemResponse;
import com.simplesystem.simpletodo.dto.ToDoListResponse;
import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.entity.ToDoList;
import org.mapstruct.Mapper;
import org.mapstruct.Mapping;

@Mapper(componentModel = "spring")
public interface ToDoItemMapper {

    @Mapping(source = "toDoList.id", target = "listId")
    ToDoItemResponse toDto(ToDoItem source);
}
