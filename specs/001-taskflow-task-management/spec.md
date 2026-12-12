# Feature Specification: TaskFlow — Gerenciamento Pessoal de Tarefas

**Feature Branch**: `001-taskflow-task-management`

**Created**: 2026-12-11

**Status**: Draft

**Input**: User description: "Desenvolva o TaskFlow, uma aplicação Web simples para gerenciamento
pessoal de tarefas: cadastrar (F01), listar (F02), concluir (F03) e excluir (F04) tarefas, e exibir
indicadores de total, pendentes e concluídas (F05), em uma única página principal, com mensagens de
sucesso e erro."

## Clarifications

### Session 2026-12-11

- Q: Antes de excluir definitivamente uma tarefa, a interface deve pedir confirmação ao usuário? → A: Sim, uma confirmação simples; se o usuário cancelar, nada é alterado.
- Q: O sistema deve aceitar duas tarefas com o mesmo título? → A: Sim; títulos repetidos são permitidos e cada tarefa é distinguida pelo identificador.

## User Scenarios & Testing *(mandatory)*

### User Story 1 - Cadastrar e visualizar tarefas (Priority: P1)

O usuário acessa a página principal, preenche um formulário com o título (obrigatório) e,
opcionalmente, uma descrição, e confirma o cadastro. A nova tarefa aparece imediatamente na lista
com identificador, título, descrição, status PENDENTE e data de criação. Quando ainda não há
tarefas, a lista exibe uma mensagem informativa.

**Why this priority**: cadastrar e ver tarefas é o núcleo do sistema; sem isso nenhuma outra
funcionalidade tem valor. Sozinha, esta história já constitui um MVP utilizável.

**Independent Test**: com o sistema vazio, verificar a mensagem de lista vazia; cadastrar uma
tarefa válida e confirmar que ela aparece na lista com todos os campos e status PENDENTE; tentar
cadastrar dados inválidos e confirmar que são recusados com mensagem de erro.

**Acceptance Scenarios**:

1. **Given** que não existem tarefas cadastradas, **When** o usuário abre a página principal,
   **Then** a lista exibe uma mensagem informando que não há tarefas.
2. **Given** a página principal aberta, **When** o usuário informa o título "Estudar para a prova"
   e a descrição "Capítulos 1 a 3" e confirma, **Then** a tarefa é registrada com identificador
   gerado automaticamente, status PENDENTE e data de criação atual, aparece na lista e uma mensagem
   de sucesso é exibida.
3. **Given** a página principal aberta, **When** o usuário informa apenas o título e confirma,
   **Then** a tarefa é registrada sem descrição.
4. **Given** a página principal aberta, **When** o usuário tenta cadastrar com título vazio ou
   contendo somente espaços, **Then** o cadastro é recusado, nenhuma tarefa é criada e uma mensagem
   de erro indica que o título é obrigatório.
5. **Given** a página principal aberta, **When** o usuário tenta cadastrar com título acima de 100
   caracteres ou descrição acima de 500 caracteres, **Then** o cadastro é recusado e uma mensagem de
   erro indica o limite excedido.
6. **Given** que existem tarefas pendentes e concluídas, **When** o usuário visualiza a lista,
   **Then** consegue distinguir visualmente as pendentes das concluídas.

---

### User Story 2 - Concluir tarefa (Priority: P2)

O usuário marca uma tarefa pendente como concluída diretamente na lista. O status passa a
CONCLUIDA, a alteração é mantida mesmo após recarregar a página, e a tarefa passa a ser exibida
como concluída.

**Why this priority**: acompanhar o progresso (pendente → concluída) é o principal valor depois de
registrar tarefas.

**Independent Test**: cadastrar uma tarefa, concluí-la, recarregar a página e verificar que o
status permanece CONCLUIDA e a identificação visual mudou.

**Acceptance Scenarios**:

1. **Given** uma tarefa com status PENDENTE, **When** o usuário aciona a opção de concluir,
   **Then** o status muda para CONCLUIDA, a alteração é persistida e uma mensagem de sucesso é
   exibida.
2. **Given** uma tarefa com status CONCLUIDA, **When** o usuário visualiza a lista, **Then** a
   opção de concluir não está disponível para essa tarefa.
3. **Given** uma tarefa que deixou de existir (ex.: excluída em outra aba), **When** o usuário
   tenta concluí-la, **Then** o sistema informa que a tarefa não foi encontrada e a lista é
   atualizada.

---

### User Story 3 - Excluir tarefa (Priority: P3)

