package com.turbopanda.kanban.dto;

import com.turbopanda.kanban.model.TaskStatus;
import jakarta.validation.constraints.NotNull;

public class MoveTaskRequest {

    @NotNull(message = "O novo status é obrigatório")
    private TaskStatus status;

    public TaskStatus getStatus() {
        return status;
    }

    public void setStatus(TaskStatus status) {
        this.status = status;
    }
}
