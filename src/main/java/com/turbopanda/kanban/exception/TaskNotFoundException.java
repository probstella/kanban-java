package com.turbopanda.kanban.exception;

public class TaskNotFoundException extends RuntimeException {
    public TaskNotFoundException(Long id) {
        super("Tarefa não encontrada com id: " + id);
    }
}
