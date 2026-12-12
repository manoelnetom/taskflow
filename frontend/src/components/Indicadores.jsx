function Indicadores({ tarefas }) {
  const total = tarefas.length;
  const pendentes = tarefas.filter((tarefa) => tarefa.status === "PENDENTE").length;
  const concluidas = tarefas.filter((tarefa) => tarefa.status === "CONCLUIDA").length;

  return (
    <section className="indicadores" aria-label="Indicadores">
      <Indicador rotulo="Total" valor={total} />
      <Indicador rotulo="Pendentes" valor={pendentes} />
      <Indicador rotulo="Concluídas" valor={concluidas} />
    </section>
  );
}

function Indicador({ rotulo, valor }) {
  return (
    <div className="indicador">
      <span className="indicador__valor">{valor}</span>
      <span className="indicador__rotulo">{rotulo}</span>
    </div>
  );
}

export default Indicadores;
