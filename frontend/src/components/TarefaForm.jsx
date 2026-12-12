import { useState } from "react";

function TarefaForm({ onCriar, enviando }) {
  const [titulo, setTitulo] = useState("");
  const [descricao, setDescricao] = useState("");

  async function handleSubmit(event) {
    event.preventDefault();
    const criada = await onCriar({ titulo, descricao });
    if (criada) {
      setTitulo("");
      setDescricao("");
    }
  }

  return (
    <form className="formulario" onSubmit={handleSubmit}>
      <label htmlFor="titulo">Título</label>
      <input
        id="titulo"
        type="text"
        value={titulo}
        onChange={(event) => setTitulo(event.target.value)}
        placeholder="Ex.: Estudar para a prova"
      />

      <label htmlFor="descricao">Descrição (opcional)</label>
      <textarea
        id="descricao"
        rows="3"
        value={descricao}
        onChange={(event) => setDescricao(event.target.value)}
        placeholder="Detalhes da tarefa"
      />

      <button type="submit" className="botao botao--primario" disabled={enviando}>
        Adicionar
      </button>
    </form>
  );
}

export default TarefaForm;
