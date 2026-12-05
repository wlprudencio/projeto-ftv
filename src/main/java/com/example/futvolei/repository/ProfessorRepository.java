package com.example.futvolei.repository;

import com.example.futvolei.model.Professor;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;

/**
 * Repository para Professores
 * Responsável por operações CRUD e queries customizadas para professores
 */
@Repository
public interface ProfessorRepository extends JpaRepository<Professor, Long> {

    /**
     * Busca professor por CPF
     *
     * @param cpf CPF do professor
     * @return Optional<Professor>
     */
    @Transactional(readOnly = true)
    Optional<Professor> findByCpf(String cpf);

    /**
     * Verifica se CPF já está cadastrado
     *
     * @param cpf CPF a verificar
     * @return true se existe
     */
    @Transactional(readOnly = true)
    boolean existsByCpf(String cpf);

    /**
     * Busca professor por email
     *
     * @param email Email do professor
     * @return Optional<Professor>
     */
    @Transactional(readOnly = true)
    Optional<Professor> findByEmail(String email);

    /**
     * Verifica se email já está cadastrado
     *
     * @param email Email a verificar
     * @return true se existe
     */
    @Transactional(readOnly = true)
    boolean existsByEmail(String email);

    /**
     * Busca professores por especialidade
     * Exemplo: "FUTSAL", "VOLEI", "INTERMEDIARIO", "AVANCADO"
     *
     * @param especialidade Especialidade do professor
     * @return Lista de professores com essa especialidade
     */
    @Transactional(readOnly = true)
    List<Professor> findByEspecialidade(String especialidade);

    /**
     * Busca professores por status
     *
     * @param status Status (ATIVO, INATIVO, LICENÇA, AFASTADO)
     * @return Lista de professores com o status
     */
    @Transactional(readOnly = true)
    List<Professor> findByStatus(String status);

    /**
     * Busca professor por nome (parcial)
     *
     * @param nome Parte do nome
     * @return Lista de professores encontrados
     */
    @Transactional(readOnly = true)
    List<Professor> findByNomeCompletoContainingIgnoreCase(String nome);

    /**
     * Query customizada: Busca professores que lecionam uma turma
     *
     * @param turmaId ID da turma
     * @return Optional com o professor
     */
    @Query("SELECT p FROM Professor p JOIN p.turmas t WHERE t.id = :turmaId")
    @Transactional(readOnly = true)
    Optional<Professor> buscarProfessorDaTurma(@Param("turmaId") Long turmaId);

    /**
     * Query customizada: Busca professores com turmas ativas
     *
     * @return Lista de professores que têm turmas ativas
     */
    @Query("SELECT DISTINCT p FROM Professor p JOIN p.turmas t WHERE t.status = 'ATIVA' AND p.status = 'ATIVO'")
    @Transactional(readOnly = true)
    List<Professor> buscarProfessoresComTurmasAtivas();

    /**
     * Query customizada: Busca professores com agendamentos em uma data
     *
     * @param data Data no formato String (yyyy-MM-dd)
     * @return Lista de professores com agendamentos na data
     */
    @Query("SELECT DISTINCT p FROM Professor p JOIN p.agendamentos a WHERE DATE(a.data) = :data")
    @Transactional(readOnly = true)
    List<Professor> buscarProfessoresComAgendamentosNaData(@Param("data") String data);

    /**
     * Query customizada: Conta professores ativos
     *
     * @return Quantidade de professores ativos
     */
    @Query("SELECT COUNT(p) FROM Professor p WHERE p.status = 'ATIVO'")
    long countAtivos();

    /**
     * Query customizada: Busca professores por CREF
     *
     * @param cref Número do CREF
     * @return Optional<Professor>
     */
    @Query("SELECT p FROM Professor p WHERE p.cref = :cref")
    @Transactional(readOnly = true)
    Optional<Professor> buscarPorCref(@Param("cref") String cref);

    /**
     * Query customizada: Ranking de professores por quantidade de turmas
     *
     * @return Lista de professores ordenados por número de turmas (descending)
     */
    @Query("SELECT p FROM Professor p LEFT JOIN p.turmas t GROUP BY p.id ORDER BY COUNT(t) DESC")
    @Transactional(readOnly = true)
    List<Professor> buscarProfessoresPorQuantidadeTurmas();
}