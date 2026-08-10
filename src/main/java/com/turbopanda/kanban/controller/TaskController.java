package com.turbopanda.kanban.controller;

import com.turbopanda.kanban.dto.MoveTaskRequest;
import com.turbopanda.kanban.dto.TaskRequest;
import com.turbopanda.kanban.exception.TaskNotFoundException;
import com.turbopanda.kanban.model.Task;
import com.turbopanda.kanban.model.TaskStatus;
import com.turbopanda.kanban.repository.TaskRepository;
import jakarta.validation.Valid;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("/api/tasks")
public class TaskController {

    private final TaskRepository taskRepository;

    public TaskController(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    // GET /api/tasks -> lista todas as tarefas
    @GetMapping
    public List<Task> listAll() {
        return taskRepository.findAll();
    }

    // GET /api/tasks/{id} -> busca uma tarefa específica
    @GetMapping("/{id}")
    public Task getById(@PathVariable Long id) {
        return findOrThrow(id);
    }

    // POST /api/tasks -> cria uma nova tarefa (status default = TODO)
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public Task create(@Valid @RequestBody TaskRequest request) {
        TaskStatus status = request.getStatus() != null ? request.getStatus() : TaskStatus.TODO;
        Task task = new Task(request.getTitle(), request.getDescription(), status);
        return taskRepository.save(task);
    }

    // PUT /api/tasks/{id} -> edita título/descrição/status de uma tarefa
    @PutMapping("/{id}")
    public Task update(@PathVariable Long id, @Valid @RequestBody TaskRequest request) {
        Task task = findOrThrow(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        return taskRepository.save(task);
    }

    // PATCH /api/tasks/{id}/move -> move a tarefa entre colunas
    @PatchMapping("/{id}/move")
    public Task move(@PathVariable Long id, @Valid @RequestBody MoveTaskRequest request) {
        Task task = findOrThrow(id);
        task.setStatus(request.getStatus());
        return taskRepository.save(task);
    }

    // DELETE /api/tasks/{id} -> remove uma tarefa
    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public void delete(@PathVariable Long id) {
        Task task = findOrThrow(id);
        taskRepository.delete(task);
    }

    private Task findOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
