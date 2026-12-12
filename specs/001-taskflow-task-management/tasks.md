---

description: "Lista de tarefas de implementação do TaskFlow"
---

# Tasks: TaskFlow — Gerenciamento Pessoal de Tarefas

**Input**: Design documents from `/specs/001-taskflow-task-management/`

**Prerequisites**: plan.md, spec.md, research.md, data-model.md, contracts/api-tarefas.md, quickstart.md

**Tests**: Solicitados pelo usuário no plano — testes unitários do Service e testes de integração
dos endpoints REST. Os testes de cada história são escritos **antes** da implementação e devem
falhar primeiro. Não há testes automatizados do frontend (validação pelo quickstart.md).

**Organization**: tarefas agrupadas por história de usuário. Dentro de cada história, a parte de
**backend vem antes da parte de frontend**, atendendo à diretriz "backend funcional primeiro".

## Format: `[ID] [P?] [Story] Description`

- **[P]**: pode ser executada em paralelo (arquivos diferentes, sem dependência de tarefa pendente)
- **[Story]**: história de usuário da spec.md (US1–US4)
- Caminhos relativos à raiz do repositório

## Path Conventions

- Backend: `backend/src/main/java/br/com/taskflow/`, testes em `backend/src/test/java/br/com/taskflow/`
- Frontend: `frontend/src/`
- Abreviação usada abaixo: `BK = backend/src/main/java/br/com/taskflow`, `BT = backend/src/test/java/br/com/taskflow`

---

## Phase 1: Setup (Shared Infrastructure)

**Purpose**: criar os dois projetos independentes e garantir que iniciam.

- [X] T001 Criar `backend/pom.xml`: parent `org.springframework.boot:spring-boot-starter-parent:4.2.0`, `groupId` `br.com.taskflow`, `artifactId` `taskflow`, propriedade `java.version` = `21`; dependências `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`, `spring-boot-h2console`, `com.h2database:h2` (scope `runtime`) e `spring-boot-starter-webmvc-test` (scope `test`); plugin `spring-boot-maven-plugin`. Sem nenhuma outra dependência
- [X] T002 Gerar o Maven Wrapper em `backend/` (`mvn -N wrapper:wrapper`), produzindo `backend/mvnw`, `backend/mvnw.cmd` e `backend/.mvn/wrapper/maven-wrapper.properties`
- [X] T003 Criar a classe principal `@SpringBootApplication` em `BK/TaskflowApplication.java`
- [X] T004 Criar `backend/src/main/resources/application.properties` com: `server.port=8080`, `spring.datasource.url=jdbc:h2:mem:taskflow`, `spring.datasource.username=sa`, `spring.datasource.password=` (vazio), `spring.jpa.hibernate.ddl-auto=create-drop`, `spring.jpa.open-in-view=false`, `spring.h2.console.enabled=true`, `spring.h2.console.path=/h2-console`; verificar que `./mvnw spring-boot:run` (com JDK 21) inicia na porta 8080
- [X] T005 [P] Criar o projeto frontend em `frontend/` com Vite + React em JavaScript: `frontend/package.json` (dependências `react@19`, `react-dom@19`, `axios@1`; devDependencies `vite@8`, `@vitejs/plugin-react`; scripts `dev`, `build`, `preview`), `frontend/vite.config.js` com `server: { port: 5173, strictPort: true }`, `frontend/index.html` (`lang="pt-BR"`, título "TaskFlow", `<meta name="viewport" content="width=device-width, initial-scale=1">`) e `frontend/src/main.jsx` montando `<App />`; remover arquivos de exemplo do template (logos, `App.css`, contador)
- [X] T006 [P] Criar `.gitignore` na raiz ignorando `backend/target/`, `frontend/node_modules/` e `frontend/dist/`

---

## Phase 2: Foundational (Blocking Prerequisites)

**Purpose**: domínio, persistência, tratamento de erros e CORS usados por todas as histórias.

**⚠️ CRITICAL**: nenhuma história começa antes desta fase terminar.

