# Research: TaskFlow — Gerenciamento Pessoal de Tarefas

**Fase 0 do plano** | **Data**: 2026-12-11

As tecnologias principais foram definidas pelo usuário. Esta pesquisa resolve as decisões
complementares necessárias para implementá-las de forma simples e coerente com a Constituição.
Não restam itens "NEEDS CLARIFICATION".

## R1. Versões das tecnologias

- **Decision**: Java 21 (`maven.compiler.release=21`), Spring Boot **4.2.0** (última versão estável
  da linha 4.x no Maven Central em 2026-12-11), Maven com wrapper (`mvnw`), React 19, Vite 8,
  Axios 1.x, Node.js ≥ 20.19.
- **Rationale**: versões estáveis mais recentes das tecnologias exigidas; o wrapper Maven reduz
  dependências de instalação (Constituição — execução com poucos comandos).
- **Alternatives considered**: Spring Boot 4.0.x/4.1.x (mais antigos, sem ganho); Gradle (não
  solicitado).
- **Observação de ambiente**: a máquina possui JDK 21 (Temurin) e JDK 26 como padrão. O build usa
  `release 21`; recomenda-se executar com `JAVA_HOME` apontando para o JDK 21.

## R2. Módulos do Spring Boot 4

- **Decision**: usar os starters modulares do Boot 4:
  `spring-boot-starter-webmvc`, `spring-boot-starter-data-jpa`, `spring-boot-starter-validation`,
  `spring-boot-h2console`, `com.h2database:h2` (runtime) e, para testes,
  `spring-boot-starter-webmvc-test` (traz JUnit 5, Mockito, AssertJ e MockMvc).
- **Rationale**: no Boot 4 a auto-configuração foi dividida em módulos; o console do H2 e o suporte
  de teste do MockMvc ficam em módulos próprios e precisam ser declarados explicitamente.
- **Alternatives considered**: `spring-boot-starter-web` (nome legado da linha 3.x).

## R3. Banco H2 em memória e console

- **Decision**: URL fixa `jdbc:h2:mem:taskflow`, `spring.jpa.hibernate.ddl-auto=create-drop`,
  console habilitado em `/h2-console` (`spring.h2.console.enabled=true`).
- **Rationale**: exigência do usuário; zero instalação; console útil para demonstração.
- **Consequência aceita**: os dados são perdidos ao reiniciar o backend. O critério SC-005 da
  especificação foi ajustado para "após recarregar a página" (ver plan.md — Complexity Tracking).
- **Alternatives considered**: H2 em arquivo (persistiria entre reinícios, mas contraria a
  exigência explícita de execução em memória).

## R4. Validação e normalização da entrada

- **Decision**: DTO de entrada como `record TarefaRequest(String titulo, String descricao)` com
  `@NotBlank` e `@Size(max = 100)` em `titulo` e `@Size(max = 500)` em `descricao`. O construtor
  compacto do record remove espaços das extremidades (`strip()`) e converte descrição em branco
  para `null` antes da validação.
- **Rationale**: atende a FR-002/FR-003 e ao caso de borda "limite vale após remover espaços" sem
  código extra no Controller; a validação ocorre via `@Valid` no Controller (Constituição V).
- **Alternatives considered**: normalizar no Service (o `@Size` rejeitaria títulos válidos com
  espaços extras antes de chegar ao Service); validador customizado (abstração desnecessária).

## R5. Formato de erro padronizado

- **Decision**: usar `ProblemDetail` (RFC 9457), nativo do Spring, gerado por um único
  `@RestControllerAdvice`. Erros de validação incluem a propriedade `erros` com a lista
  `{ campo, mensagem }`. Mensagens em português.
- **Rationale**: padrão nativo, sem classes de erro próprias; formato único em toda a API
  (Constituição VI).
- **Alternatives considered**: classe `ErroResponse` própria (duplicaria o que o framework oferece).

## R6. Códigos de status

