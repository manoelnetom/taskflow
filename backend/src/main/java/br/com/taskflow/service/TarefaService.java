package br.com.taskflow.service;

import br.com.taskflow.dto.TarefaRequest;
import br.com.taskflow.dto.TarefaResponse;
import br.com.taskflow.entity.StatusTarefa;
import br.com.taskflow.entity.Tarefa;
import br.com.taskflow.exception.TarefaJaConcluidaException;
import br.com.taskflow.exception.TarefaNaoEncontradaException;
import br.com.taskflow.repository.TarefaRepository;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDateTime;
import java.time.temporal.ChronoUnit;
import java.util.List;

@Service
public class TarefaService {

    private final TarefaRepository repository;

    public TarefaService(TarefaRepository repository) {
        this.repository = repository;
    }

    @Transactional
    public TarefaResponse criar(TarefaRequest request) {
        LocalDateTime agora = LocalDateTime.now().truncatedTo(ChronoUnit.SECONDS);
        Tarefa tarefa = new Tarefa(request.titulo(), request.descricao(), StatusTarefa.PENDENTE, agora);
        return TarefaResponse.de(repository.save(tarefa));
    }

    @Transactional(readOnly = true)
    public List<TarefaResponse> listar() {
        return repository.findAllByOrderByDataCriacaoDescIdDesc().stream()
                .map(TarefaResponse::de)
                .toList();
    }

    @Transactional
    public TarefaResponse concluir(Long id) {
        Tarefa tarefa = buscarPorId(id);
        if (tarefa.getStatus() == StatusTarefa.CONCLUIDA) {
            throw new TarefaJaConcluidaException(id);
        }
        tarefa.setStatus(StatusTarefa.CONCLUIDA);
        return TarefaResponse.de(repository.save(tarefa));
    }

    @Transactional
    public void excluir(Long id) {
        repository.delete(buscarPorId(id));
    }

    private Tarefa buscarPorId(Long id) {
        return repository.findById(id).orElseThrow(() -> new TarefaNaoEncontradaException(id));
    }
}
