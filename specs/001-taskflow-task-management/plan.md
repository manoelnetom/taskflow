# Implementation Plan: TaskFlow — Gerenciamento Pessoal de Tarefas

**Branch**: `001-taskflow-task-management` | **Date**: 2026-12-11 | **Spec**: [spec.md](spec.md)

**Input**: Feature specification from `/specs/001-taskflow-task-management/spec.md`

**Note**: This template is filled in by the `/speckit-plan` command; its definition describes the execution workflow.

## Summary

Aplicação Web de página única para cadastrar, listar, concluir e excluir tarefas, com três
indicadores (total, pendentes, concluídas). Duas aplicações independentes:

- **Backend** Spring Boot 4 (Java 21) expondo uma API REST em `/api/tarefas`, organizado em
  Controller → Service → Repository, com DTOs validados por Bean Validation e persistência JPA em
  H2 em memória (console habilitado para demonstração).
- **Frontend** React + Vite (JavaScript) consumindo a API via Axios, com estado local em hooks,
  CSS simples e responsivo.

O desenvolvimento segue etapas pequenas: primeiro o backend completo e testado, depois a
integração com o frontend. Decisões detalhadas em [research.md](research.md).

## Technical Context

**Language/Version**: Java 21 (backend); JavaScript ES2022+ com JSX (frontend)

**Primary Dependencies**: Spring Boot 4.2.0 (Spring Web MVC, Spring Data JPA, Bean Validation,
H2 Console); React 19, Vite 8, Axios 1.x

**Storage**: H2 em memória (`jdbc:h2:mem:taskflow`), esquema gerado pelo JPA

**Testing**: JUnit 5 + Mockito (unitários do Service); `@SpringBootTest` + MockMvc (integração dos
endpoints); validação manual da interface pelo [quickstart.md](quickstart.md)

**Target Platform**: execução local em navegador moderno (desktop e celular); backend em JVM 21

**Project Type**: aplicação Web (backend REST + frontend SPA)

**Performance Goals**: lista e indicadores atualizados em até 1 s após cada operação (SC-003)

**Constraints**: sem autenticação, Docker, Redux, Context API, banco externo, paginação ou
bibliotecas de componentes; backend na porta 8080 e frontend na 5173; execução com poucos comandos

**Scale/Scope**: um usuário, centenas de tarefas, 1 página, 4 endpoints

## Constitution Check

*GATE: Must pass before Phase 0 research. Re-check after Phase 1 design.*

| Princípio / Restrição | Verificação | Status |
|-----------------------|-------------|--------|
| I. Simplicidade | Sem camadas, bibliotecas ou padrões além dos exigidos; mapeamento DTO manual; indicadores sem endpoint extra | ✅ |
| II. Backend e frontend independentes | Projetos `backend/` e `frontend/` separados, comunicação só por REST/JSON | ✅ |
| III. Camadas Controller/Service/Repository | `TarefaController` → `TarefaService` → `TarefaRepository`; regras somente no Service | ✅ |
| IV. Código limpo | Classes pequenas e com nomes do domínio; um componente React por responsabilidade | ✅ |
| V. Validação | `@Valid` + Bean Validation no DTO; 400 padronizado; 404/409 tratados no Service | ✅ |
| VI. API REST correta | Métodos e status adequados (201/200/204/400/404/409/500); `ProblemDetail` único; `PATCH /{id}/concluir` permitido como sub-recurso de ação (Constituição v1.1.0) | ✅ |
| VII. Relacional + JPA | H2 + Spring Data JPA; sem containers | ✅ |
| VIII. Testabilidade | Unitários do Service e integração dos endpoints; `./mvnw test` | ✅ |
| IX. Interface objetiva | Página única, responsiva, mensagens de sucesso/erro, estado de carregamento | ✅ |
| X. Desenvolvimento incremental | Apenas F01–F05 e esclarecimentos aprovados | ✅ |
| Restrições (sem auth, microsserviços, Docker; poucos comandos) | Atendidas: 1 comando para o backend, 2 para o frontend | ✅ |

**Resultado pré-pesquisa**: aprovado. **Reavaliação pós-design (Fase 1)**: aprovado; os
artefatos de design não introduziram novas dependências nem camadas.

## Project Structure

### Documentation (this feature)

```text
specs/001-taskflow-task-management/
├── plan.md              # Este arquivo
├── research.md          # Fase 0: decisões técnicas
├── data-model.md        # Fase 1: entidade, enum, DTOs, transições
├── quickstart.md        # Fase 1: execução e roteiro de validação
├── contracts/
│   └── api-tarefas.md   # Fase 1: contrato da API REST
├── checklists/
│   └── requirements.md
└── tasks.md             # Fase 2 (/speckit-tasks — ainda não criado)
```

### Source Code (repository root)

