# Contrato da API REST — Tarefas

**Base URL**: `http://localhost:8080/api`
**Formato**: JSON (`Content-Type: application/json`), datas em ISO-8601 sem fuso
(`2026-12-11T14:30:00`).
**CORS**: origem permitida `http://localhost:5173`.

## Recurso `Tarefa` (resposta)

```json
{
  "id": 1,
  "titulo": "Estudar para a prova",
  "descricao": "Capítulos 1 a 3",
  "status": "PENDENTE",
  "dataCriacao": "2026-12-11T14:30:00"
}
```

`descricao` pode ser `null`. `status` ∈ `PENDENTE`, `CONCLUIDA`.

## Formato de erro (todas as respostas 4xx/5xx)

`Content-Type: application/problem+json` (RFC 9457):

```json
{
  "title": "Dados inválidos",
  "status": 400,
  "detail": "Um ou mais campos estão inválidos.",
  "erros": [
    { "campo": "titulo", "mensagem": "O título é obrigatório." }
  ]
}
```

A propriedade `erros` aparece apenas em erros de validação de campos.

---

## POST `/api/tarefas` — Cadastrar tarefa (F01)

**Corpo**:

```json
{ "titulo": "Estudar para a prova", "descricao": "Capítulos 1 a 3" }
```

| Situação | Status | Corpo |
|----------|--------|-------|
| Tarefa criada | `201 Created` + cabeçalho `Location: /api/tarefas/{id}` | Tarefa com `status = PENDENTE` |
| Título ausente, vazio ou só espaços | `400 Bad Request` | Erro com `erros[campo=titulo]` |
| Título > 100 ou descrição > 500 caracteres | `400 Bad Request` | Erro com o campo correspondente |
| JSON malformado | `400 Bad Request` | Erro sem `erros` |

Campos `id`, `status` e `dataCriacao` enviados no corpo são ignorados.

## GET `/api/tarefas` — Listar tarefas (F02)

| Situação | Status | Corpo |
|----------|--------|-------|
| Sempre | `200 OK` | Array de tarefas, da mais recente para a mais antiga; `[]` se não houver |

Sem paginação, filtros ou parâmetros.

## PATCH `/api/tarefas/{id}/concluir` — Concluir tarefa (F03)

Sem corpo.

| Situação | Status | Corpo |
|----------|--------|-------|
| Tarefa pendente concluída | `200 OK` | Tarefa com `status = CONCLUIDA` |
| `id` não numérico | `400 Bad Request` | Erro |
| Tarefa inexistente | `404 Not Found` | Erro "Tarefa não encontrada" |
| Tarefa já concluída | `409 Conflict` | Erro "A tarefa já está concluída" |

## DELETE `/api/tarefas/{id}` — Excluir tarefa (F04)

| Situação | Status | Corpo |
|----------|--------|-------|
| Tarefa excluída definitivamente | `204 No Content` | — |
| `id` não numérico | `400 Bad Request` | Erro |
| Tarefa inexistente | `404 Not Found` | Erro "Tarefa não encontrada" |

## Erro inesperado (qualquer endpoint)

`500 Internal Server Error` com mensagem genérica, sem expor detalhes internos.

## Fora do contrato

- Console do H2 em `http://localhost:8080/h2-console` (apenas para demonstração; não faz parte da
  API consumida pelo frontend).
