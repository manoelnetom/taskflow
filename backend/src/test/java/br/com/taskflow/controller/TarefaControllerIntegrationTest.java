package br.com.taskflow.controller;

import br.com.taskflow.repository.TarefaRepository;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.ResultActions;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.hasSize;
import static org.hamcrest.Matchers.matchesPattern;
import static org.hamcrest.Matchers.nullValue;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.patch;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.header;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class TarefaControllerIntegrationTest {

    private static final String URL = "/api/tarefas";

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private TarefaRepository repository;

    @BeforeEach
    void limparBanco() {
        repository.deleteAll();
    }

    // ---------- Cadastro (US1) ----------

    @Test
    void cadastrarTarefaValidaRetorna201() throws Exception {
        cadastrar("{\"titulo\":\"Estudar para a prova\",\"descricao\":\"Capítulos 1 a 3\"}")
                .andExpect(status().isCreated())
                .andExpect(header().string("Location", matchesPattern("/api/tarefas/\\d+")))
                .andExpect(jsonPath("$.id").isNumber())
                .andExpect(jsonPath("$.titulo").value("Estudar para a prova"))
                .andExpect(jsonPath("$.descricao").value("Capítulos 1 a 3"))
                .andExpect(jsonPath("$.status").value("PENDENTE"))
                .andExpect(jsonPath("$.dataCriacao").value(matchesPattern("\\d{4}-\\d{2}-\\d{2}T\\d{2}:\\d{2}:\\d{2}")));
    }

    @Test
    void cadastrarComTituloSomenteEspacosRetorna400() throws Exception {
        cadastrar("{\"titulo\":\"   \"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("titulo"))
                .andExpect(jsonPath("$.erros[0].mensagem").value("O título é obrigatório."));
    }

    @Test
    void cadastrarSemTituloRetorna400() throws Exception {
        cadastrar("{\"descricao\":\"Sem título\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("titulo"));
    }

    @Test
    void cadastrarComTituloAcimaDe100CaracteresRetorna400() throws Exception {
        cadastrar("{\"titulo\":\"" + "a".repeat(101) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].mensagem").value("O título deve ter no máximo 100 caracteres."));
    }

    @Test
    void cadastrarNosLimitesExatosRetorna201() throws Exception {
        cadastrar("{\"titulo\":\"" + "a".repeat(100) + "\",\"descricao\":\"" + "b".repeat(500) + "\"}")
                .andExpect(status().isCreated());
    }

    @Test
    void cadastrarComDescricaoAcimaDe500CaracteresRetorna400() throws Exception {
        cadastrar("{\"titulo\":\"Tarefa\",\"descricao\":\"" + "b".repeat(501) + "\"}")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erros[0].campo").value("descricao"));
    }

    @Test
    void cadastrarRemoveEspacosDasExtremidadesDoTitulo() throws Exception {
        cadastrar("{\"titulo\":\"  Estudar  \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.titulo").value("Estudar"));
    }

    @Test
    void cadastrarComDescricaoEmBrancoGravaDescricaoNula() throws Exception {
        cadastrar("{\"titulo\":\"Estudar\",\"descricao\":\"   \"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.descricao").value(nullValue()));
    }

    @Test
    void cadastrarIgnoraStatusEnviadoNoCorpo() throws Exception {
        cadastrar("{\"titulo\":\"Estudar\",\"status\":\"CONCLUIDA\"}")
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("PENDENTE"));
    }

    @Test
    void cadastrarComJsonMalformadoRetorna400() throws Exception {
        cadastrar("{\"titulo\":")
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.detail").value("O corpo da requisição não é um JSON válido."));
    }

    @Test
    void cadastrarTitulosRepetidosCriaTarefasDistintas() throws Exception {
        long primeiro = idDe(cadastrar("{\"titulo\":\"Pagar contas\"}").andExpect(status().isCreated()));
        long segundo = idDe(cadastrar("{\"titulo\":\"Pagar contas\"}").andExpect(status().isCreated()));

        assertThat(primeiro).isNotEqualTo(segundo);
    }

    // ---------- Listagem (US1) ----------

    @Test
    void listarSemTarefasRetornaListaVazia() throws Exception {
        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void listarRetornaMaisRecentePrimeiro() throws Exception {
        cadastrar("{\"titulo\":\"Primeira\"}");
        cadastrar("{\"titulo\":\"Segunda\"}");

        mockMvc.perform(get(URL))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$", hasSize(2)))
                .andExpect(jsonPath("$[0].titulo").value("Segunda"))
                .andExpect(jsonPath("$[1].titulo").value("Primeira"));
    }

    // ---------- Conclusão (US2) ----------

    @Test
    void concluirTarefaPendenteRetorna200EPersiste() throws Exception {
        long id = cadastrarTarefa("Estudar");

        mockMvc.perform(patch(URL + "/" + id + "/concluir"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONCLUIDA"));

        mockMvc.perform(get(URL))
                .andExpect(jsonPath("$[0].status").value("CONCLUIDA"));
    }

    @Test
    void concluirTarefaJaConcluidaRetorna409() throws Exception {
        long id = cadastrarTarefa("Estudar");
        mockMvc.perform(patch(URL + "/" + id + "/concluir"));

        mockMvc.perform(patch(URL + "/" + id + "/concluir"))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.title").value("Conflito"));
    }

    @Test
    void concluirTarefaInexistenteRetorna404() throws Exception {
        mockMvc.perform(patch(URL + "/999999/concluir"))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.title").value("Tarefa não encontrada"));
    }

    @Test
    void concluirComIdInvalidoRetorna400() throws Exception {
        mockMvc.perform(patch(URL + "/abc/concluir"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"))
                .andExpect(jsonPath("$.detail").value("Identificador inválido: deve ser um número inteiro."));
    }

    // ---------- Exclusão (US3) ----------

    @Test
    void excluirTarefaExistenteRetorna204ERemove() throws Exception {
        long id = cadastrarTarefa("Estudar");

        mockMvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNoContent());

        mockMvc.perform(get(URL))
                .andExpect(jsonPath("$", hasSize(0)));
    }

    @Test
    void excluirTarefaInexistenteRetorna404() throws Exception {
        long id = cadastrarTarefa("Estudar");
        mockMvc.perform(delete(URL + "/" + id));

        mockMvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNotFound());
    }

    @Test
    void excluirComIdInvalidoRetorna400() throws Exception {
        mockMvc.perform(delete(URL + "/abc"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.title").value("Requisição inválida"));
    }

    @Test
    void excluirTarefaConcluidaRetorna204() throws Exception {
        long id = cadastrarTarefa("Estudar");
        mockMvc.perform(patch(URL + "/" + id + "/concluir"));

        mockMvc.perform(delete(URL + "/" + id))
                .andExpect(status().isNoContent());
    }

    // ---------- Auxiliares ----------

    private long cadastrarTarefa(String titulo) throws Exception {
        return idDe(cadastrar("{\"titulo\":\"" + titulo + "\"}").andExpect(status().isCreated()));
    }


    private ResultActions cadastrar(String json) throws Exception {
        return mockMvc.perform(post(URL).contentType(MediaType.APPLICATION_JSON).content(json));
    }

    private long idDe(ResultActions resultado) throws Exception {
        String location = resultado.andReturn().getResponse().getHeader("Location");
        return Long.parseLong(location.substring(location.lastIndexOf('/') + 1));
    }
}
