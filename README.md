# TaskFlow

Aplicação Web simples para gerenciamento pessoal de tarefas: cadastrar, listar, concluir e excluir
tarefas, com indicadores de total, pendentes e concluídas.

- **Backend**: Java 21, Spring Boot 4 (Web MVC, Data JPA, Bean Validation), H2 em memória, Maven.
- **Frontend**: React, Vite, JavaScript, Axios e CSS simples.

## Pré-requisitos

- JDK 21 (recomendado definir `JAVA_HOME` apontando para o JDK 21)
- Node.js 20.19 ou superior e npm
- Portas 8080 e 5173 livres

Não é necessário instalar o Maven: o projeto usa o wrapper `./mvnw`.

## Como executar

**Terminal 1 — backend** (porta 8080):

```bash
cd backend
./mvnw spring-boot:run
```

**Terminal 2 — frontend** (porta 5173):

```bash
cd frontend
npm install     # apenas na primeira vez
npm run dev
```

Acesse **http://localhost:5173**.

## Testes

```bash
cd backend
./mvnw test
```

Executa os testes unitários do `TarefaService` e os testes de integração dos endpoints REST.

## API

Base: `http://localhost:8080/api`

| Método | Endpoint | Descrição | Sucesso | Erros |
|--------|----------|-----------|---------|-------|
| `POST` | `/tarefas` | Cadastrar tarefa (`titulo`, `descricao`) | 201 | 400 |
| `GET` | `/tarefas` | Listar tarefas (mais recentes primeiro) | 200 | — |
| `PATCH` | `/tarefas/{id}/concluir` | Concluir tarefa pendente | 200 | 400, 404, 409 |
| `DELETE` | `/tarefas/{id}` | Excluir tarefa | 204 | 400, 404 |

Erros seguem o formato `application/problem+json` (RFC 9457). Contrato completo em
[specs/001-taskflow-task-management/contracts/api-tarefas.md](specs/001-taskflow-task-management/contracts/api-tarefas.md).

## Console do H2

- URL: http://localhost:8080/h2-console
- JDBC URL: `jdbc:h2:mem:taskflow` · Usuário: `sa` · Senha: (vazia)

> Os dados ficam em memória: ao reiniciar o backend, todas as tarefas são apagadas.

## Estrutura

```text
backend/    API REST (controller, service, repository, entity, dto, exception, config)
frontend/   Interface React (pages, components, services)
specs/      Especificação, plano, contratos e tarefas (Spec Kit)
```
