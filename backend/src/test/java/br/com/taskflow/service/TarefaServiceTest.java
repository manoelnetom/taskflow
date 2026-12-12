package br.com.taskflow.service;

import br.com.taskflow.dto.TarefaRequest;
import br.com.taskflow.dto.TarefaResponse;
import br.com.taskflow.entity.StatusTarefa;
import br.com.taskflow.entity.Tarefa;
import br.com.taskflow.exception.TarefaJaConcluidaException;
import br.com.taskflow.exception.TarefaNaoEncontradaException;
import br.com.taskflow.repository.TarefaRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.ArgumentCaptor;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

import static org.assertj.core.api.Assertions.assertThat;
import static org.assertj.core.api.Assertions.assertThatThrownBy;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class TarefaServiceTest {

    @Mock
    private TarefaRepository repository;

    @InjectMocks
    private TarefaService service;

    @Test
    void criarDeveSalvarComStatusPendenteEDataCriacao() {
        when(repository.save(any(Tarefa.class))).thenAnswer(invocacao -> invocacao.getArgument(0));

        TarefaResponse resposta = service.criar(new TarefaRequest("Estudar", "Capítulos 1 a 3"));

        ArgumentCaptor<Tarefa> captor = ArgumentCaptor.forClass(Tarefa.class);
        verify(repository).save(captor.capture());
        Tarefa salva = captor.getValue();
        assertThat(salva.getTitulo()).isEqualTo("Estudar");
        assertThat(salva.getDescricao()).isEqualTo("Capítulos 1 a 3");
        assertThat(salva.getStatus()).isEqualTo(StatusTarefa.PENDENTE);
        assertThat(salva.getDataCriacao()).isNotNull();
        assertThat(salva.getDataCriacao().getNano()).isZero();
        assertThat(resposta.status()).isEqualTo(StatusTarefa.PENDENTE);
    }

    @Test
    void listarDeveRetornarTarefasDoRepositorioNaOrdem() {
        Tarefa recente = novaTarefa("Recente", StatusTarefa.PENDENTE);
        Tarefa antiga = novaTarefa("Antiga", StatusTarefa.CONCLUIDA);
        when(repository.findAllByOrderByDataCriacaoDescIdDesc()).thenReturn(List.of(recente, antiga));

        List<TarefaResponse> tarefas = service.listar();

        assertThat(tarefas).extracting(TarefaResponse::titulo).containsExactly("Recente", "Antiga");
    }

    @Test
    void concluirDeveAlterarStatusParaConcluida() {
        Tarefa tarefa = novaTarefa("Estudar", StatusTarefa.PENDENTE);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));
        when(repository.save(tarefa)).thenReturn(tarefa);

        TarefaResponse resposta = service.concluir(1L);

        assertThat(resposta.status()).isEqualTo(StatusTarefa.CONCLUIDA);
        verify(repository).save(tarefa);
    }

    @Test
    void concluirTarefaJaConcluidaDeveLancarExcecao() {
        Tarefa tarefa = novaTarefa("Estudar", StatusTarefa.CONCLUIDA);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));

        assertThatThrownBy(() -> service.concluir(1L)).isInstanceOf(TarefaJaConcluidaException.class);
        verify(repository, never()).save(any());
    }

    @Test
    void concluirTarefaInexistenteDeveLancarExcecao() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.concluir(99L)).isInstanceOf(TarefaNaoEncontradaException.class);
    }

    @Test
    void excluirDeveRemoverTarefaExistente() {
        Tarefa tarefa = novaTarefa("Estudar", StatusTarefa.PENDENTE);
        when(repository.findById(1L)).thenReturn(Optional.of(tarefa));

        service.excluir(1L);

        verify(repository).delete(tarefa);
    }

    @Test
    void excluirTarefaInexistenteDeveLancarExcecao() {
        when(repository.findById(99L)).thenReturn(Optional.empty());

        assertThatThrownBy(() -> service.excluir(99L)).isInstanceOf(TarefaNaoEncontradaException.class);
        verify(repository, never()).delete(any());
    }

    private Tarefa novaTarefa(String titulo, StatusTarefa status) {
        return new Tarefa(titulo, null, status, LocalDateTime.now());
    }
}