- [X] T007 [P] Criar o enum `StatusTarefa` com os valores `PENDENTE` e `CONCLUIDA` em `BK/entity/StatusTarefa.java`
- [X] T008 Criar a entidade `Tarefa` em `BK/entity/Tarefa.java`: `@Entity @Table(name = "tarefa")`; `id` `Long` com `@Id @GeneratedValue(strategy = GenerationType.IDENTITY)`; `titulo` `String` com `@Column(nullable = false, length = 100)`; `descricao` `String` com `@Column(length = 500)` (opcional); `status` `StatusTarefa` com `@Enumerated(EnumType.STRING) @Column(nullable = false)`; `dataCriacao` `LocalDateTime` com `@Column(name = "data_criacao", nullable = false, updatable = false)`; construtor `protected` sem argumentos (JPA), construtor público `(titulo, descricao, status, dataCriacao)`, getters para todos os campos e apenas `setStatus` como setter
- [X] T009 Criar `TarefaRepository extends JpaRepository<Tarefa, Long>` com o método `List<Tarefa> findAllByOrderByDataCriacaoDescIdDesc()` em `BK/repository/TarefaRepository.java`
- [X] T010 [P] Criar o record `TarefaResponse(Long id, String titulo, String descricao, StatusTarefa status, LocalDateTime dataCriacao)` com o método estático `de(Tarefa tarefa)` em `BK/dto/TarefaResponse.java`
- [X] T011 [P] Criar as exceções `RuntimeException` `TarefaNaoEncontradaException(Long id)` (mensagem "Tarefa não encontrada.") em `BK/exception/TarefaNaoEncontradaException.java` e `TarefaJaConcluidaException(Long id)` (mensagem "A tarefa já está concluída.") em `BK/exception/TarefaJaConcluidaException.java`
- [X] T012 Criar `GlobalExceptionHandler` (`@RestControllerAdvice`, estendendo `ResponseEntityExceptionHandler` para que JSON malformado e `id` não numérico já retornem 400 como `ProblemDetail`) em `BK/exception/GlobalExceptionHandler.java`: sobrescrever `handleMethodArgumentNotValid` → 400, `title` "Dados inválidos", `detail` "Um ou mais campos estão inválidos.", propriedade `erros` = lista de `{ "campo", "mensagem" }` dos `FieldError`; `@ExceptionHandler(TarefaNaoEncontradaException)` → 404, `title` "Tarefa não encontrada"; `@ExceptionHandler(TarefaJaConcluidaException)` → 409, `title` "Conflito"; `@ExceptionHandler(Exception)` → 500, `title` "Erro interno", `detail` "Ocorreu um erro inesperado." (sem detalhes internos). Formato conforme `contracts/api-tarefas.md`
- [X] T013 [P] Criar `CorsConfig` (`@Configuration` implementando `WebMvcConfigurer`) liberando `/api/**` para a origem `http://localhost:5173` e os métodos `GET`, `POST`, `PATCH`, `DELETE` em `BK/config/CorsConfig.java`

**Checkpoint**: backend inicia; tabela `tarefa` visível em `http://localhost:8080/h2-console` (`jdbc:h2:mem:taskflow`, usuário `sa`).

---

## Phase 3: User Story 1 - Cadastrar e visualizar tarefas (Priority: P1) 🎯 MVP

**Goal**: cadastrar tarefas válidas, recusar inválidas e listar todas (F01, F02).

**Independent Test**: com o sistema vazio, ver a mensagem de lista vazia; cadastrar uma tarefa
válida e vê-la na lista como PENDENTE; tentar cadastrar título vazio/só espaços/101 caracteres e
receber mensagem de erro.

### Tests for User Story 1 ⚠️

> Escrever primeiro e confirmar que falham.

