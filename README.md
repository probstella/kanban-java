# Mini Kanban — Java/Spring Boot

[![CI](https://github.com/probstella/kanban-java/actions/workflows/ci.yml/badge.svg)](https://github.com/probstella/kanban-java/actions/workflows/ci.yml)

API REST de um quadro Kanban, reimplementada em **Java + Spring Boot** a partir do [desafio técnico da Veritas](https://github.com/probstella/desafio-fullstack-veritas) (originalmente feito em Go). Mantém o mesmo contrato de API para reaproveitar o frontend em React, e evolui a arquitetura com camadas bem separadas, banco relacional com migrações versionadas, testes automatizados e integração contínua.

## 🚀 Funcionalidades

- ✅ Três colunas fixas: A Fazer (`TODO`), Em Progresso (`IN_PROGRESS`) e Concluídas (`DONE`)
- ✅ Criar, editar, mover entre colunas e excluir tarefas
- ✅ Validação de entrada, com respostas de erro padronizadas em JSON
- ✅ Persistência em **PostgreSQL** (perfil `postgres`) ou H2 em memória para desenvolvimento rápido
- ✅ Schema do banco versionado com **Flyway**
- ✅ Documentação interativa da API (**Swagger UI**) e endpoints de saúde e métricas (**Actuator**)
- ✅ Testes unitários e de integração, rodando no CI contra H2 e PostgreSQL

## 🛠 Tecnologias

- **Java 17** e **Spring Boot 3** (Web, Data JPA/Hibernate, Validation, Actuator)
- **PostgreSQL 16** e **H2**
- **Flyway** (migrações de banco)
- **springdoc-openapi** (Swagger UI)
- **JUnit 5, Mockito e MockMvc**
- **GitHub Actions** (CI) e **Docker Compose** (banco local)
- **Maven**
- Frontend: **React**

## 🏗 Arquitetura

```
React (frontend)
      │  HTTP / JSON
      ▼
TaskController   → recebe a requisição, valida o DTO, devolve o HTTP
      ▼
TaskService      → regras de negócio e transações
      ▼
TaskRepository   → acesso a dados (Spring Data JPA / Hibernate)
      ▼
PostgreSQL (ou H2)  ◄── schema versionado pelo Flyway
```

## 📦 Como executar

### Backend com H2 (mais rápido, os dados somem ao reiniciar)

```bash
mvn spring-boot:run
```

### Backend com PostgreSQL

```bash
docker compose up -d
mvn spring-boot:run -Dspring-boot.run.profiles=postgres
```

O `docker-compose.yml` sobe um PostgreSQL local. As credenciais de desenvolvimento ficam no próprio arquivo e podem ser trocadas pelas variáveis `DB_HOST`, `DB_PORT`, `DB_NAME`, `DB_USER` e `DB_PASSWORD`.

A API sobe em `http://localhost:8080`.

### Frontend

```bash
cd frontend
npm install
npm start
```

O frontend abre em `http://localhost:3000` e consome a API em `http://localhost:8080`.

## 📚 Documentação e observabilidade

| Recurso | URL |
|---------|-----|
| Swagger UI | `http://localhost:8080/swagger-ui.html` |
| OpenAPI (JSON) | `http://localhost:8080/v3/api-docs` |
| Saúde da aplicação | `http://localhost:8080/actuator/health` |
| Métricas | `http://localhost:8080/actuator/metrics` |
| Console do H2 (só com H2) | `http://localhost:8080/h2-console` |

## 📋 Endpoints da API

| Método | Rota                   | Descrição                     |
|--------|------------------------|-------------------------------|
| GET    | `/api/tasks`           | Lista todas as tarefas        |
| GET    | `/api/tasks/{id}`      | Busca uma tarefa específica   |
| POST   | `/api/tasks`           | Cria uma nova tarefa          |
| PUT    | `/api/tasks/{id}`      | Edita título/descrição/status |
| PATCH  | `/api/tasks/{id}/move` | Move a tarefa entre colunas   |
| DELETE | `/api/tasks/{id}`      | Remove uma tarefa             |

**Exemplo de criação de tarefa:**
```json
POST /api/tasks
{
  "title": "Estudar Spring Boot",
  "description": "Revisar controllers e JPA",
  "status": "TODO"
}
```

## 🧪 Testes e CI

- **Testes unitários** do `TaskService` com Mockito, sem subir o Spring
- **Testes de integração** da API com MockMvc, cobrindo os caminhos de sucesso, validação (400) e tarefa inexistente (404)
- **GitHub Actions** com dois jobs em paralelo: um roda os testes com H2 e o outro sobe um PostgreSQL 16 e roda os mesmos testes com o perfil `postgres`

## 🧠 Decisões técnicas

- **Camadas separadas (controller → service → repository):** o controller cuida só de HTTP e o service concentra as regras de negócio, o que facilita os testes unitários e segue o princípio de responsabilidade única
- **DTOs separados da entidade JPA** (`TaskRequest`, `MoveTaskRequest`) para não expor detalhes internos do banco na API
- **Endpoint dedicado para mover tarefas** (`PATCH /move`), deixando a intenção da ação mais explícita
- **Tratamento de erros centralizado** com `@RestControllerAdvice`, devolvendo JSON padronizado
- **Flyway em vez de `ddl-auto=update`:** o schema é versionado em SQL (`src/main/resources/db/migration`) e o Hibernate não altera o banco
- **H2 em modo de compatibilidade com PostgreSQL** nos testes e no desenvolvimento rápido, com o mesmo SQL de migração valendo para os dois bancos
- **Perfil `postgres` com variáveis de ambiente**, para que a mesma configuração sirva ao ambiente local e a um servidor

## 🔮 Melhorias futuras

- [ ] Autenticação de usuários (Spring Security + JWT)
- [ ] Dockerfile da aplicação e deploy online
- [ ] Frontend em TypeScript
- [ ] Testcontainers para rodar os testes com PostgreSQL também localmente

## 📚 Contexto

Este projeto é a evolução do [desafio técnico original em Go](https://github.com/probstella/desafio-fullstack-veritas), feito para um processo seletivo. A versão em Java foi criada para aprofundar a stack principal que uso no dia a dia.
