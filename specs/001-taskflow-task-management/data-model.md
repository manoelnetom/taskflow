# Data Model: TaskFlow

**Fase 1 do plano** | **Data**: 2026-12-11

## Entidade `Tarefa`

Tabela: `tarefa` (gerada pelo JPA no H2 em memória).

| Campo | Tipo Java | Coluna | Restrições | Origem |
|-------|-----------|--------|------------|--------|
| `id` | `Long` | `id` (PK) | gerado automaticamente (`IDENTITY`) | FR-004 |
| `titulo` | `String` | `titulo` | `NOT NULL`, até 100 caracteres | FR-001, FR-002, FR-003 |
| `descricao` | `String` | `descricao` | opcional (nulo), até 500 caracteres | FR-001, FR-003 |
| `status` | `StatusTarefa` (enum) | `status` | `NOT NULL`, gravado como texto (`EnumType.STRING`) | FR-005, FR-012 |
| `dataCriacao` | `LocalDateTime` | `data_criacao` | `NOT NULL`, não atualizável | FR-006 |

### Regras de validação (entrada da API)

Aplicadas no DTO `TarefaRequest` antes de chegar ao Service:

- `titulo`: espaços das extremidades removidos; obrigatório, não pode ficar vazio (`@NotBlank`);
  máximo de 100 caracteres (`@Size`).
- `descricao`: espaços das extremidades removidos; se ficar vazia, vira `null`; máximo de 500
  caracteres (`@Size`).
- `id`, `status` e `dataCriacao` **não** são aceitos na entrada: são sempre definidos pelo sistema.
- Títulos repetidos são permitidos (FR-004a); não há restrição de unicidade além do `id`.

## Enum `StatusTarefa`

| Valor | Significado |
|-------|-------------|
| `PENDENTE` | Tarefa criada e ainda não realizada (valor inicial). |
| `CONCLUIDA` | Tarefa marcada como realizada pelo usuário. |

### Transições de estado

```text
          cadastrar                concluir
  (nova) ───────────► PENDENTE ───────────► CONCLUIDA
                          │                     │
                          │ excluir             │ excluir
                          ▼                     ▼
                     (removida definitivamente do banco)
```

- `PENDENTE → CONCLUIDA`: permitida (FR-012).
- `CONCLUIDA → CONCLUIDA`: recusada com 409 (FR-014).
- `CONCLUIDA → PENDENTE`: não existe (reabertura fora do escopo).
- Exclusão: permitida em qualquer estado (FR-015) e definitiva (FR-016).

## DTOs

| DTO | Uso | Campos |
|-----|-----|--------|
| `TarefaRequest` (record) | corpo do `POST /api/tarefas` | `titulo`, `descricao` |
| `TarefaResponse` (record) | resposta de `POST`, `GET` e `PATCH` | `id`, `titulo`, `descricao`, `status`, `dataCriacao` |

A conversão Entity ↔ DTO é feita por métodos estáticos simples (`TarefaResponse.de(Tarefa)`),
sem bibliotecas de mapeamento.

## Indicadores (derivados, não persistidos)

Calculados no frontend a partir da lista de tarefas:

- **Total** = quantidade de tarefas na lista.
- **Pendentes** = quantidade com `status = PENDENTE`.
- **Concluídas** = quantidade com `status = CONCLUIDA`.

Invariante: Total = Pendentes + Concluídas (SC-004).
