package com.turbopanda.kanban.service;

import com.turbopanda.kanban.dto.TaskRequest;
import com.turbopanda.kanban.exception.TaskNotFoundException;
import com.turbopanda.kanban.model.Task;
import com.turbopanda.kanban.model.TaskStatus;
import com.turbopanda.kanban.repository.TaskRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TaskServiceTest {

    @Mock
    private TaskRepository taskRepository;

    @InjectMocks
    private TaskService taskService;

    @Test
    void deveListarTodasAsTarefas() {
        Task task = new Task("A", null, TaskStatus.TODO);
        when(taskRepository.findAll()).thenReturn(List.of(task));

        List<Task> resultado = taskService.listAll();

        assertThat(resultado).hasSize(1);
    }

    @Test
    void deveCriarTarefaComStatusTodoQuandoNaoInformado() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Estudar Mockito");
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task criada = taskService.create(request);

        assertThat(criada.getTitle()).isEqualTo("Estudar Mockito");
        assertThat(criada.getStatus()).isEqualTo(TaskStatus.TODO);
    }

    @Test
    void deveRespeitarOStatusInformadoAoCriar() {
        TaskRequest request = new TaskRequest();
        request.setTitle("Já pronta");
        request.setStatus(TaskStatus.DONE);
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task criada = taskService.create(request);

        assertThat(criada.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void deveBuscarTarefaPorId() {
        Task task = new Task("A", "desc", TaskStatus.TODO);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        Task encontrada = taskService.getById(1L);

        assertThat(encontrada).isSameAs(task);
    }

    @Test
    void deveLancarExcecaoQuandoTarefaNaoExistir() {
        when(taskRepository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.getById(99L))
                .isInstanceOf(TaskNotFoundException.class)
                .hasMessageContaining("99");
    }

    @Test
    void deveMoverTarefaParaOutraColuna() {
        Task task = new Task("A", null, TaskStatus.TODO);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task movida = taskService.move(1L, TaskStatus.DONE);

        assertThat(movida.getStatus()).isEqualTo(TaskStatus.DONE);
    }

    @Test
    void deveAtualizarTituloEDescricaoMantendoOStatusQuandoNaoInformado() {
        Task task = new Task("Velho", "velha", TaskStatus.IN_PROGRESS);
        TaskRequest request = new TaskRequest();
        request.setTitle("Novo");
        request.setDescription("nova");
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));
        when(taskRepository.save(any(Task.class))).thenAnswer(inv -> inv.getArgument(0));

        Task atualizada = taskService.update(1L, request);

        assertThat(atualizada.getTitle()).isEqualTo("Novo");
        assertThat(atualizada.getDescription()).isEqualTo("nova");
        assertThat(atualizada.getStatus()).isEqualTo(TaskStatus.IN_PROGRESS);
    }

    @Test
    void deveExcluirTarefaExistente() {
        Task task = new Task("A", null, TaskStatus.TODO);
        when(taskRepository.findById(1L)).thenReturn(Optional.of(task));

        taskService.delete(1L);

        verify(taskRepository).delete(task);
    }

    @Test
    void naoDeveExcluirQuandoTarefaNaoExistir() {
        when(taskRepository.findById(5L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> taskService.delete(5L))
                .isInstanceOf(TaskNotFoundException.class);

        verify(taskRepository, never()).delete(any(Task.class));
    }
}
