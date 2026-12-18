package com.example.futvolei.repository;

import com.example.futvolei.model.Agendamento;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;

/**
 * Repository para Agendamentos
 * Responsável por operações CRUD e queries customizadas para agendamentos
 */
@Repository
public interface AgendamentoRepository extends JpaRepository<Agendamento, Long> {

    /**
     * Busca agendamentos por data específica
     *
     * @param data Data (LocalDate)
     * @return Lista de agendamentos na data
     */
    @Transactional(readOnly = true)
    List<Agendamento> findByData(LocalDate data);

    /**
     * Busca agendamentos por nível
     *
     * @param nivel Nível (INICIANTE, INTERMEDIARIO, AVANCADO)
     * @return Lista de agendamentos do nível
     */
    @Transactional(readOnly = true)
    List<Agendamento> findByNivel(Agendamento.Nivel nivel);

    /**
     * Busca agendamentos por status
     *
     * @param status Status (AGENDADO, CONFIRMADO, CANCELADO, CONCLUÍDO)
     * @return Lista de agendamentos com o status
     */
    @Transactional(readOnly = true)
    List<Agendamento> findByStatus(String status);

    /**
     * Busca agendamentos de um professor
     *
     * @param professorId ID do professor
     * @return Lista de agendamentos do professor
     */
    @Transactional(readOnly = true)
    List<Agendamento> findByProfessor_Id(Long professorId);

    /**
     * Busca agendamentos de uma turma
     *
     * @param turmaId ID da turma
     * @return Lista de agendamentos da turma
     */
    @Transactional(readOnly = true)
    List<Agendamento> findByTurma_Id(Long turmaId);

    /**
     * Busca agendamentos de um aluno
     *
     * @param alunoId ID do aluno
     * @return Lista de agendamentos do aluno
     */
    @Transactional(readOnly = true)
    List<Agendamento> findByAluno_Id(Long alunoId);

    /**
     * Query customizada: Busca agendamentos futuros
     * Agendamentos com data >= hoje
     *
     * @return Lista de agendamentos futuros
     */
    @Query("SELECT a FROM Agendamento a WHERE a.data >= CURRENT_DATE ORDER BY a.data ASC, a.hora ASC")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosFuturos();

    /**
     * Query customizada: Busca agendamentos passados
     * Agendamentos com data < hoje
     *
     * @return Lista de agendamentos já ocorridos
     */
    @Query("SELECT a FROM Agendamento a WHERE a.data < CURRENT_DATE ORDER BY a.data DESC")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosPassados();

    /**
     * Query customizada: Busca agendamentos de hoje
     *
     * @return Lista de agendamentos do dia atual
     */
    @Query("SELECT a FROM Agendamento a WHERE a.data = CURRENT_DATE ORDER BY a.hora ASC")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosDeHoje();

    /**
     * Query customizada: Busca agendamentos em intervalo de datas
     *
     * @param dataInicio Data inicial
     * @param dataFim Data final
     * @return Lista de agendamentos no período
     */
    @Query("SELECT a FROM Agendamento a WHERE a.data BETWEEN :dataInicio AND :dataFim ORDER BY a.data ASC")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosEntreDatas(@Param("dataInicio") LocalDate dataInicio,
                                                   @Param("dataFim") LocalDate dataFim);

    /**
     * Query customizada: Busca agendamentos de um professor em um período
     *
     * @param professorId ID do professor
     * @param dataInicio Data inicial
     * @param dataFim Data final
     * @return Lista de agendamentos do professor no período
     */
    @Query("SELECT a FROM Agendamento a WHERE a.professor.id = :professorId AND a.data BETWEEN :dataInicio AND :dataFim")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosProfessorPorPeriodo(@Param("professorId") Long professorId,
                                                            @Param("dataInicio") LocalDate dataInicio,
                                                            @Param("dataFim") LocalDate dataFim);

    /**
     * Query customizada: Busca agendamentos confirmados
     * Status = CONFIRMADO
     *
     * @return Lista de agendamentos confirmados
     */
    @Query("SELECT a FROM Agendamento a WHERE a.status = 'CONFIRMADO' AND a.data >= CURRENT_DATE")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosConfirmados();

    /**
     * Query customizada: Busca agendamentos cancelados
     *
     * @return Lista de agendamentos cancelados
     */
    @Query("SELECT a FROM Agendamento a WHERE a.status = 'CANCELADO'")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosCancelados();

    /**
     * Query customizada: Conta agendamentos em uma data
     *
     * @param data Data
     * @return Quantidade de agendamentos na data
     */
    @Query("SELECT COUNT(a) FROM Agendamento a WHERE a.data = :data")
    long countAgendamentosPorData(@Param("data") LocalDate data);

    /**
     * Query customizada: Busca agendamentos lotados
     * (número de confirmados >= capacidade)
     *
     * @return Lista de agendamentos lotados
     */
    @Query("SELECT a FROM Agendamento a WHERE (SELECT COUNT(c) FROM Agendamento c WHERE c.id = a.id AND c.status = 'CONFIRMADO') >= a.capacidade")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosLotados();

    /**
     * Query customizada: Busca agendamentos próximos (próximos 7 dias)
     *
     * @return Lista de agendamentos dos próximos 7 dias
     */
    @Query(value = "SELECT * FROM agendamento a " +
            "WHERE a.data BETWEEN CURRENT_DATE() AND DATE_ADD(CURRENT_DATE(), " +
            "INTERVAL 7 DAY) " +
            "ORDER BY a.data ASC, a.hora ASC",
            nativeQuery = true)
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosProximos7Dias();
    /**
     * Query customizada: Agendamentos com conflito de horário
     * Busca agendamentos na mesma turma, data e hora
     *
     * @param turmaId ID da turma
     * @param data Data
     * @param hora Hora (formato String HH:mm)
     * @return Lista de agendamentos em conflito
     */
    @Query("SELECT a FROM Agendamento a WHERE a.turma.id = :turmaId AND a.data = :data AND a.hora = :hora")
    @Transactional(readOnly = true)
    List<Agendamento> buscarAgendamentosEmConflito(@Param("turmaId") Long turmaId,
                                                   @Param("data") LocalDate data,
                                                   @Param("hora") String hora);
}