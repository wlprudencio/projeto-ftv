package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Agendamento;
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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.test.web.servlet.request.MockHttpServletRequestBuilder;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes das telas de agendamentos.
 */
@SpringBootTest
@AutoConfigureMockMvc
class AgendamentoWebTest {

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
    private final LocalDate daquiATresDias = LocalDate.now().plusDays(3);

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
                .horario("19:00").diaSemana(Turma.DiaSemana.QUARTA).capacidade(12).local("Quadra 2")
                .professor(professor).build());
    }

    /** Formulário só com o obrigatório: turma, data e hora. */
    private MockHttpServletRequestBuilder agendar(LocalDate data, String hora) {
        return post("/agendamentos").session(session).with(csrf())
                .param("turma", turma.getId().toString())
                .param("data", data.toString()).param("hora", hora);
    }

    @Test
    void telasDeAgendamentoExigemLogin() throws Exception {
        mvc.perform(get("/agendamentos/novo")).andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void agendaAulaCompletandoComDadosDaTurma() throws Exception {
        mvc.perform(agendar(daquiATresDias, "19:00").param("horaTermino", "20:30"))
                .andExpect(redirectedUrl("/agendamentos"))
                .andExpect(flash().attribute("sucesso", "Aula agendada com sucesso!"));

        Agendamento salvo = agendamentoRepository.findAll().get(0);
        assertThat(salvo.getProfessor().getId()).isEqualTo(professor.getId());
        assertThat(salvo.getNivel()).isEqualTo(Agendamento.Nivel.AVANCADO);
        assertThat(salvo.getLocal()).isEqualTo("Quadra 2");
        assertThat(salvo.getHora()).isEqualTo(LocalTime.of(19, 0));
        assertThat(salvo.getStatus()).isEqualTo("AGENDADO");

        mvc.perform(get("/agendamentos").session(session))
                .andExpect(content().string(containsString("Avançado da noite")))
                .andExpect(content().string(containsString("19:00")))
                .andExpect(content().string(containsString("20:30")));
    }

    @Test
    void formularioSemTurmaMostraErro() throws Exception {
        mvc.perform(post("/agendamentos").session(session).with(csrf())
                        .param("turma", "").param("data", "").param("hora", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Turma é obrigatória")))
                .andExpect(content().string(containsString("Data é obrigatória")));
        assertThat(agendamentoRepository.count()).isZero();
    }

    @Test
    void naoAgendaNoPassadoNemComTerminoAntesDoInicio() throws Exception {
        mvc.perform(agendar(LocalDate.now().minusDays(1), "19:00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("no passado")));

        mvc.perform(agendar(daquiATresDias, "19:00").param("horaTermino", "18:00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("hora de término precisa ser depois")));
        assertThat(agendamentoRepository.count()).isZero();
    }

    @Test
    void naoMarcaDuasAulasNaMesmaQuadraEHorario() throws Exception {
        mvc.perform(agendar(daquiATresDias, "19:00")).andExpect(redirectedUrl("/agendamentos"));
        mvc.perform(agendar(daquiATresDias, "19:00"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Já existe uma aula na Quadra 2")));
        assertThat(agendamentoRepository.count()).isEqualTo(1);

        // Cancelada a primeira, o horário fica livre de novo
        Long id = agendamentoRepository.findAll().get(0).getId();
        mvc.perform(post("/agendamentos/" + id + "/cancelar").session(session).with(csrf()))
                .andExpect(flash().attribute("sucesso", "Aula cancelada."));
        mvc.perform(agendar(daquiATresDias, "19:00")).andExpect(redirectedUrl("/agendamentos"));
        assertThat(agendamentoRepository.count()).isEqualTo(2);
    }

    @Test
    void confirmaEditaEExclui() throws Exception {
        mvc.perform(agendar(daquiATresDias, "19:00").param("descricao", "Treino de saque"));
        Long id = agendamentoRepository.findAll().get(0).getId();

        mvc.perform(post("/agendamentos/" + id + "/confirmar").session(session).with(csrf()))
                .andExpect(flash().attribute("sucesso", "Aula confirmada."));
        assertThat(agendamentoRepository.findById(id).orElseThrow().getStatus()).isEqualTo("CONFIRMADO");

        // Edição: troca o horário e apaga a observação
        mvc.perform(post("/agendamentos/atualizar/" + id).session(session).with(csrf())
                        .param("turma", turma.getId().toString()).param("data", daquiATresDias.toString())
                        .param("hora", "20:00").param("descricao", "").param("status", "CONFIRMADO"))
                .andExpect(redirectedUrl("/agendamentos"));
        Agendamento editado = agendamentoRepository.findById(id).orElseThrow();
        assertThat(editado.getHora()).isEqualTo(LocalTime.of(20, 0));
        assertThat(editado.getDescricao()).isNull();

        mvc.perform(post("/agendamentos/deletar/" + id).session(session).with(csrf()))
                .andExpect(flash().attribute("sucesso", "Agendamento excluído."));
        assertThat(agendamentoRepository.existsById(id)).isFalse();
    }
}