O usuário remove uma tarefa que não deseja mais manter. A exclusão é definitiva: a tarefa
desaparece da lista e não pode ser recuperada.

**Why this priority**: mantém a lista organizada, mas o sistema já é útil sem ela.

**Independent Test**: cadastrar uma tarefa, excluí-la, recarregar a página e verificar que ela não
aparece mais.

**Acceptance Scenarios**:

1. **Given** uma tarefa cadastrada (pendente ou concluída), **When** o usuário aciona a opção de
   excluir e confirma a exclusão, **Then** a tarefa é removida definitivamente, deixa de aparecer
   na lista e uma mensagem de sucesso é exibida.
2. **Given** uma tarefa cadastrada, **When** o usuário aciona a opção de excluir e cancela a
   confirmação, **Then** a tarefa permanece inalterada na lista e os indicadores não mudam.
3. **Given** uma tarefa que deixou de existir, **When** o usuário tenta excluí-la, **Then** o
   sistema informa que a tarefa não foi encontrada.
4. **Given** que a única tarefa cadastrada foi excluída, **When** a lista é atualizada, **Then** a
   mensagem de lista vazia é exibida.

---

### User Story 4 - Acompanhar indicadores (Priority: P4)

No topo da página principal, o usuário vê três indicadores: total de tarefas, quantidade de
pendentes e quantidade de concluídas, sempre coerentes com os dados cadastrados.

**Why this priority**: oferece a visão resumida do andamento, complementando a lista.

**Independent Test**: realizar uma sequência de cadastros, conclusões e exclusões e verificar,
após cada operação, que os três indicadores correspondem ao conteúdo da lista.

**Acceptance Scenarios**:

1. **Given** que não existem tarefas, **When** o usuário abre a página, **Then** os indicadores
   mostram Total 0, Pendentes 0 e Concluídas 0.
2. **Given** 3 tarefas pendentes, **When** o usuário conclui uma delas, **Then** os indicadores
   passam a mostrar Total 3, Pendentes 2 e Concluídas 1, sem recarregar a página manualmente.
3. **Given** os indicadores exibidos, **When** o usuário cadastra ou exclui uma tarefa, **Then** os
   indicadores são atualizados imediatamente.

---

### Edge Cases

- Título com espaços no início ou no fim: os espaços são removidos antes de salvar; o limite de
  100 caracteres vale para o título já sem esses espaços.
- Título com exatamente 100 caracteres e descrição com exatamente 500 caracteres: aceitos.
- Descrição vazia ou só com espaços: tratada como ausente.
- Título igual ao de outra tarefa já cadastrada: aceito; as tarefas são distintas e identificadas
  pelo identificador.
- Tentativa de concluir uma tarefa já concluída: a operação é recusada com mensagem informando que
  a tarefa já está concluída; o status não muda.
- Operação sobre tarefa inexistente (identificador desconhecido ou já excluído): mensagem de
  "tarefa não encontrada"; nenhum dado é alterado.
- Falha de comunicação com o servidor: o usuário vê uma mensagem de erro clara e os dados exibidos
  não são alterados como se a operação tivesse ocorrido.
- Envio repetido do formulário (duplo clique): o formulário fica indisponível enquanto o cadastro
  está em andamento, evitando tarefas duplicadas acidentais.

## Requirements *(mandatory)*

### Functional Requirements

**F01 — Cadastrar tarefa**

- **FR-001**: O sistema MUST permitir cadastrar uma tarefa informando título (obrigatório) e
  descrição (opcional).
- **FR-002**: O sistema MUST recusar título ausente, vazio ou composto somente por espaços.
- **FR-003**: O sistema MUST recusar título com mais de 100 caracteres e descrição com mais de 500
  caracteres.
- **FR-004**: O sistema MUST gerar automaticamente um identificador único para cada nova tarefa.
- **FR-004a**: O sistema MUST permitir títulos repetidos; o título não é critério de unicidade.
- **FR-005**: O sistema MUST criar toda nova tarefa com status PENDENTE, independentemente de
  qualquer status informado na entrada.
- **FR-006**: O sistema MUST registrar automaticamente a data e hora de criação da tarefa.
- **FR-007**: O sistema MUST validar todos os dados recebidos e, quando inválidos, recusar a
  operação sem persistir nada e informar qual campo é inválido e por quê.

**F02 — Listar tarefas**

- **FR-008**: O sistema MUST exibir todas as tarefas cadastradas, cada uma com identificador,
  título, descrição, status e data de criação.
- **FR-009**: A listagem MUST diferenciar visualmente tarefas pendentes de concluídas (por exemplo,
  rótulo de status e destaque visual distintos).