- **Decision**: `POST` → 201 (+ cabeçalho `Location`); `GET` → 200; `PATCH .../concluir` → 200 com
  a tarefa atualizada; `DELETE` → 204; dados inválidos, JSON malformado ou `id` não numérico → 400;
  tarefa inexistente → 404; concluir tarefa já concluída → **409 Conflict**; erro inesperado → 500.
- **Rationale**: 409 descreve com precisão um conflito com o estado atual do recurso (FR-014),
  diferenciando-o de dados de entrada inválidos (400).
- **Alternatives considered**: 400 para tarefa já concluída (mistura erro de entrada com erro de
  estado); 200 idempotente sem erro (contraria FR-014).

## R7. Indicadores (F05)

- **Decision**: calculados no frontend a partir da lista retornada por `GET /api/tarefas`.
- **Rationale**: a listagem já retorna todas as tarefas (sem paginação); um endpoint extra seria
  funcionalidade não solicitada. Como a lista é recarregada após cada operação, os indicadores
  sempre refletem o banco (FR-019, SC-004).
- **Alternatives considered**: `GET /api/tarefas/indicadores` (endpoint não previsto pelo usuário).

## R8. Atualização da interface após operações

- **Decision**: após cada cadastro, conclusão ou exclusão bem-sucedida, o frontend recarrega a
  lista com `GET /api/tarefas`. Estado com `useState`/`useEffect` na página principal, passado aos
  componentes por props.
- **Rationale**: fonte única da verdade (backend), sem lógica de sincronização; sem Redux nem
  Context API (restrições do usuário).
- **Alternatives considered**: atualização otimista do estado local (mais código, risco de
  divergência).

## R9. CORS e URL da API

- **Decision**: classe `CorsConfig` (`WebMvcConfigurer`) liberando `http://localhost:5173` em
  `/api/**` para `GET`, `POST`, `PATCH` e `DELETE`. No frontend, `src/services/tarefaService.js`
  cria uma instância Axios com `baseURL` centralizada (`VITE_API_URL`, padrão
  `http://localhost:8080/api`).
- **Rationale**: configuração global em um só lugar; URL da API em um único arquivo.
- **Alternatives considered**: `@CrossOrigin` no Controller (mistura configuração com endpoint);
  proxy do Vite (dispensaria CORS, mas o usuário pediu CORS explicitamente).

## R10. Confirmação de exclusão e duplo envio

- **Decision**: `window.confirm` antes do `DELETE`; botão "Adicionar" desabilitado enquanto a
  requisição de cadastro está em andamento.
- **Rationale**: atende FR-016a e o caso de borda de duplo clique sem bibliotecas nem modais.
- **Alternatives considered**: modal próprio (mais código sem ganho funcional).

## R11. Estratégia de testes

- **Decision**:
  - **Unitários** (`TarefaServiceTest`): JUnit 5 + Mockito, repositório simulado. Cobrem criação
    com status PENDENTE e data preenchida, listagem, conclusão, conclusão de tarefa já concluída
    (exceção), conclusão/exclusão de tarefa inexistente (exceção) e exclusão.
  - **Integração** (`TarefaControllerIntegrationTest`): `@SpringBootTest` + `@AutoConfigureMockMvc` com H2,
    cobrindo cada endpoint no caminho de sucesso e nos erros 400, 404 e 409.
  - Execução: `./mvnw test` (um comando, Constituição VIII).
- **Rationale**: atende ao pedido do usuário (Service + endpoints) com o mínimo de infraestrutura.
- **Alternatives considered**: testes automatizados do frontend (não solicitados; validação da
  interface feita pelo roteiro do quickstart.md).

## R12. Ordenação da listagem

- **Decision**: método derivado `findAllByOrderByDataCriacaoDescIdDesc()` no repositório.
- **Rationale**: atende FR-011 sem consulta manual; o desempate por `id` garante ordem estável
  quando duas tarefas têm a mesma data de criação.
