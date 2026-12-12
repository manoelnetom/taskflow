import TarefaItem from "./TarefaItem.jsx";

function TarefaLista({ tarefas, onConcluir, onExcluir, desabilitado }) {
  if (tarefas.length === 0) {
    return <p className="lista-vazia">Nenhuma tarefa cadastrada até o momento.</p>;
  }

  return (
    <ul className="lista">
      {tarefas.map((tarefa) => (
        <TarefaItem
          key={tarefa.id}
          tarefa={tarefa}
          onConcluir={onConcluir}
          onExcluir={onExcluir}
          desabilitado={desabilitado}
        />
      ))}
    </ul>
  );
}

export default TarefaLista;
