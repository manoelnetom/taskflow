package br.com.taskflow.exception;

public class TarefaJaConcluidaException extends RuntimeException {

    public TarefaJaConcluidaException(Long id) {
        super("A tarefa (id " + id + ") já está concluída.");
    }
}
