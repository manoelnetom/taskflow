# TaskFlow Constitution

TaskFlow é uma aplicação Web para gerenciamento simples de tarefas. Esta Constituição é a
referência obrigatória para todas as decisões de arquitetura, implementação e testes do projeto.

## Core Principles

### I. Simplicidade

- A solução MUST priorizar simplicidade arquitetural e facilidade de compreensão.
- Abstrações, padrões de projeto, camadas ou bibliotecas adicionais MUST NOT ser introduzidos
  sem uma necessidade concreta, presente e documentada no plano da funcionalidade.
- Diante de duas alternativas que atendem ao requisito, a mais simples MUST ser escolhida.
- Qualquer complexidade adicional MUST ser justificada na seção "Complexity Tracking" do plano.

**Justificativa**: um projeto simples é mais fácil de entender, manter, testar e evoluir,
especialmente em um contexto didático e de escopo reduzido.

### II. Separação de Responsabilidades (Backend e Frontend Independentes)

- Backend e frontend MUST ser aplicações independentes, com código-fonte, dependências e
  processo de execução próprios.
- A comunicação entre frontend e backend MUST ocorrer exclusivamente por API REST com JSON.
- O frontend MUST NOT acessar o banco de dados diretamente; o backend MUST NOT gerar
  páginas de interface.

**Justificativa**: o desacoplamento permite evoluir, testar e executar cada parte de forma
isolada, com um contrato claro entre elas.

### III. Arquitetura em Camadas no Backend

- O backend MUST separar as camadas **Controller**, **Service** e **Repository**.
- **Controller**: recebe requisições HTTP, aciona a validação, delega ao Service e monta a
  resposta HTTP. MUST NOT conter regras de negócio nem acessar o Repository diretamente.
- **Service**: concentra as regras de negócio. MUST NOT depender de detalhes de HTTP.
- **Repository**: responsável exclusivamente pelo acesso a dados via JPA.
- Dependências MUST seguir a direção Controller → Service → Repository, sem ciclos.

**Justificativa**: camadas bem definidas tornam o código previsível, testável e fácil de navegar.

### IV. Código Limpo

- Nomes de classes, métodos e variáveis MUST ser claros e expressar a intenção.
- Métodos MUST ser pequenos e ter uma única responsabilidade bem definida.
- Duplicação de lógica MUST ser evitada; trechos repetidos MUST ser extraídos quando houver
  repetição real (não especulativa).
- Código morto, comentado ou sem uso MUST NOT ser mantido no repositório.

**Justificativa**: código legível reduz erros e custo de manutenção.

### V. Validação de Dados de Entrada

- Todos os dados recebidos pela API (corpo, parâmetros de caminho e de consulta) MUST ser
  validados antes de chegar às regras de negócio.
- Entradas inválidas MUST resultar em resposta `400 Bad Request` com mensagem de erro clara e
  em formato JSON consistente.
- Regras de negócio que dependem de estado (ex.: recurso inexistente) MUST ser verificadas no
  Service e mapeadas para o status HTTP adequado.

**Justificativa**: validação garante integridade dos dados e respostas previsíveis ao cliente.

### VI. API REST Correta

- Os métodos HTTP MUST ser usados de acordo com sua semântica: `GET` (consulta), `POST`
  (criação), `PUT`/`PATCH` (atualização), `DELETE` (remoção).
- Os códigos de status MUST refletir o resultado: `200 OK`, `201 Created`, `204 No Content`,
  `400 Bad Request`, `404 Not Found`, `409 Conflict` (operação incompatível com o estado atual
  do recurso) e `500 Internal Server Error`, conforme o caso.
- Recursos MUST ser identificados por URIs baseadas em substantivos no plural
  (ex.: `/api/tasks`, `/api/tasks/{id}`).
- Exceção permitida: uma transição de estado específica MAY ser exposta como sub-recurso de ação
  com `PATCH` e sem corpo (ex.: `PATCH /api/tasks/{id}/concluir`), quando a especificação define
  apenas essa transição. Esse formato MUST NOT ser usado para consultas, criação ou remoção.