- [X] T014 [P] [US1] Criar `TarefaServiceTest` (JUnit 5 + `@ExtendWith(MockitoExtension.class)`, `@Mock TarefaRepository`, `@InjectMocks TarefaService`) em `BT/service/TarefaServiceTest.java` com os testes: `criarDeveSalvarComStatusPendenteEDataCriacao` (usar `ArgumentCaptor<Tarefa>` e verificar `status == PENDENTE`, `dataCriacao != null`, título e descrição recebidos) e `listarDeveRetornarTarefasDoRepositorioNaOrdem` (mock de `findAllByOrderByDataCriacaoDescIdDesc`)
- [X] T015 [P] [US1] Criar `TarefaControllerIntegrationTest` (`@SpringBootTest`, `@AutoConfigureMockMvc` do pacote `org.springframework.boot.webmvc.test.autoconfigure`, `MockMvc` injetado, `repository.deleteAll()` em `@BeforeEach`) em `BT/controller/TarefaControllerIntegrationTest.java` com os testes: POST válido → 201, cabeçalho `Location` `/api/tarefas/{id}`, `status` `PENDENTE`, `dataCriacao` presente; POST com `"titulo":"   "` → 400 e `erros[0].campo == "titulo"`; POST sem `titulo` → 400; POST com título de 101 caracteres → 400; POST com título de exatamente 100 caracteres e descrição de exatamente 500 → 201; POST com descrição de 501 caracteres → 400; POST com `"titulo":"  Estudar  "` → título salvo `"Estudar"`; POST com `"descricao":"   "` → `descricao` nula; POST com `"status":"CONCLUIDA"` no corpo → criada como `PENDENTE`; POST com JSON malformado → 400; dois POSTs com o mesmo título → ambos 201 com `id` diferentes; GET sem tarefas → 200 e `[]`; GET após dois cadastros → a mais recente primeiro

### Implementation for User Story 1 — Backend

- [X] T016 [P] [US1] Criar o record `TarefaRequest(String titulo, String descricao)` em `BK/dto/TarefaRequest.java` com `titulo` anotado `@NotBlank(message = "O título é obrigatório.")` e `@Size(max = 100, message = "O título deve ter no máximo 100 caracteres.")`, `descricao` anotada `@Size(max = 500, message = "A descrição deve ter no máximo 500 caracteres.")`; construtor compacto: `titulo = titulo == null ? null : titulo.strip()` e `descricao = (descricao == null || descricao.isBlank()) ? null : descricao.strip()`
- [X] T017 [US1] Criar `TarefaService` (`@Service`, injeção por construtor de `TarefaRepository`) em `BK/service/TarefaService.java` com `TarefaResponse criar(TarefaRequest request)` (cria `new Tarefa(titulo, descricao, StatusTarefa.PENDENTE, LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS))` — data sem frações de segundo, no formato `2026-12-11T14:30:00` do contrato —, salva e converte) e `List<TarefaResponse> listar()` (usa `findAllByOrderByDataCriacaoDescIdDesc`); `@Transactional` em `criar` e `@Transactional(readOnly = true)` em `listar`
- [X] T018 [US1] Criar `TarefaController` (`@RestController @RequestMapping("/api/tarefas")`, injeção por construtor de `TarefaService`) em `BK/controller/TarefaController.java` com `@PostMapping` recebendo `@Valid @RequestBody TarefaRequest` e retornando `ResponseEntity.created(URI.create("/api/tarefas/" + id)).body(response)`, e `@GetMapping` retornando `List<TarefaResponse>` (200)
- [X] T019 [US1] Executar `./mvnw test` em `backend/` e confirmar que T014 e T015 passam; validar com `curl` apenas os comandos de cadastro (POST) e listagem (GET) da seção 3 de `specs/001-taskflow-task-management/quickstart.md` (PATCH e DELETE só existem a partir da US2/US3)

### Implementation for User Story 1 — Frontend

