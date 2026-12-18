package com.example.futvolei.controller;

import com.example.futvolei.config.LoginInterceptor;
import com.example.futvolei.dtos.UsuarioDto;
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
import org.springframework.mock.web.MockHttpSession;
import org.springframework.test.web.servlet.MockMvc;
import org.springframework.transaction.support.TransactionTemplate;

import java.time.LocalDateTime;

import static org.assertj.core.api.Assertions.assertThat;
import static org.hamcrest.Matchers.containsString;
import static org.springframework.security.test.web.servlet.request.SecurityMockMvcRequestPostProcessors.csrf;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.post;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

/**
 * Testes das telas de turmas: criação, edição, matrícula (com limite de vagas), remoção e exclusão.
 */
@SpringBootTest
@AutoConfigureMockMvc
class TurmaWebTest {

    @Autowired private MockMvc mvc;
    @Autowired private UsuarioServico usuarioServico;
    @Autowired private UsuarioRepository usuarioRepository;
    @Autowired private AlunoRepository alunoRepository;
    @Autowired private ProfessorRepository professorRepository;
    @Autowired private TurmaRepository turmaRepository;
    @Autowired private AgendamentoRepository agendamentoRepository;
    @Autowired private TransactionTemplate tx;

    private MockHttpSession session;
    private Professor professor;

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