- Erros MUST ser retornados em um formato JSON único e padronizado em toda a API.

**Justificativa**: uma API REST consistente é autoexplicativa e simplifica o frontend.

### VII. Persistência Relacional com JPA

- A persistência MUST utilizar banco de dados relacional.
- O acesso a dados MUST ser feito por meio de JPA, encapsulado na camada Repository.
- O banco de dados escolhido MUST permitir execução local sem instalação complexa nem
  containers (ex.: banco embarcado ou em arquivo para desenvolvimento).

**Justificativa**: o modelo relacional com JPA é padrão consolidado, simples e bem suportado.

### VIII. Testabilidade

- As principais regras de negócio e funcionalidades MUST ter testes automatizados.
- Toda regra de negócio no Service MUST ter testes unitários.
- Cada endpoint da API MUST ter ao menos um teste cobrindo o caminho de sucesso e os principais
  casos de erro (validação e recurso inexistente).
- Os testes MUST ser executáveis localmente com um único comando por aplicação.
- Uma funcionalidade MUST NOT ser considerada concluída com testes falhando.

**Justificativa**: testes automatizados garantem que o comportamento especificado se mantém
correto durante a evolução do projeto.

### IX. Interface Objetiva

- O frontend MUST ser simples, responsivo (utilizável em desktop e dispositivos móveis) e
  intuitivo.
- Cada tela MUST ter um propósito claro e exibir apenas o necessário para a tarefa do usuário.
- O usuário MUST receber retorno visível das ações (sucesso, erro de validação, carregamento).

**Justificativa**: uma interface direta reduz a curva de aprendizado e o esforço de uso.

### X. Desenvolvimento Incremental

- Somente funcionalidades previstas nas especificações aprovadas MUST ser implementadas.
- Cada incremento MUST ser pequeno, funcional e verificável por testes.
- Ideias fora do escopo MUST ser registradas para futuras especificações, e não implementadas.

**Justificativa**: entregas incrementais e restritas ao especificado evitam desperdício e
mantêm o escopo sob controle.

## Restrições do Projeto

- MUST NOT implementar autenticação ou autorização.
- MUST NOT utilizar arquitetura de microsserviços: o backend é uma única aplicação.
- MUST NOT utilizar Docker ou qualquer outra tecnologia de containers.
- MUST NOT implementar funcionalidades que não estejam especificadas.
- A implementação MUST poder ser executada localmente com poucos comandos (idealmente um
  comando para o backend e um para o frontend), documentados no README.

## Fluxo de Desenvolvimento e Verificação de Conformidade

- Toda funcionalidade MUST seguir o fluxo: especificação → plano → tarefas → implementação.
- O plano de cada funcionalidade MUST conter uma verificação explícita ("Constitution Check")
  contra todos os princípios e restrições desta Constituição.
- Revisões de código MUST verificar: separação de camadas, validação de entrada, uso correto de
  métodos e status HTTP, existência de testes e ausência de funcionalidades não especificadas.
- Violações MUST ser corrigidas antes da conclusão da funcionalidade, ou justificadas e aprovadas
  no plano.

## Governance

- Esta Constituição prevalece sobre quaisquer outras práticas, convenções ou preferências do
  projeto.
- Emendas MUST ser documentadas neste arquivo, com descrição da mudança, justificativa e
  atualização da versão e da data de última alteração.
- Versionamento semântico:
  - **MAJOR**: remoção ou redefinição incompatível de princípios ou restrições.
  - **MINOR**: adição de princípio/seção ou expansão material de orientações.
  - **PATCH**: esclarecimentos, ajustes de redação e correções sem mudança semântica.
- A conformidade MUST ser verificada em cada plano (Constitution Check) e em cada revisão de
  código; toda complexidade adicional MUST ser justificada.

**Version**: 1.1.0 | **Ratified**: 2026-12-11 | **Last Amended**: 2026-12-11