- [X] T020 [P] [US1] Criar `frontend/src/services/tarefaService.js`: `const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api"`; instância `axios.create({ baseURL: API_URL })`; funções exportadas `listarTarefas()`, `criarTarefa({ titulo, descricao })`, `concluirTarefa(id)` (`PATCH /tarefas/{id}/concluir`) e `excluirTarefa(id)` (`DELETE /tarefas/{id}`), cada uma retornando `response.data`; função `extrairMensagemErro(error)` que retorna, nesta ordem: as mensagens de `error.response.data.erros` unidas por " ", ou `error.response.data.detail`, ou "Não foi possível conectar ao servidor." quando não houver `error.response`
- [X] T021 [P] [US1] Criar `frontend/src/components/Mensagem.jsx`: props `{ tipo, texto, onFechar }` (`tipo` = `"sucesso"` ou `"erro"`); não renderiza nada sem `texto`; usa classe `mensagem mensagem--{tipo}`, `role="alert"` e botão "×" que chama `onFechar`
- [X] T022 [P] [US1] Criar `frontend/src/components/TarefaForm.jsx`: campos controlados "Título" (`input`) e "Descrição (opcional)" (`textarea`) com `useState`; sem `required`/`maxLength` (a validação e as mensagens vêm da API); props `{ onCriar, enviando }`; no submit chama `await onCriar({ titulo, descricao })` e limpa os campos somente se retornar `true`; botão "Adicionar" com `disabled={enviando}`
- [X] T023 [P] [US1] Criar `frontend/src/components/TarefaItem.jsx`: props `{ tarefa }`; exibe `#id`, título, descrição (se houver), rótulo de status ("Pendente"/"Concluída") e data de criação formatada com `new Date(tarefa.dataCriacao).toLocaleString("pt-BR")`; elemento raiz com classe `tarefa` e, se `status === "CONCLUIDA"`, também `tarefa--concluida`
- [X] T024 [US1] Criar `frontend/src/components/TarefaLista.jsx`: props `{ tarefas }`; se a lista estiver vazia, exibe "Nenhuma tarefa cadastrada até o momento."; senão, `<ul>` com um `TarefaItem` por tarefa (`key={tarefa.id}`)
- [X] T025 [US1] Criar `frontend/src/pages/TarefasPage.jsx`: estados `tarefas`, `carregando`, `enviando` e `mensagem` (`{ tipo, texto }` ou `null`) com `useState`; função `carregarTarefas({ exibirErro = true } = {})` (`useCallback`) chamada em `useEffect` na montagem: em sucesso substitui `tarefas`; em falha **mantém a lista atual** (nunca a esvazia) e, se `exibirErro`, exibe `extrairMensagemErro(error)`; `carregando` fica `true` só durante a primeira carga; `handleCriar` faz `setEnviando(true)` antes da requisição e `setEnviando(false)` em `finally`, chama `criarTarefa`, exibe "Tarefa cadastrada com sucesso.", recarrega a lista e retorna `true`, ou exibe `extrairMensagemErro(error)` e retorna `false`; `enviando` é repassado ao formulário e à lista para desabilitar todos os botões de ação durante qualquer operação; renderiza `Mensagem`, `TarefaForm` e, enquanto `carregando`, o texto "Carregando tarefas..." no lugar de `TarefaLista`
- [X] T026 [US1] Criar `frontend/src/App.jsx` com cabeçalho "TaskFlow" e `<TarefasPage />`, e importar `./index.css` em `frontend/src/main.jsx`
- [X] T027 [US1] Criar `frontend/src/index.css` com CSS simples: `box-sizing: border-box`; conteúdo centralizado com `max-width: 720px`; estilos de formulário, botões, lista e cartão `.tarefa`; `.tarefa--concluida` com título riscado e opacidade reduzida; rótulos de status com cores distintas para pendente e concluída; `.mensagem--sucesso` (verde) e `.mensagem--erro` (vermelho); `@media (max-width: 480px)` ajustando espaçamentos para não haver rolagem horizontal em 360 px

**Checkpoint**: com backend e frontend em execução, cadastrar e listar funcionam pela interface (MVP).

---

## Phase 4: User Story 2 - Concluir tarefa (Priority: P2)

**Goal**: marcar tarefa pendente como CONCLUIDA, com persistência (F03).

