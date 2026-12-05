package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.dtos.UsuarioDto;
import com.example.futvolei.model.Aluno;
import com.example.futvolei.model.Usuario;
import com.example.futvolei.repository.AlunoRepository;
import com.example.futvolei.repository.UsuarioRepository;
import com.example.futvolei.servico.UsuarioServico;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.AutoConfigureMockMvc;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes de ponta a ponta das páginas: aplicação inteira + banco H2 em memória.
 */
@SpringBootTest
@AutoConfigureMockMvc
class FluxoWebTest {

    private static final String EMAIL = "teste@ftv.com";
    private static final String SENHA = "senha1234";

    @Autowired
    private MockMvc mvc;

    @Autowired
    private UsuarioServico usuarioServico;

    @Autowired
    private UsuarioRepository usuarioRepository;

    @Autowired
    private AlunoRepository alunoRepository;

    @BeforeEach
    void limparBanco() {
        alunoRepository.deleteAll();
        usuarioRepository.deleteAll();
    }

    private MockHttpSession sessaoLogada() {
        Usuario usuario = usuarioServico.cadastrar(new UsuarioDto(EMAIL, SENHA, SENHA));
        MockHttpSession session = new MockHttpSession();
        session.setAttribute(LoginInterceptor.USUARIO_LOGADO, usuario);
        return session;
    }

    @Test
    void paginasPublicasAbrem() throws Exception {
        mvc.perform(get("/")).andExpect(status().isOk()).andExpect(content().string(containsString("CT Futvôlei")));
        mvc.perform(get("/auth/login")).andExpect(status().isOk());
        mvc.perform(get("/auth/registro")).andExpect(status().isOk());
        mvc.perform(get("/sobre")).andExpect(status().isOk());
        mvc.perform(get("/contato")).andExpect(status().isOk());
        mvc.perform(get("/css/style.css")).andExpect(status().isOk());
    }

    @Test
    void paginaRestritaSemLoginRedirecionaParaLogin() throws Exception {
        mvc.perform(get("/alunos")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/auth/login"));
        mvc.perform(get("/home")).andExpect(status().is3xxRedirection()).andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void registroDepoisLoginLevaAoPainel() throws Exception {
        mvc.perform(post("/auth/registro").with(csrf())
                        .param("email", EMAIL).param("senha", SENHA).param("confirmarSenha", SENHA))
                .andExpect(redirectedUrl("/auth/login"));

        assertThat(usuarioRepository.findByEmail(EMAIL)).isPresent();
        assertThat(usuarioRepository.findByEmail(EMAIL).get().getSenha()).isNotEqualTo(SENHA); // guardada com BCrypt

        mvc.perform(post("/auth/login").with(csrf()).param("email", EMAIL).param("senha", SENHA))
                .andExpect(redirectedUrl("/home"));
    }

    @Test
    void registroComSenhasDiferentesMostraErro() throws Exception {
        mvc.perform(post("/auth/registro").with(csrf())
                        .param("email", EMAIL).param("senha", SENHA).param("confirmarSenha", "outraSenha99"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("As senhas não conferem")));
        assertThat(usuarioRepository.findByEmail(EMAIL)).isEmpty();
    }

    @Test
    void loginComSenhaErradaMostraErro() throws Exception {
        usuarioServico.cadastrar(new UsuarioDto(EMAIL, SENHA, SENHA));
        mvc.perform(post("/auth/login").with(csrf()).param("email", EMAIL).param("senha", "errada123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Email ou senha incorretos")));
    }

    @Test
    void cadastraEditaEExcluiAluno() throws Exception {
        MockHttpSession session = sessaoLogada();

        mvc.perform(get("/home").session(session)).andExpect(status().isOk());

        mvc.perform(post("/alunos").session(session).with(csrf())
                        .param("nomeCompleto", "Maria da Silva").param("cpf", "12345678901")
                        .param("email", "maria@ftv.com").param("senha", "senhaMaria1").param("telefone", ""))
                .andExpect(redirectedUrl("/alunos"));

        Aluno aluno = alunoRepository.findByEmail("maria@ftv.com").orElseThrow();
        mvc.perform(get("/alunos").session(session)).andExpect(content().string(containsString("Maria da Silva")));

        // Edição sem informar senha mantém a senha atual
        String senhaAntes = aluno.getSenha();
        mvc.perform(post("/alunos/atualizar/" + aluno.getId()).session(session).with(csrf())
                        .param("nomeCompleto", "Maria Souza Silva").param("cpf", "12345678901")
                        .param("email", "maria@ftv.com").param("senha", ""))
                .andExpect(redirectedUrl("/alunos"));
        Aluno editado = alunoRepository.findById(aluno.getId()).orElseThrow();
        assertThat(editado.getNomeCompleto()).isEqualTo("Maria Souza Silva");
        assertThat(editado.getSenha()).isEqualTo(senhaAntes);

        mvc.perform(post("/alunos/deletar/" + aluno.getId()).session(session).with(csrf()))
                .andExpect(redirectedUrl("/alunos"));
        assertThat(alunoRepository.existsById(aluno.getId())).isFalse();
    }

    @Test
    void cadastroDeAlunoInvalidoVoltaParaFormulario() throws Exception {
        MockHttpSession session = sessaoLogada();
        mvc.perform(post("/alunos").session(session).with(csrf())
                        .param("nomeCompleto", "Ana").param("cpf", "123").param("email", "nao-e-email").param("senha", "123"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("CPF deve conter exatamente 11 dígitos")));
        assertThat(alunoRepository.count()).isZero();
    }

    @Test
    void apiExigeLoginESwaggerResponde() throws Exception {
        // Sem login a API responde 401 com mensagem em JSON (não redireciona para a tela de login)
        mvc.perform(get("/api/turmas"))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.erro").value("Faça login para usar a API"));

        MockHttpSession session = sessaoLogada();
        mvc.perform(get("/api/turmas").session(session)).andExpect(status().isOk());
        mvc.perform(get("/api/agendamentos").session(session)).andExpect(status().isOk());

        // A documentação continua aberta
        mvc.perform(get("/v3/api-docs")).andExpect(status().isOk());
    }

    @Test
    void paginaInexistenteMostra404() throws Exception {
        mvc.perform(get("/nao-existe")).andExpect(status().isNotFound());
    }
}
