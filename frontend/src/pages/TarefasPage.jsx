import { useCallback, useEffect, useState } from "react";
import Indicadores from "../components/Indicadores.jsx";
import Mensagem from "../components/Mensagem.jsx";
import TarefaForm from "../components/TarefaForm.jsx";
import TarefaLista from "../components/TarefaLista.jsx";
import {
  concluirTarefa,
  criarTarefa,
  excluirTarefa,
  extrairMensagemErro,
  listarTarefas,
} from "../services/tarefaService.js";

function TarefasPage() {
  const [tarefas, setTarefas] = useState([]);
  const [carregando, setCarregando] = useState(true);
  const [enviando, setEnviando] = useState(false);
  const [mensagem, setMensagem] = useState(null);

  const carregarTarefas = useCallback(async ({ exibirErro = true } = {}) => {
    try {
      setTarefas(await listarTarefas());
    } catch (error) {
      if (exibirErro) {
        setMensagem({ tipo: "erro", texto: extrairMensagemErro(error) });
      }
    } finally {
      setCarregando(false);
    }
  }, []);

  useEffect(() => {
    carregarTarefas();
  }, [carregarTarefas]);

  async function executarOperacao(operacao, textoSucesso) {
    setEnviando(true);
    try {
      await operacao();
      setMensagem({ tipo: "sucesso", texto: textoSucesso });
      await carregarTarefas();
      return true;
    } catch (error) {
      setMensagem({ tipo: "erro", texto: extrairMensagemErro(error) });
      await carregarTarefas({ exibirErro: false });
      return false;
    } finally {
      setEnviando(false);
    }
  }

  function handleCriar(dados) {
    return executarOperacao(() => criarTarefa(dados), "Tarefa cadastrada com sucesso.");
  }

  function handleConcluir(id) {
    return executarOperacao(() => concluirTarefa(id), "Tarefa concluída com sucesso.");
  }

  function handleExcluir(tarefa) {
    const confirmado = window.confirm(`Excluir a tarefa "${tarefa.titulo}"? Esta ação não pode ser desfeita.`);
    if (!confirmado) {
      return;
    }
    return executarOperacao(() => excluirTarefa(tarefa.id), "Tarefa excluída com sucesso.");
  }

  return (
    <main className="pagina">
      <Indicadores tarefas={tarefas} />
      <Mensagem tipo={mensagem?.tipo} texto={mensagem?.texto} onFechar={() => setMensagem(null)} />

      <section className="secao">
        <h2>Nova tarefa</h2>
        <TarefaForm onCriar={handleCriar} enviando={enviando} />
      </section>

      <section className="secao">
        <h2>Tarefas</h2>
        {carregando ? (
          <p className="lista-vazia">Carregando tarefas...</p>
        ) : (
          <TarefaLista
            tarefas={tarefas}
            onConcluir={handleConcluir}
            onExcluir={handleExcluir}
            desabilitado={enviando}
          />
        )}
      </section>
    </main>
  );
}

export default TarefasPage;