**Independent Test**: cadastrar uma tarefa, concluí-la, recarregar a página e ver o status
CONCLUIDA; tentar concluir de novo via API e receber 409.

### Tests for User Story 2 ⚠️

- [X] T028 [P] [US2] Adicionar a `BT/service/TarefaServiceTest.java` os testes: `concluirDeveAlterarStatusParaConcluida`, `concluirTarefaJaConcluidaDeveLancarExcecao` (`TarefaJaConcluidaException`, sem chamar `save`) e `concluirTarefaInexistenteDeveLancarExcecao` (`TarefaNaoEncontradaException`, `findById` retornando `Optional.empty()`)
- [X] T029 [P] [US2] Adicionar a `BT/controller/TarefaControllerIntegrationTest.java` os testes: PATCH `/api/tarefas/{id}/concluir` de tarefa pendente → 200 e `status` `CONCLUIDA`, e GET seguinte reflete a mudança; PATCH repetido → 409; PATCH com id inexistente (`999999`) → 404; PATCH com id `abc` → 400

### Implementation for User Story 2 — Backend

- [X] T030 [US2] Adicionar `TarefaResponse concluir(Long id)` (`@Transactional`) em `BK/service/TarefaService.java`: busca por `findById` ou lança `TarefaNaoEncontradaException`; se `status == CONCLUIDA` lança `TarefaJaConcluidaException`; senão `setStatus(StatusTarefa.CONCLUIDA)`, salva e converte. Extrair a busca em um método privado `buscarPorId(Long id)` para reuso na exclusão
- [X] T031 [US2] Adicionar `@PatchMapping("/{id}/concluir")` retornando `TarefaResponse` (200) em `BK/controller/TarefaController.java`
- [X] T032 [US2] Executar `./mvnw test` em `backend/` e confirmar que todos os testes passam

### Implementation for User Story 2 — Frontend

- [X] T033 [US2] Em `frontend/src/components/TarefaItem.jsx`, adicionar as props `onConcluir` e `desabilitado` e o botão "Concluir", exibido somente quando `status === "PENDENTE"`, com `disabled={desabilitado}`, chamando `onConcluir(tarefa.id)`; repassar `onConcluir` e `desabilitado={enviando}` por `frontend/src/components/TarefaLista.jsx`
- [X] T034 [US2] Em `frontend/src/pages/TarefasPage.jsx`, criar `handleConcluir(id)`: `setEnviando(true)` antes e `setEnviando(false)` em `finally`; chama `concluirTarefa`, exibe "Tarefa concluída com sucesso." e recarrega a lista; em erro, exibe `extrairMensagemErro(error)` e recarrega com `carregarTarefas({ exibirErro: false })` para não sobrescrever a mensagem original (cenário de tarefa não encontrada)

**Checkpoint**: US1 e US2 funcionam pela interface e pela API.

---

## Phase 5: User Story 3 - Excluir tarefa (Priority: P3)

**Goal**: excluir definitivamente uma tarefa, após confirmação (F04, FR-016a).

**Independent Test**: cadastrar uma tarefa, excluir cancelando a confirmação (nada muda), excluir
confirmando (some da lista e não volta após recarregar).

### Tests for User Story 3 ⚠️

- [X] T035 [P] [US3] Adicionar a `BT/service/TarefaServiceTest.java` os testes: `excluirDeveRemoverTarefaExistente` (verifica `repository.delete(tarefa)`) e `excluirTarefaInexistenteDeveLancarExcecao` (`TarefaNaoEncontradaException`, sem chamar `delete`)
- [X] T036 [P] [US3] Adicionar a `BT/controller/TarefaControllerIntegrationTest.java` os testes: DELETE `/api/tarefas/{id}` existente → 204 e GET seguinte não contém a tarefa; DELETE repetido → 404; DELETE com id `abc` → 400; DELETE de tarefa concluída → 204

### Implementation for User Story 3 — Backend