        professor = professorRepository.save(Professor.builder()
                .nomeCompleto("Marcos Professor").cpf("99988877766").email("marcos@ftv.com")
                .senha("senhaProf1").telefone("21999998888").especialidade("AVANCADO")
                .dataContratacao(LocalDateTime.now()).build());
    }

    private Aluno novoAluno(String nome, String cpf, String email) {
        return alunoRepository.save(Aluno.builder()
                .nomeCompleto(nome).cpf(cpf).email(email).senha("senhaAluno1").build());
    }

    private Long criarTurmaPeloFormulario(String nome, int vagas) throws Exception {
        mvc.perform(post("/turmas").session(session).with(csrf())
                        .param("nome", nome).param("nivel", "INICIANTE").param("professor", professor.getId().toString())
                        .param("diaSemana", "SABADO").param("horario", "07:00")
                        .param("capacidade", String.valueOf(vagas)).param("local", "Quadra 1").param("status", "ATIVA"))
                .andExpect(status().is3xxRedirection());
        return turmaRepository.findAll().stream().filter(t -> t.getNome().equals(nome)).findFirst().orElseThrow().getId();
    }

    private int matriculados(Long turmaId) {
        return tx.execute(s -> turmaRepository.findById(turmaId).orElseThrow().getAlunos().size());
    }

    @Test
    void telasDeTurmaExigemLogin() throws Exception {
        mvc.perform(get("/turmas")).andExpect(redirectedUrl("/auth/login"));
        mvc.perform(get("/turmas/nova")).andExpect(redirectedUrl("/auth/login"));
    }

    @Test
    void criaTurmaEMostraNaListaENaApi() throws Exception {
        Long id = criarTurmaPeloFormulario("Iniciantes da manhã", 10);

        Turma turma = turmaRepository.findById(id).orElseThrow();
        assertThat(turma.getProfessor().getId()).isEqualTo(professor.getId());
        assertThat(turma.getDiaSemana()).isEqualTo(Turma.DiaSemana.SABADO);

        mvc.perform(get("/turmas").session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Iniciantes da manhã")))
                .andExpect(content().string(containsString("Sábado")));

        mvc.perform(get("/turmas/" + id).session(session))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Marcos Professor")));

        // A API também passou a listar as turmas (antes devolvia sempre lista vazia)
        mvc.perform(get("/api/turmas").session(session))
                .andExpect(jsonPath("$[0].nome").value("Iniciantes da manhã"))
                .andExpect(jsonPath("$[0].professor.senha").doesNotExist());
    }

    @Test
    void formularioVazioMostraErros() throws Exception {
        mvc.perform(post("/turmas").session(session).with(csrf()).param("nome", "").param("professor", ""))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("Nome da turma é obrigatório")))
                .andExpect(content().string(containsString("Professor é obrigatório")));
        assertThat(turmaRepository.count()).isZero();
    }

    @Test
    void matriculaRespeitaLimiteDeVagasERemove() throws Exception {
        Long id = criarTurmaPeloFormulario("Turma pequena", 1);
        Aluno ana = novoAluno("Ana Beatriz Souza", "11111111111", "ana@ftv.com");
        Aluno bruno = novoAluno("Bruno Carvalho", "22222222222", "bruno@ftv.com");

        mvc.perform(post("/turmas/" + id + "/matricular").session(session).with(csrf()).param("alunoId", ana.getId().toString()))
                .andExpect(redirectedUrl("/turmas/" + id))
                .andExpect(flash().attribute("sucesso", "Aluno matriculado!"));
        assertThat(matriculados(id)).isEqualTo(1);

        // Turma com 1 vaga já ocupada: a segunda matrícula é recusada
        mvc.perform(post("/turmas/" + id + "/matricular").session(session).with(csrf()).param("alunoId", bruno.getId().toString()))
                .andExpect(flash().attribute("erro", "A turma está cheia"));
        assertThat(matriculados(id)).isEqualTo(1);

        mvc.perform(post("/turmas/" + id + "/remover/" + ana.getId()).session(session).with(csrf()))
                .andExpect(flash().attribute("sucesso", "Aluno removido da turma."));
        assertThat(matriculados(id)).isZero();
    }

    @Test
    void edicaoNaoDeixaCapacidadeMenorQueMatriculados() throws Exception {
        Long id = criarTurmaPeloFormulario("Turma noturna", 5);
        novoAluno("Carla Mendes", "33333333333", "carla@ftv.com");
        Aluno dani = novoAluno("Daniel Rocha", "44444444444", "dani@ftv.com");
        Aluno edu = novoAluno("Eduardo Lima", "55555555555", "edu@ftv.com");
        for (Aluno a : new Aluno[]{dani, edu}) {
            mvc.perform(post("/turmas/" + id + "/matricular").session(session).with(csrf()).param("alunoId", a.getId().toString()));
        }

        mvc.perform(post("/turmas/atualizar/" + id).session(session).with(csrf())
                        .param("nome", "Turma noturna").param("nivel", "INTERMEDIARIO").param("professor", professor.getId().toString())
                        .param("diaSemana", "TERCA").param("horario", "19:00")
                        .param("capacidade", "1").param("local", "Quadra 2").param("status", "ATIVA"))
                .andExpect(status().isOk())
                .andExpect(content().string(containsString("A capacidade não pode ser menor")));

        mvc.perform(post("/turmas/atualizar/" + id).session(session).with(csrf())
                        .param("nome", "Turma noturna").param("nivel", "INTERMEDIARIO").param("professor", professor.getId().toString())
                        .param("diaSemana", "TERCA").param("horario", "19:00")
                        .param("capacidade", "8").param("local", "Quadra 2").param("status", "ATIVA"))
                .andExpect(redirectedUrl("/turmas/" + id));

        Turma editada = turmaRepository.findById(id).orElseThrow();
        assertThat(editada.getCapacidade()).isEqualTo(8);
        assertThat(editada.getNivel()).isEqualTo(Turma.Nivel.INTERMEDIARIO);
        assertThat(editada.getDiaSemana()).isEqualTo(Turma.DiaSemana.TERCA);
    }

    @Test
    void excluiTurma() throws Exception {
        Long id = criarTurmaPeloFormulario("Turma para excluir", 4);
        mvc.perform(post("/turmas/deletar/" + id).session(session).with(csrf()))
                .andExpect(redirectedUrl("/turmas"));
        assertThat(turmaRepository.existsById(id)).isFalse();
    }

    @Test
    void excluiAlunoMatriculadoTirandoDaTurma() throws Exception {
        Long turmaId = criarTurmaPeloFormulario("Turma com aluno", 4);
        Aluno aluno = novoAluno("Beatriz Lima Rocha", "12345678901", "beatriz@ftv.com");
        mvc.perform(post("/turmas/" + turmaId + "/matricular").session(session).with(csrf())
                .param("alunoId", aluno.getId().toString()));
        assertThat(matriculados(turmaId)).isEqualTo(1);

        // Antes da correção o banco recusava a exclusão (a matrícula prendia o aluno)
        mvc.perform(post("/alunos/deletar/" + aluno.getId()).session(session).with(csrf()))
                .andExpect(redirectedUrl("/alunos"))
                .andExpect(flash().attribute("sucesso", "Aluno excluído."));
        assertThat(alunoRepository.existsById(aluno.getId())).isFalse();
        assertThat(matriculados(turmaId)).isZero();
        assertThat(turmaRepository.existsById(turmaId)).isTrue();
    }
}
