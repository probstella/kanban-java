# Mini Kanban — Java/Spring Boot

[![CI](https://github.com/probstella/kanban-java/actions/workflows/ci.yml/badge.svg)](https://github.com/probstella/kanban-java/actions/workflows/ci.yml)

Reimplementação em **Java + Spring Boot** do backend do [desafio técnico Kanban da Veritas](https://github.com/probstella/desafio-fullstack-veritas) (originalmente feito em Go, a pedido do processo seletivo). Esta versão mantém o mesmo contrato de API para reaproveitar o frontend em React já existente, e evolui a arquitetura com banco de dados relacional, validações e testes automatizados.

## 🚀 Funcionalidades

- ✅ Três colunas fixas: A Fazer (`TODO`), Em Progresso (`IN_PROGRESS`) e Concluídas (`DONE`)
- ✅ Criar tarefas com título obrigatório e descrição opcional
- ✅ Editar tarefas e mover entre colunas
- ✅ Excluir tarefas
- ✅ Validação de dados de entrada, com respostas de erro padronizadas
- ✅ Persistência em banco relacional (H2)
- ✅ Testes automatizados dos endpoints principais

## 🛠 Tecnologias

- **Java 17**
- **Spring Boot 3** (Web, Data JPA, Validation)
- **H2 Database** (banco relacional embutido)
- **JUnit 5 + MockMvc** para testes de integração
- **Maven**

## 📦 Como executar

```bash
cd kanban-java
mvn spring-boot:run
```

A API sobe em `http://localhost:8080`. O frontend em React do [desafio original](https://github.com/probstella/desafio-fullstack-veritas) pode ser reaproveitado apontando as chamadas para essa mesma URL/porta.

Console do banco H2 (visualizar tabelas e dados): `http://localhost:8080/h2-console`
(JDBC URL: `jdbc:h2:mem:kanbandb`, usuário: `sa`, sem senha)

## 📋 Endpoints da API

| Método | Rota                     | Descrição                          |
|--------|---------------------------|-------------------------------------|
| GET    | `/api/tasks`               | Lista todas as tarefas              |
| GET    | `/api/tasks/{id}`          | Busca uma tarefa específica         |
| POST   | `/api/tasks`               | Cria uma nova tarefa                |
| PUT    | `/api/tasks/{id}`          | Edita título/descrição/status       |
| PATCH  | `/api/tasks/{id}/move`     | Move a tarefa entre colunas         |
| DELETE | `/api/tasks/{id}`          | Remove uma tarefa                   |

**Exemplo de criação de tarefa:**
```json
POST /api/tasks
{
  "title": "Estudar Spring Boot",
  "description": "Revisar controllers e JPA",
  "status": "TODO"
}
```

## 🏗 Decisões técnicas

- **DTOs separados da entidade JPA** (`TaskRequest`, `MoveTaskRequest`) para não expor os detalhes internos do banco na API
- **Endpoint dedicado para mover tarefas** (`PATCH /move`), em vez de reaproveitar o `PUT` genérico, deixando a intenção da ação mais explícita
- **Tratamento de erros centralizado** via `@RestControllerAdvice`, com respostas JSON padronizadas
- **H2 em memória** para desenvolvimento local rápido, sem precisar instalar banco — fácil de trocar para PostgreSQL em produção

## 🔮 Melhorias futuras

- [ ] Trocar H2 em memória por PostgreSQL para persistência real em produção
- [ ] Autenticação de usuários (Spring Security + JWT)
- [ ] Deploy em ambiente online (Render, Railway, etc.)
- [ ] Dockerizar a aplicação
- [ ] Expandir cobertura de testes (repository e camada de service)

## 📚 Contexto

Este projeto é a evolução do [desafio técnico original em Go](https://github.com/probstella/desafio-fullstack-veritas), feito para um processo seletivo. Esta versão em Java foi criada para aprofundar e demonstrar domínio na stack principal utilizada no dia a dia.
