package com.example.futvolei.repository;

import com.example.futvolei.model.Aluno;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository para Alunos
 * Responsável por operações CRUD e queries customizadas para alunos
 */
@Repository
public interface AlunoRepository extends JpaRepository<Aluno, Long> {

    /**
     * Busca aluno por CPF
     * CPF é único, então retorna Optional
     *
     * @param cpf CPF do aluno
     * @return Optional<Aluno>
     */
    @Transactional(readOnly = true)
    Optional<Aluno> findByCpf(String cpf);

    /**
     * Verifica se CPF já está cadastrado
     * Útil para validação em controllers
     *
     * @param cpf CPF a verificar
     * @return true se existe, false caso contrário
     */
    @Transactional(readOnly = true)
    boolean existsByCpf(String cpf);

    /**
     * Busca aluno por email
     * Email é único, então retorna Optional
     *
     * @param email Email do aluno
     * @return Optional<Aluno>
     */
    @Transactional(readOnly = true)
    Optional<Aluno> findByEmail(String email);

    /**
     * Verifica se email já está cadastrado
     *
     * @param email Email a verificar
     * @return true se existe, false caso contrário
     */
    @Transactional(readOnly = true)
    boolean existsByEmail(String email);

    /**
     * Busca alunos por nome (parcial, case-insensitive)
     * Exemplo: "João" busca "João Silva"
     *
     * @param nome Parte do nome a buscar
     * @return Lista de alunos encontrados
     */
    @Transactional(readOnly = true)
    List<Aluno> findByNomeCompletoContainingIgnoreCase(String nome);

    /**
     * Busca alunos por status
     *
     * @param status Status (ATIVO, INATIVO, SUSPENSO)
     * @return Lista de alunos com o status
     */
    @Transactional(readOnly = true)
    List<Aluno> findByStatus(String status);

    /**
     * Query customizada: Busca alunos de uma turma específica
     * Usando JoinTable (turma_alunos)
     *
     * @param turmaId ID da turma
     * @return Lista de alunos da turma
     */
    @Query("SELECT a FROM Aluno a JOIN a.turmas t WHERE t.id = :turmaId")
    @Transactional(readOnly = true)
    List<Aluno> buscarAlunosPorTurma(@Param("turmaId") Long turmaId);

    /**
     * Query customizada: Busca alunos que têm agendamentos
     *
     * @return Lista de alunos com pelo menos um agendamento
     */
    @Query("SELECT DISTINCT a FROM Aluno a JOIN a.agendamentos")
    @Transactional(readOnly = true)
    List<Aluno> buscarAlunosComAgendamentos();

    /**
     * Query customizada: Busca alunos cadastrados após uma data
     *
     * @param data Data no formato String (yyyy-MM-dd)
     * @return Lista de alunos cadastrados após a data
     */
    @Query("SELECT a FROM Aluno a WHERE DATE(a.dataCriacao) >= :data ORDER BY a.dataCriacao DESC")
    @Transactional(readOnly = true)
    List<Aluno> buscarAlunosCadastradosApos(@Param("data") String data);

    /**
     * Query customizada: Conta alunos ativos
     * Útil para dashboard
     *
     * @return Quantidade de alunos ativos
     */
    @Query("SELECT COUNT(a) FROM Aluno a WHERE a.status = 'ATIVO'")
    long countAtivos();

    /**
     * Query customizada: Alunos por intervalo de data de cadastro
     *
     * @param dataInicio Data inicial (yyyy-MM-dd)
     * @param dataFim Data final (yyyy-MM-dd)
     * @return Lista de alunos cadastrados no período
     */
    @Query("SELECT a FROM Aluno a WHERE DATE(a.dataCriacao) BETWEEN :dataInicio AND :dataFim")
    @Transactional(readOnly = true)
    List<Aluno> buscarAlunosEntreDatas(@Param("dataInicio") String dataInicio,
                                       @Param("dataFim") String dataFim);
}