```text
backend/
├── pom.xml
├── mvnw, mvnw.cmd, .mvn/
└── src/
    ├── main/
    │   ├── java/br/com/taskflow/
    │   │   ├── TaskflowApplication.java
    │   │   ├── config/
    │   │   │   └── CorsConfig.java
    │   │   ├── controller/
    │   │   │   └── TarefaController.java
    │   │   ├── dto/
    │   │   │   ├── TarefaRequest.java
    │   │   │   └── TarefaResponse.java
    │   │   ├── entity/
    │   │   │   ├── Tarefa.java
    │   │   │   └── StatusTarefa.java
    │   │   ├── exception/
    │   │   │   ├── TarefaNaoEncontradaException.java
    │   │   │   ├── TarefaJaConcluidaException.java
    │   │   │   └── GlobalExceptionHandler.java
    │   │   ├── repository/
    │   │   │   └── TarefaRepository.java
    │   │   └── service/
    │   │       └── TarefaService.java
    │   └── resources/
    │       └── application.properties
    └── test/java/br/com/taskflow/
        ├── service/
        │   └── TarefaServiceTest.java
        └── controller/
            └── TarefaControllerIntegrationTest.java

frontend/
├── package.json
├── vite.config.js
├── index.html
└── src/
    ├── main.jsx
    ├── App.jsx
    ├── index.css
    ├── services/
    │   └── tarefaService.js        # instância Axios + URL da API centralizada
    ├── pages/
    │   └── TarefasPage.jsx         # estado e orquestração da página única
    └── components/
        ├── Indicadores.jsx
        ├── TarefaForm.jsx
        ├── TarefaLista.jsx
        ├── TarefaItem.jsx
        └── Mensagem.jsx

README.md                            # como executar backend, frontend e testes
```

**Structure Decision**: aplicação Web com dois projetos independentes na raiz (`backend/` e
`frontend/`), conforme o Princípio II. O pacote Java é organizado por camada (Princípio III),
o que para uma única entidade é a forma mais direta de leitura. O frontend segue a organização
sugerida pelo usuário (`components`, `services`, `pages`, `App.jsx`).

## Principais decisões técnicas

Resumo; justificativas completas em [research.md](research.md).

1. **API** ([contracts/api-tarefas.md](contracts/api-tarefas.md)): `POST` 201 + `Location`;
   `GET` 200 (mais recentes primeiro); `PATCH /{id}/concluir` 200; `DELETE` 204; 400 para dados
   inválidos; 404 para tarefa inexistente; **409** ao concluir tarefa já concluída.
2. **Erros**: `ProblemDetail` (RFC 9457) gerado por um único `GlobalExceptionHandler`, com a lista
   `erros` para falhas de validação de campo. Mensagens em português.
3. **Validação e normalização**: `TarefaRequest` (record) remove espaços das extremidades no
   construtor compacto e é validado com `@NotBlank`/`@Size`; descrição em branco vira `null`.
4. **Regras de negócio no Service**: cria com `PENDENTE` e `dataCriacao = LocalDateTime.now()`;
   conclui só tarefas pendentes; lança `TarefaNaoEncontradaException` ou
   `TarefaJaConcluidaException`.
5. **H2 em memória** com `create-drop` e console em `/h2-console`; os dados duram enquanto o
   backend estiver em execução.
6. **CORS** global em `CorsConfig` para `http://localhost:5173`.
7. **Frontend**: `TarefasPage` mantém `tarefas`, `carregando` e `mensagem` com `useState`, carrega
   com `useEffect` e recarrega a lista após cada operação; indicadores derivados da lista;
   `window.confirm` antes de excluir; botão de cadastro desabilitado durante o envio; tarefas
   concluídas com estilo distinto (rótulo e texto esmaecido).
8. **Testes**: `TarefaServiceTest` (Mockito) e `TarefaControllerIntegrationTest` (MockMvc + H2).

## Etapas de desenvolvimento

Ordem sugerida para `/speckit-tasks`. Cada etapa termina com algo executável.

1. **Backend — base**: gerar o projeto Maven (Spring Boot 4.2, Java 21) com wrapper; configurar
   `application.properties` (porta 8080, H2 em memória, console) e verificar a inicialização.
2. **Backend — domínio e persistência**: `StatusTarefa`, `Tarefa`, `TarefaRepository`.
3. **Backend — cadastro e listagem (F01, F02)**: DTOs, `TarefaService.criar/listar`,
   `POST`/`GET` no Controller, `GlobalExceptionHandler` (400) e testes.
4. **Backend — concluir e excluir (F03, F04)**: regras 404/409 no Service, `PATCH`/`DELETE` e
   testes.
5. **Backend — CORS** e verificação com `curl` (roteiro do quickstart).
6. **Frontend — base**: projeto Vite + React, `tarefaService.js`, `TarefasPage` listando tarefas e
   mensagem de lista vazia.
7. **Frontend — cadastro**: `TarefaForm` com mensagens de sucesso e erro.
8. **Frontend — concluir, excluir e indicadores**: `TarefaItem` (com confirmação),
   `Indicadores`.
9. **Acabamento**: CSS responsivo, `README.md` com os comandos e validação completa pelo
   quickstart.

## Complexity Tracking

> **Fill ONLY if Constitution Check has violations that must be justified**

| Violation | Why Needed | Simpler Alternative Rejected Because |
|-----------|------------|-------------------------------------|
| H2 **em memória** perde dados ao reiniciar, afetando SC-005 da especificação | Exigência explícita do usuário (banco em memória para demonstração) | H2 em arquivo persistiria entre reinícios, mas contraria a exigência; SC-005 foi ajustado para "após recarregar a página" |
