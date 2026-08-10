package com.turbopanda.kanban.repository;

import com.turbopanda.kanban.model.Task;
import org.springframework.data.jpa.repository.JpaRepository;

public interface TaskRepository extends JpaRepository<Task, Long> {
    // CRUD básico (findAll, findById, save, deleteById) já vem pronto do JpaRepository
}
