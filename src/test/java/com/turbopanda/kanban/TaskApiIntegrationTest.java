package com.turbopanda.kanban;

import com.fasterxml.jackson.databind.ObjectMapper;
import com.turbopanda.kanban.dto.TaskRequest;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.annotation.Transactional;

import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@SpringBootTest
@AutoConfigureMockMvc
@Transactional
class TaskApiIntegrationTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    private long criarTarefa(String titulo) throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTitle(titulo);

        String resposta = mockMvc.perform(post("/api/tasks")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andReturn().getResponse().getContentAsString();

        return objectMapper.readTree(resposta).get("id").asLong();
    }

    @Test
    void deveBuscarTarefaExistentePorId() throws Exception {
        long id = criarTarefa("Tarefa para buscar");

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Tarefa para buscar"));
    }

    @Test
    void deveRetornar404AoBuscarTarefaInexistente() throws Exception {
        mockMvc.perform(get("/api/tasks/999999"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404));
    }

    @Test
    void deveAtualizarTarefaExistente() throws Exception {
        long id = criarTarefa("Titulo antigo");

        TaskRequest request = new TaskRequest();
        request.setTitle("Titulo novo");
        request.setDescription("Descricao nova");

        mockMvc.perform(put("/api/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.title").value("Titulo novo"))
                .andExpect(jsonPath("$.description").value("Descricao nova"));
    }

    @Test
    void deveRetornar404AoAtualizarTarefaInexistente() throws Exception {
        TaskRequest request = new TaskRequest();
        request.setTitle("Qualquer");

        mockMvc.perform(put("/api/tasks/999999")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRejeitarAtualizacaoSemTitulo() throws Exception {
        long id = criarTarefa("Tarefa valida");

        mockMvc.perform(put("/api/tasks/" + id)
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"description\":\"sem titulo\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.fields.title").exists());
    }

    @Test
    void deveMoverTarefaParaOutraColuna() throws Exception {
        long id = criarTarefa("Tarefa para mover");

        mockMvc.perform(patch("/api/tasks/" + id + "/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("DONE"));
    }

    @Test
    void deveRejeitarMovimentoSemStatus() throws Exception {
        long id = criarTarefa("Tarefa para mover");

        mockMvc.perform(patch("/api/tasks/" + id + "/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{}"))
                .andExpect(status().isBadRequest());
    }

    @Test
    void deveRetornar404AoMoverTarefaInexistente() throws Exception {
        mockMvc.perform(patch("/api/tasks/999999/move")
                        .contentType(MediaType.APPLICATION_JSON)
                        .content("{\"status\":\"DONE\"}"))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveExcluirTarefaExistente() throws Exception {
        long id = criarTarefa("Tarefa para excluir");

        mockMvc.perform(delete("/api/tasks/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get("/api/tasks/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void deveRetornar404AoExcluirTarefaInexistente() throws Exception {
        mockMvc.perform(delete("/api/tasks/999999"))
                .andExpect(status().isNotFound());
    }
}
