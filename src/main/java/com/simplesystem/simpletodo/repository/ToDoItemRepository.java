package com.simplesystem.simpletodo.repository;

import com.simplesystem.simpletodo.entity.ToDoItem;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ToDoItemRepository extends JpaRepository<ToDoItem, Long> {
}
