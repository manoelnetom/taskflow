const ROTULOS_STATUS = {
  PENDENTE: "Pendente",
  CONCLUIDA: "Concluída",
};

function TarefaItem({ tarefa, onConcluir, onExcluir, desabilitado }) {
  const concluida = tarefa.status === "CONCLUIDA";

  return (
    <li className={concluida ? "tarefa tarefa--concluida" : "tarefa"}>
      <div className="tarefa__cabecalho">
        <span className="tarefa__id">#{tarefa.id}</span>
        <span className={`status status--${tarefa.status.toLowerCase()}`}>{ROTULOS_STATUS[tarefa.status]}</span>
      </div>

      <h3 className="tarefa__titulo">{tarefa.titulo}</h3>
      {tarefa.descricao && <p className="tarefa__descricao">{tarefa.descricao}</p>}
      <p className="tarefa__data">Criada em {new Date(tarefa.dataCriacao).toLocaleString("pt-BR")}</p>

      <div className="tarefa__acoes">
        {!concluida && (
          <button
            type="button"
            className="botao botao--sucesso"
            onClick={() => onConcluir(tarefa.id)}
            disabled={desabilitado}
          >
            Concluir
          </button>
        )}
        <button
          type="button"
          className="botao botao--perigo"
          onClick={() => onExcluir(tarefa)}
          disabled={desabilitado}
        >
          Excluir
        </button>
      </div>
    </li>
  );
}

export default TarefaItem;
