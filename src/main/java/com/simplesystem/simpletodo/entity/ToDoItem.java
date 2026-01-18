package com.simplesystem.simpletodo.entity;

import com.simplesystem.simpletodo.enums.ToDoStatus;
import jakarta.persistence.*;
import lombok.Getter;
import lombok.NoArgsConstructor;
import lombok.Setter;
import org.hibernate.annotations.CreationTimestamp;

import java.time.LocalDateTime;

@NoArgsConstructor
@Getter
@Setter
@Entity(name = "todo_list_items")
public class ToDoItem {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Long id;

    private String description;

    @Enumerated(EnumType.STRING)
    private ToDoStatus status;

    private LocalDateTime dueAt;

    private LocalDateTime completedAt;

    @CreationTimestamp
    private LocalDateTime createdAt;

    @ManyToOne(fetch = FetchType.LAZY)
    @JoinColumn(name = "todo_list_id")
    private ToDoList toDoList;

    public ToDoItem(ToDoList toDoList, String description, LocalDateTime dueAt) {
        this.toDoList = toDoList;
        this.description = description;
        this.dueAt = dueAt;
        this.status = ToDoStatus.NOT_DONE;
    }
}
