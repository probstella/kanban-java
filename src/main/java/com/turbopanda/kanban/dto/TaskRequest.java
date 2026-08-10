package com.turbopanda.kanban.dto;

import com.turbopanda.kanban.model.TaskStatus;
import jakarta.validation.constraints.NotBlank;

/**
 * Dados recebidos para criar ou atualizar uma tarefa.
 * O título é obrigatório; descrição e status são opcionais
 * (se status não for informado, a tarefa entra em TODO).
 */
public class TaskRequest {

    @NotBlank(message = "O título é obrigatório")
    private String title;

    private String description;

    private TaskStatus status;

    public String getTitle() {
        return title;
    }

    public void setTitle(String title) {
        this.title = title;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
    }

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