- [X] T037 [US3] Adicionar `void excluir(Long id)` (`@Transactional`) em `BK/service/TarefaService.java`, usando `buscarPorId(id)` e `repository.delete(tarefa)`
- [X] T038 [US3] Adicionar `@DeleteMapping("/{id}")` retornando `ResponseEntity.noContent().build()` (204) em `BK/controller/TarefaController.java`
- [X] T039 [US3] Executar `./mvnw test` em `backend/` e confirmar que todos os testes passam

### Implementation for User Story 3 — Frontend

- [X] T040 [US3] Em `frontend/src/components/TarefaItem.jsx`, adicionar a prop `onExcluir` e o botão "Excluir" (para qualquer status), com `disabled={desabilitado}`, chamando `onExcluir(tarefa)`; repassar `onExcluir` por `frontend/src/components/TarefaLista.jsx`
- [X] T041 [US3] Em `frontend/src/pages/TarefasPage.jsx`, criar `handleExcluir(tarefa)`: se `window.confirm(`Excluir a tarefa "${tarefa.titulo}"? Esta ação não pode ser desfeita.`)` for falso, não faz nada; senão faz `setEnviando(true)` (e `setEnviando(false)` em `finally`), chama `excluirTarefa`, exibe "Tarefa excluída com sucesso." e recarrega a lista; em erro, exibe `extrairMensagemErro(error)` e recarrega com `carregarTarefas({ exibirErro: false })`

**Checkpoint**: todas as operações da API estão disponíveis pela interface.

---

## Phase 6: User Story 4 - Acompanhar indicadores (Priority: P4)

**Goal**: exibir Total, Pendentes e Concluídas sempre coerentes com a lista (F05).

**Independent Test**: após cada cadastro, conclusão e exclusão, os três indicadores mudam sem
recarregar a página e Total = Pendentes + Concluídas.

### Implementation for User Story 4 — Frontend

> Sem tarefas de backend: os indicadores são derivados da lista (research.md, R7).

- [X] T042 [P] [US4] Criar `frontend/src/components/Indicadores.jsx`: prop `{ tarefas }`; calcula `total = tarefas.length`, `pendentes` (status `PENDENTE`) e `concluidas` (status `CONCLUIDA`); renderiza três cartões com os rótulos "Total", "Pendentes" e "Concluídas"
- [X] T043 [US4] Renderizar `<Indicadores tarefas={tarefas} />` acima do formulário em `frontend/src/pages/TarefasPage.jsx`
- [X] T044 [US4] Adicionar a `frontend/src/index.css` o estilo dos indicadores: grade de 3 colunas, mantendo as 3 colunas legíveis em 360 px de largura

**Checkpoint**: todas as histórias funcionam de forma integrada.

---

## Phase 7: Polish & Cross-Cutting Concerns

- [X] T045 [P] Criar `README.md` na raiz com: descrição do TaskFlow, pré-requisitos (JDK 21, Node.js ≥ 20.19), comandos para executar backend (`cd backend && ./mvnw spring-boot:run`), testes (`./mvnw test`) e frontend (`cd frontend && npm install && npm run dev`), tabela dos 4 endpoints, acesso ao console H2 e o aviso de que os dados são apagados ao reiniciar o backend
- [X] T046 Revisar `backend/` e `frontend/src/` contra a Constituição: nenhuma regra de negócio no Controller, nenhum código morto ou comentado, sem duplicação, métodos pequenos, nenhuma funcionalidade fora da spec
- [X] T047 Executar `./mvnw test` em `backend/` e `npm run build` em `frontend/`, ambos sem erros
- [X] T048 Executar a validação completa de `specs/001-taskflow-task-management/quickstart.md` (seções 3, 4 e 5) e corrigir qualquer divergência

---

## Dependencies & Execution Order

### Phase Dependencies

- **Setup (Phase 1)**: sem dependências.
- **Foundational (Phase 2)**: depende do Setup (backend); bloqueia todas as histórias.
- **US1 (Phase 3)**: depende da Phase 2. É o MVP.
- **US2 (Phase 4) e US3 (Phase 5)**: dependem da Phase 2 no backend; no frontend dependem de
  `TarefaItem`, `TarefaLista` e `TarefasPage` criados na US1.
