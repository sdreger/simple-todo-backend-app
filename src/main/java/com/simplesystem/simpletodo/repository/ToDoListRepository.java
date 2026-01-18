package com.simplesystem.simpletodo.repository;

import com.simplesystem.simpletodo.entity.ToDoList;
import org.springframework.data.jpa.repository.JpaRepository;

public interface ToDoListRepository extends JpaRepository<ToDoList, Long> {

}
