package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Agendamento;
import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Professor;
import com.example.futvolei.model.Turma;
import com.example.futvolei.repository.AgendamentoRepository;
import com.example.futvolei.repository.AlunoRepository;
import com.example.futvolei.repository.ProfessorRepository;
import com.example.futvolei.repository.TurmaRepository;
import com.example.futvolei.repository.UsuarioRepository;
import com.example.futvolei.servico.UsuarioServico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.http.MediaType;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes da API REST: login obrigatório e respostas de erro com status e mensagem em JSON.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ApiWebTest {

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioServico usuarioServico;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private AlunoRepository alunoRepository;
    @Autowired private ProfessorRepository professorRepository;
    @Autowired private TurmaRepository turmaRepository;
    @Autowired private AgendamentoRepository agendamentoRepository;

    private MockHttpSession session;
    private Professor professor;
    private Turma turma;
    private final String daquiATresDias = LocalDate.now().plusDays(3).toString();

    @BeforeEach
    void preparar() {
        agendamentoRepository.deleteAll();
        turmaRepository.deleteAll();
        alunoRepository.deleteAll();
        professorRepository.deleteAll();
        usuarioRepository.deleteAll();

        session = new MockHttpSession();
        session.setAttribute(LoginInterceptor.USUARIO_LOGADO,
                usuarioServico.cadastrar(new UsuarioDto("admin@ftv.com", "senha1234", "senha1234")));
        professor = professorRepository.save(Professor.builder().nomeCompleto("Marcos Vinicius Areia")
                .cpf("11122233344").telefone("21995554433").email("marcos@ftv.com").especialidade("AVANCADO")
                .senha("$2a$10$hash").status("ATIVO").dataContratacao(LocalDateTime.now()).build());
        turma = turmaRepository.save(Turma.builder().nome("Avançado da noite").nivel(Turma.Nivel.AVANCADO)
                .horario("19:00").diaSemana(Turma.DiaSemana.QUARTA).capacidade(1).local("Quadra 2")
                .professor(professor).build());
    }

    private MockHttpServletRequestBuilder json(MockHttpServletRequestBuilder req, String corpo) {
        return req.session(session).contentType(MediaType.APPLICATION_JSON).content(corpo);
    }

    private String agendamento(String data, String hora) {
        return """
                {"turma": {"id": %d}, "professor": {"id": %d}, "nivel": "AVANCADO",
                 "data": "%s", "hora": "%s", "local": "Quadra 2"}
                """.formatted(turma.getId(), professor.getId(), data, hora);
    }

    @Test
    void idInexistenteDa404ComMensagem() throws Exception {
        mvc.perform(get("/api/turmas/999999").session(session))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.status").value(404))
                .andExpect(jsonPath("$.erro").value(containsString("Turma não encontrada")));
    }

    @Test
    void criaAgendamentoERecusaPassadoEConflito() throws Exception {
        mvc.perform(json(post("/api/agendamentos"), agendamento(daquiATresDias, "19:00")))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.status").value("AGENDADO"));

        mvc.perform(json(post("/api/agendamentos"), agendamento(daquiATresDias, "19:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Já existe uma aula na Quadra 2 nesse dia e horário"));

        mvc.perform(json(post("/api/agendamentos"), agendamento("2020-01-08", "19:00")))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Não é possível agendar uma aula no passado"));

        assertThat(agendamentoRepository.count()).isEqualTo(1);
    }

    @Test
    void corpoInvalidoMostraErroDeCadaCampo() throws Exception {
        mvc.perform(json(post("/api/agendamentos"), "{\"local\": \"Quadra 2\"}"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Dados inválidos"))
                .andExpect(jsonPath("$.campos.data").value("Data é obrigatória"))
                .andExpect(jsonPath("$.campos.turma").value("Turma é obrigatória"));

        mvc.perform(json(post("/api/agendamentos"), "{isto não é json"))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value(containsString("Corpo da requisição inválido")));
    }

    @Test
    void parametroDaUrlInvalidoDa400() throws Exception {
        mvc.perform(get("/api/agendamentos/nivel/FACIL").session(session))
                .andExpect(status().isBadRequest())
                .andExpect(jsonPath("$.erro").value("Valor inválido para 'nivel': FACIL"));

        mvc.perform(get("/api/agendamentos/data/31-12-2026").session(session))
                .andExpect(status().isBadRequest());

        mvc.perform(get("/api/agendamentos/nivel/AVANCADO").session(session))
                .andExpect(status().isOk());
    }

    @Test
    void turmaCheiaDa409EVagasNaoFicamAbaixoDosMatriculados() throws Exception {
        Aluno a1 = alunoRepository.save(Aluno.builder().nomeCompleto("Beatriz Lima").cpf("12345678901")
                .email("beatriz@ftv.com").senha("senhaAluno1").build());
        Aluno a2 = alunoRepository.save(Aluno.builder().nomeCompleto("Carlos Souza").cpf("98765432100")
                .email("carlos@ftv.com").senha("senhaAluno1").build());

        mvc.perform(post("/api/turmas/" + turma.getId() + "/matricular/" + a1.getId()).session(session))
                .andExpect(status().isOk());
        mvc.perform(post("/api/turmas/" + turma.getId() + "/matricular/" + a2.getId()).session(session))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("A turma está cheia"));

        mvc.perform(json(put("/api/turmas/" + turma.getId()), """
                        {"nome": "Avançado da noite", "nivel": "AVANCADO", "horario": "19:00", "diaSemana": "QUARTA",
                         "capacidade": 0, "local": "Quadra 2", "professor": {"id": %d}}
                        """.formatted(professor.getId())))
                .andExpect(status().isBadRequest());
    }

    @Test
    void confirmaECancelaPelaApi() throws Exception {
        mvc.perform(json(post("/api/agendamentos"), agendamento(daquiATresDias, "19:00")))
                .andExpect(status().isCreated());
        Long id = agendamentoRepository.findAll().get(0).getId();

        mvc.perform(post("/api/agendamentos/" + id + "/confirmar").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CONFIRMADO"));
        mvc.perform(post("/api/agendamentos/" + id + "/cancelar").session(session))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.status").value("CANCELADO"));
        // Cancelado não pode ser confirmado de novo
        mvc.perform(post("/api/agendamentos/" + id + "/confirmar").session(session))
                .andExpect(status().isConflict())
                .andExpect(jsonPath("$.erro").value("Não pode confirmar agendamento cancelado"));

        assertThat(agendamentoRepository.findById(id).map(Agendamento::getStatus)).hasValue("CANCELADO");
    }
}