- **US4 (Phase 6)**: depende da US1 (lista de tarefas na página).
- **Polish (Phase 7)**: depende de todas as histórias.

### Within Each User Story

- Testes (T014/T015, T028/T029, T035/T036) antes da implementação, e devem falhar primeiro.
- DTO → Service → Controller → `./mvnw test` → frontend.
- Mesmos arquivos de teste e `TarefaService`/`TarefaController` são compartilhados entre US1–US3:
  as histórias de backend devem ser feitas em sequência (US1 → US2 → US3).

### Parallel Opportunities

- Phase 1: T005 e T006 em paralelo com T001–T004.
- Phase 2: T007, T010, T011 e T013 em paralelo; T008 depois de T007; T009 depois de T008; T012
  depois de T011.
- US1: T014, T015 e T016 em paralelo; T020, T021, T022 e T023 em paralelo (frontend).
- US2: T028 e T029 em paralelo. US3: T035 e T036 em paralelo. US4: T042 em paralelo com a US3.

---

## Parallel Example: User Story 1

```bash
# Testes e DTO de US1 juntos:
Task: "T014 TarefaServiceTest em backend/src/test/java/br/com/taskflow/service/TarefaServiceTest.java"
Task: "T015 TarefaControllerIntegrationTest em backend/src/test/java/br/com/taskflow/controller/TarefaControllerIntegrationTest.java"
Task: "T016 TarefaRequest em backend/src/main/java/br/com/taskflow/dto/TarefaRequest.java"

# Componentes de frontend de US1 juntos:
Task: "T020 frontend/src/services/tarefaService.js"
Task: "T021 frontend/src/components/Mensagem.jsx"
Task: "T022 frontend/src/components/TarefaForm.jsx"
Task: "T023 frontend/src/components/TarefaItem.jsx"
```

---

## Implementation Strategy

### Backend primeiro (diretriz do usuário)

1. Phase 1 (T001–T004, T006) e Phase 2 completas.
2. Partes **backend** de US1, US2 e US3 em sequência: T014–T019, T028–T032, T035–T039.
3. **Validar** a API inteira com `./mvnw test` e os `curl` do quickstart (seção 3).
4. Depois, as partes **frontend** (T005 pode ser feita a qualquer momento, pois não depende do backend): T020–T027, T033–T034, T040–T041, T042–T044.
5. Phase 7.

### MVP First (User Story 1 Only)

1. Setup + Foundational.
2. US1 completa (backend + frontend): T014–T027.
3. **Parar e validar**: cadastrar e listar pela interface.

### Incremental Delivery

US1 (MVP) → US2 (concluir) → US3 (excluir) → US4 (indicadores) → Polish; cada etapa termina com
a aplicação executável.

---

## Notes

- [P] = arquivos diferentes, sem dependências pendentes.
- Não adicionar nada além do descrito aqui e na spec (Constituição, Princípio X).
- Executar com `JAVA_HOME` apontando para o JDK 21.
- O projeto não é um repositório git; se for inicializado, fazer commit ao fim de cada fase.

---

## Phase 8: Convergence

- [X] T049 Sobrescrever `handleHttpMessageNotReadable` e `handleTypeMismatch` em `backend/src/main/java/br/com/taskflow/exception/GlobalExceptionHandler.java` para retornar 400 com mensagens em português (`title` "Requisição inválida"; `detail` "O corpo da requisição não é um JSON válido." e "Identificador inválido: deve ser um número inteiro.", respectivamente) e adicionar asserções de `$.title` aos testes de JSON malformado e id `abc` em `backend/src/test/java/br/com/taskflow/controller/TarefaControllerIntegrationTest.java` per plan: R5 (partial)
- [X] T050 Remover `"type": "about:blank"` do exemplo de erro em `specs/001-taskflow-task-management/contracts/api-tarefas.md` para refletir a resposta real da API per contracts/api-tarefas.md (partial)
