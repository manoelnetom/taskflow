# Quickstart: TaskFlow

Roteiro para executar e validar o TaskFlow localmente. Detalhes da API em
[contracts/api-tarefas.md](contracts/api-tarefas.md); modelo em [data-model.md](data-model.md).

## Pré-requisitos

- JDK 21 (recomendado definir `JAVA_HOME` para o JDK 21).
- Node.js 20.19 ou superior e npm.
- Portas 8080 e 5173 livres.
- Maven não precisa estar instalado (o projeto usa `./mvnw`).

## 1. Backend (terminal 1)

```bash
cd backend
./mvnw spring-boot:run
```

Esperado: aplicação iniciada na porta 8080.

Testes automatizados:

```bash
cd backend
./mvnw test
```

Esperado: todos os testes unitários (Service) e de integração (endpoints) passam.

## 2. Frontend (terminal 2)

```bash
cd frontend
npm install     # apenas na primeira vez
npm run dev
```

Esperado: interface disponível em `http://localhost:5173`.

## 3. Validação rápida da API (opcional)

```bash
# Cadastrar → 201
curl -i -X POST http://localhost:8080/api/tarefas \
  -H "Content-Type: application/json" \
  -d '{"titulo":"Estudar para a prova","descricao":"Capítulos 1 a 3"}'

# Título só com espaços → 400
curl -i -X POST http://localhost:8080/api/tarefas \
  -H "Content-Type: application/json" -d '{"titulo":"   "}'

# Listar → 200
curl -i http://localhost:8080/api/tarefas

# Concluir → 200; repetir → 409
curl -i -X PATCH http://localhost:8080/api/tarefas/1/concluir

# Excluir → 204; repetir → 404
curl -i -X DELETE http://localhost:8080/api/tarefas/1
```

## 4. Validação pela interface (critérios de aceitação)

| # | Ação | Resultado esperado |
|---|------|--------------------|
| 1 | Abrir a página sem tarefas | Mensagem de lista vazia; indicadores 0 / 0 / 0 |
| 2 | Cadastrar tarefa com título e descrição | Mensagem de sucesso; tarefa na lista como PENDENTE; Total 1, Pendentes 1 |
| 3 | Cadastrar com título vazio ou só espaços | Mensagem de erro; nada é criado |
| 4 | Cadastrar com título de 101 caracteres | Mensagem de erro de limite |
| 5 | Concluir a tarefa | Mensagem de sucesso; visual de concluída; botão concluir some; Pendentes 0, Concluídas 1 |
| 6 | Excluir e cancelar a confirmação | Nada muda |
| 7 | Excluir e confirmar | Mensagem de sucesso; tarefa some; indicadores atualizados |
| 8 | Parar o backend e tentar cadastrar | Mensagem de erro de comunicação |
| 9 | Reduzir a janela para ~360 px | Página utilizável, sem rolagem horizontal |

## 5. Console do H2 (demonstração)

- Acessar `http://localhost:8080/h2-console`
- JDBC URL: `jdbc:h2:mem:taskflow` · Usuário: `sa` · Senha: (vazia)
- Consulta: `SELECT * FROM tarefa;`

> Os dados ficam em memória: ao reiniciar o backend, a lista volta a ficar vazia.
