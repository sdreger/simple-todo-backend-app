package com.simplesystem.simpletodo.repository;

import com.simplesystem.simpletodo.entity.ToDoItem;
import com.simplesystem.simpletodo.enums.ToDoStatus;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;

public interface ToDoItemRepository extends JpaRepository<ToDoItem, Long> {

    @Query("""
        SELECT i FROM todo_list_items i WHERE i.toDoList.id = :toDoListId
            AND i.status = :status
            AND (i.dueAt is NULL OR i.dueAt >= CURRENT_TIMESTAMP())
""")
    Page<ToDoItem> findItemsByStatus(Long toDoListId, ToDoStatus status, Pageable pageable);

    @Modifying
    @Query("""
        UPDATE todo_list_items i SET i.status = 'PAST_DUE'
            WHERE i.status <> 'PAST_DUE' AND i.dueAt IS NOT NULL
            AND i.dueAt <= CURRENT_TIMESTAMP()
""")
    void markItemsAsPastDue();
}
