package com.turbopanda.kanban.service;

import com.turbopanda.kanban.dto.TaskRequest;
import com.turbopanda.kanban.exception.TaskNotFoundException;
import com.turbopanda.kanban.model.Task;
import com.turbopanda.kanban.model.TaskStatus;
import com.turbopanda.kanban.repository.TaskRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;

@Service
@Transactional
public class TaskService {

    private final TaskRepository taskRepository;

    public TaskService(TaskRepository taskRepository) {
        this.taskRepository = taskRepository;
    }

    @Transactional(readOnly = true)
    public List<Task> listAll() {
        return taskRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Task getById(Long id) {
        return findOrThrow(id);
    }

    public Task create(TaskRequest request) {
        TaskStatus status = request.getStatus() != null ? request.getStatus() : TaskStatus.TODO;
        Task task = new Task(request.getTitle(), request.getDescription(), status);
        return taskRepository.save(task);
    }

    public Task update(Long id, TaskRequest request) {
        Task task = findOrThrow(id);
        task.setTitle(request.getTitle());
        task.setDescription(request.getDescription());
        if (request.getStatus() != null) {
            task.setStatus(request.getStatus());
        }
        return taskRepository.save(task);
    }

    public Task move(Long id, TaskStatus newStatus) {
        Task task = findOrThrow(id);
        task.setStatus(newStatus);
        return taskRepository.save(task);
    }

    public void delete(Long id) {
        Task task = findOrThrow(id);
        taskRepository.delete(task);
    }

    private Task findOrThrow(Long id) {
        return taskRepository.findById(id)
                .orElseThrow(() -> new TaskNotFoundException(id));
    }
}
