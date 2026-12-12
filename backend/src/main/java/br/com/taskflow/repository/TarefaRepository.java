package br.com.taskflow.repository;

import br.com.taskflow.entity.Tarefa;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface TarefaRepository extends JpaRepository<Tarefa, Long> {

    List<Tarefa> findAllByOrderByDataCriacaoDescIdDesc();
}
