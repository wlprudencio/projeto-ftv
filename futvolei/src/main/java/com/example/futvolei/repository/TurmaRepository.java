package com.example.futvolei.repository;

import com.example.futvolei.model.Turma;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository para Turmas
 * Responsável por operações CRUD e queries customizadas para turmas
 */
@Repository
public interface TurmaRepository extends JpaRepository<Turma, Long> {

    /**
     * Busca turmas por nome (parcial)
     *
     * @param nome Parte do nome da turma
     * @return Lista de turmas encontradas
     */
    @Transactional(readOnly = true)
    List<Turma> findByNomeContainingIgnoreCase(String nome);

    /**
     * Busca turmas por nível
     *
     * @param nivel Nível (INICIANTE, INTERMEDIARIO, AVANCADO)
     * @return Lista de turmas do nível
     */
    @Transactional(readOnly = true)
    List<Turma> findByNivel(Turma.Nivel nivel);

    /**
     * Busca turmas por dia da semana
     * Exemplo: trazer todas as turmas de segunda-feira
     *
     * @param diaSemana Dia da semana
     * @return Lista de turmas no dia
     */
    @Transactional(readOnly = true)
    List<Turma> findByDiaSemana(Turma.DiaSemana diaSemana);

    /**
     * Busca turmas por status
     *
     * @param status Status (ATIVA, CANCELADA, PAUSADA, FINALIZADA)
     * @return Lista de turmas com o status
     */
    @Transactional(readOnly = true)
    List<Turma> findByStatus(String status);

    /**
     * Busca turmas de um professor
     *
     * @param professorId ID do professor
     * @return Lista de turmas do professor
     */
    @Transactional(readOnly = true)
    List<Turma> findByProfessor_Id(Long professorId);

    /**
     * Query customizada: Busca turmas com vagas disponíveis
     * Retorna turmas cujo número de alunos < capacidade
     *
     * @return Lista de turmas com vagas
     */
    @Query("SELECT t FROM Turma t WHERE SIZE(t.alunos) < t.capacidade AND t.status = 'ATIVA'")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasComVagas();

    /**
     * Query customizada: Busca turmas com vaga específica
     *
     * @return Lista de turmas com pelo menos uma vaga
     */
    @Query("SELECT t FROM Turma t WHERE SIZE(t.alunos) < t.capacidade")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasComVagasDisponíveis();

    /**
     * Query customizada: Busca turmas cheias
     * (número de alunos = capacidade)
     *
     * @return Lista de turmas cheias
     */
    @Query("SELECT t FROM Turma t WHERE SIZE(t.alunos) = t.capacidade")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasCheia();

    /**
     * Query customizada: Busca turmas por nível e dia da semana
     *
     * @param nivel Nível da turma
     * @param diaSemana Dia da semana
     * @return Lista de turmas que combinam os critérios
     */
    @Query("SELECT t FROM Turma t WHERE t.nivel = :nivel AND t.diaSemana = :diaSemana AND t.status = 'ATIVA'")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasPorNivelEDia(@Param("nivel") Turma.Nivel nivel,
                                         @Param("diaSemana") Turma.DiaSemana diaSemana);

    /**
     * Query customizada: Conta turmas ativas
     *
     * @return Quantidade de turmas ativas
     */
    @Query("SELECT COUNT(t) FROM Turma t WHERE t.status = 'ATIVA'")
    long countAtivas();

    /**
     * Query customizada: Busca turmas que um aluno participa
     *
     * @param alunoId ID do aluno
     * @return Lista de turmas do aluno
     */
    @Query("SELECT t FROM Turma t JOIN t.alunos a WHERE a.id = :alunoId")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasDoAluno(@Param("alunoId") Long alunoId);

    /**
     * Query customizada: Busca turma e verifica se aluno está matriculado
     *
     * @param turmaId ID da turma
     * @param alunoId ID do aluno
     * @return true se aluno está na turma
     */
    @Query("SELECT CASE WHEN COUNT(a) > 0 THEN true ELSE false END FROM Turma t JOIN t.alunos a WHERE t.id = :turmaId AND a.id = :alunoId")
    @Transactional(readOnly = true)
    boolean alunoEstaMatriculado(@Param("turmaId") Long turmaId, @Param("alunoId") Long alunoId);

    /**
     * Query customizada: Turmas por intervalo de data de criação
     *
     * @param dataInicio Data inicial
     * @param dataFim Data final
     * @return Lista de turmas criadas no período
     */
    @Query("SELECT t FROM Turma t WHERE DATE(t.dataCriacao) BETWEEN :dataInicio AND :dataFim")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasEntreDatas(@Param("dataInicio") String dataInicio,
                                       @Param("dataFim") String dataFim);

    /**
     * Query customizada: Top turmas por ocupação (lotação)
     *
     * @return Lista ordered by lotação
     */
    @Query("SELECT t FROM Turma t ORDER BY SIZE(t.alunos) DESC")
    @Transactional(readOnly = true)
    List<Turma> buscarTurmasComMaiorLotacao();
}