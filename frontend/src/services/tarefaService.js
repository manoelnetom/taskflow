import axios from "axios";

const API_URL = import.meta.env.VITE_API_URL ?? "http://localhost:8080/api";

const api = axios.create({ baseURL: API_URL });

export async function listarTarefas() {
  const response = await api.get("/tarefas");
  return response.data;
}

export async function criarTarefa({ titulo, descricao }) {
  const response = await api.post("/tarefas", { titulo, descricao });
  return response.data;
}

export async function concluirTarefa(id) {
  const response = await api.patch(`/tarefas/${id}/concluir`);
  return response.data;
}

export async function excluirTarefa(id) {
  await api.delete(`/tarefas/${id}`);
}

export function extrairMensagemErro(error) {
  if (!error.response) {
    return "Não foi possível conectar ao servidor.";
  }
  const { erros, detail } = error.response.data ?? {};
  if (erros?.length) {
    return erros.map((erro) => erro.mensagem).join(" ");
  }
  return detail ?? "Ocorreu um erro inesperado.";
}