- **FR-010**: Quando não houver tarefas, o sistema MUST exibir uma mensagem informativa no lugar da
  lista.
- **FR-011**: A listagem MUST apresentar as tarefas da mais recente para a mais antiga (pela data
  de criação).

**F03 — Concluir tarefa**

- **FR-012**: O usuário MUST poder marcar uma tarefa PENDENTE como concluída, alterando seu status
  para CONCLUIDA.
- **FR-013**: A alteração de status MUST ser persistida e permanecer após recarregar a página.
- **FR-014**: O sistema MUST recusar a conclusão de tarefa já CONCLUIDA, informando o motivo.

**F04 — Excluir tarefa**

- **FR-015**: O usuário MUST poder excluir qualquer tarefa cadastrada, pendente ou concluída.
- **FR-016**: A exclusão MUST ser definitiva, removendo o registro do banco de dados.
- **FR-016a**: Antes de excluir, a interface MUST solicitar confirmação ao usuário; se ele
  cancelar, nenhuma alteração é feita.

**Regras comuns**

- **FR-017**: Somente tarefas existentes podem ser concluídas ou excluídas; para tarefa
  inexistente, o sistema MUST informar claramente que a tarefa não foi encontrada.

**F05 — Indicadores**

- **FR-018**: A interface MUST exibir três indicadores: total de tarefas, quantidade de pendentes e
  quantidade de concluídas.
- **FR-019**: Os indicadores MUST refletir os dados cadastrados e ser atualizados após cada
  cadastro, conclusão e exclusão, sem ação manual do usuário.

**Experiência do usuário**

- **FR-020**: Todas as funcionalidades (indicadores, formulário de cadastro, lista, concluir e
  excluir) MUST estar disponíveis em uma única página principal.
- **FR-021**: O sistema MUST exibir mensagem de sucesso após cada operação bem-sucedida e mensagem
  de erro compreensível quando uma operação falhar.
- **FR-022**: A página MUST ser utilizável em telas de computador e de celular.

### Key Entities *(include if feature involves data)*

- **Tarefa**: atividade a ser realizada pelo usuário.
  - **Identificador**: valor único gerado pelo sistema.
  - **Título**: texto obrigatório, não vazio, até 100 caracteres.
  - **Descrição**: texto opcional, até 500 caracteres.
  - **Status**: PENDENTE ou CONCLUIDA; inicia como PENDENTE e só pode passar de PENDENTE para
    CONCLUIDA.
  - **Data de criação**: data e hora registradas automaticamente no cadastro.

## Success Criteria *(mandatory)*

### Measurable Outcomes

- **SC-001**: Um usuário consegue cadastrar uma nova tarefa em menos de 30 segundos a partir da
  abertura da página.
- **SC-002**: 100% das tentativas de cadastro com dados inválidos (título vazio, só espaços, acima
  de 100 caracteres ou descrição acima de 500) são recusadas com mensagem explicando o problema.
- **SC-003**: Após cada cadastro, conclusão ou exclusão, lista e indicadores refletem o novo estado
  em até 1 segundo, sem recarregar a página manualmente.
- **SC-004**: Em qualquer momento, Total = Pendentes + Concluídas e Total = número de tarefas na
  lista.
- **SC-005**: Tarefas cadastradas, concluídas e excluídas mantêm seu estado após recarregar a
  página enquanto a aplicação estiver em execução (0 perdas de alteração).
- **SC-006**: Um usuário sem treinamento consegue, na primeira tentativa, cadastrar, concluir e
  excluir uma tarefa usando apenas a página principal.
- **SC-007**: A página permanece utilizável, sem rolagem horizontal, em telas a partir de 360 px de
  largura.

## Assumptions

- O sistema é de uso pessoal por um único usuário, sem autenticação ou autorização (conforme a
  Constituição); todas as tarefas pertencem a esse usuário.
- Não fazem parte do escopo: edição de título/descrição, reabertura de tarefa concluída, filtros,
  busca, ordenação configurável, paginação, prazos, prioridades e categorias.
- O volume esperado é pequeno (centenas de tarefas), dispensando paginação.
- A data de criação é exibida no fuso horário local do usuário, em formato legível
  (dia/mês/ano e hora).
- Os dados são mantidos enquanto a aplicação estiver em execução; reiniciá-la apaga as tarefas
  (decisão de demonstração definida no plano técnico).
- Os indicadores são calculados a partir das tarefas atualmente cadastradas; tarefas excluídas não
  são contabilizadas.
