package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.dtos.UsuarioDto;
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

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes das telas de professores.
 */
@SpringBootTest
@AutoConfigureMockMvc
class ProfessorWebTest {

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioServico usuarioServico;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private AlunoRepository alunoRepository;
    @Autowired private ProfessorRepository professorRepository;
    @Autowired private TurmaRepository turmaRepository;
    @Autowired private AgendamentoRepository agendamentoRepository;

    private MockHttpSession session;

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
    }

    /** Formulário de professor preenchido com dados válidos. */
    private MockHttpServletRequestBuilder formulario(String url, String cpf, String email, String senha) {
        return formulario(url, cpf, email, senha, "INICIANTE");
    }

    private MockHttpServletRequestBuilder formulario(String url, String cpf, String email, String senha, String especialidade) {
        return post(url).session(session).with(csrf())
                .param("nomeCompleto", "Juliana Costa Mar").param("cpf", cpf).param("telefone", "21994443322")
                .param("email", email).param("especialidade", especialidade).param("cref", "023456-G/RJ")
                .param("formacao", "").param("senha", senha).param("status", "ATIVO");
    }

    @Test
    void telasDeProfessorExigemLogin() throws Exception {
        mvc.perform(get("/professores")).andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void cadastraProfessorEMostraNaLista() throws Exception {
        mvc.perform(formulario("/professores", "77788899900", "juliana@ftv.com", "senhaProf1"))
                .andExpect(redirectedUrl("/professores"));

        Professor salvo = professorRepository.findByEmail("juliana@ftv.com").orElseThrow();
        assertThat(salvo.getDataContratacao()).isNotNull();          // preenchida automaticamente
        assertThat(salvo.getSenha()).isNotEqualTo("senhaProf1");      // guardada com BCrypt
        assertThat(salvo.getFormacao()).isNull();                     // campo vazio vira null

        mvc.perform(get("/professores").session(session))
                .andExpect(content().string(containsString("Juliana Costa Mar")))
                .andExpect(content().string(containsString("Iniciantes")));
    }

    @Test
    void naoAceitaCpfRepetido() throws Exception {
        mvc.perform(formulario("/professores", "77788899900", "juliana@ftv.com", "senhaProf1"));
        mvc.perform(formulario("/professores", "77788899900", "outra@ftv.com", "senhaProf1"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CPF já cadastrado")));
        assertThat(professorRepository.count()).isEqualTo(1);
    }

    @Test
    void formularioInvalidoMostraErros() throws Exception {
        mvc.perform(post("/professores").session(session).with(csrf())
                        .param("nomeCompleto", "Ju").param("cpf", "123").param("telefone", "")
                        .param("email", "invalido").param("especialidade", "").param("senha", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CPF deve conter exatamente 11 dígitos")))
                .andExpect(content().string(containsString("Especialidade é obrigatória")));
        assertThat(professorRepository.count()).isZero();
    }

    @Test
    void editaSemTrocarSenha() throws Exception {
        mvc.perform(formulario("/professores", "77788899900", "juliana@ftv.com", "senhaProf1"));
        Professor professor = professorRepository.findByEmail("juliana@ftv.com").orElseThrow();
        String senhaAntes = professor.getSenha();

        mvc.perform(formulario("/professores/atualizar/" + professor.getId(), "77788899900", "juliana@ftv.com", "", "AVANCADO"))
                .andExpect(redirectedUrl("/professores"));

        Professor editado = professorRepository.findById(professor.getId()).orElseThrow();
        assertThat(editado.getEspecialidade()).isEqualTo("AVANCADO");
        assertThat(editado.getSenha()).isEqualTo(senhaAntes);
    }

    @Test
    void naoExcluiProfessorComTurmas() throws Exception {
        mvc.perform(formulario("/professores", "77788899900", "juliana@ftv.com", "senhaProf1"));
        Professor professor = professorRepository.findByEmail("juliana@ftv.com").orElseThrow();
        Turma turma = turmaRepository.save(Turma.builder().nome("Iniciantes da manhã").nivel(Turma.Nivel.INICIANTE)
                .horario("07:00").diaSemana(Turma.DiaSemana.SABADO).capacidade(10).local("Quadra 1")
                .professor(professor).build());

        mvc.perform(post("/professores/deletar/" + professor.getId()).session(session).with(csrf()))
                .andExpect(redirectedUrl("/professores"))
                .andExpect(flash().attribute("erro", containsString("responsável por 1 turma")));
        assertThat(professorRepository.existsById(professor.getId())).isTrue();
        assertThat(turmaRepository.existsById(turma.getId())).isTrue();

        // Sem turmas, a exclusão funciona
        turmaRepository.delete(turma);
        mvc.perform(post("/professores/deletar/" + professor.getId()).session(session).with(csrf()))
                .andExpect(flash().attribute("sucesso", "Professor excluído."));
        assertThat(professorRepository.existsById(professor.getId())).isFalse();
    }
}
