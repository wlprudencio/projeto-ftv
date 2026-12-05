package com.example.futvolei.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.time.LocalDate;
import java.time.LocalTime;

/**
 * DTO para operações com agendamentos
 * Utilizado em cadastro, atualização e respostas API
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AgendamentoDto {

    private Long id;

    /**
     * Turma associada ao agendamento
     */
    @NotNull(message = "Turma é obrigatória")
    private Long turmaId;

    /**
     * Data do agendamento
     */
    @NotNull(message = "Data é obrigatória")
    private LocalDate data;

    /**
     * Hora de início
     */
    @NotNull(message = "Hora de início é obrigatória")
    private LocalTime hora;

    /**
     * Hora de término
     */
    private LocalTime horaTermino;

    /**
     * Nível (INICIANTE, INTERMEDIARIO, AVANCADO)
     */
    @NotBlank(message = "Nível é obrigatório")
    private String nivel;

    /**
     * Descrição do agendamento (opcional)
     */
    private String descricao;

    /**
     * Local/quadra onde ocorrerá
     */
    @NotBlank(message = "Local é obrigatório")
    private String local;

    /**
     * Número máximo de participantes
     */
    private Integer capacidade;

    /**
     * Status do agendamento (AGENDADO, CONFIRMADO, CANCELADO, CONCLUIDO)
     */
    private String status;

    /**
     * Professor responsável (ID)
     */
    private Long professorId;

    /**
     * Nome do professor (apenas leitura)
     */
    private String nomeProfessor;

    /**
     * Data de criação (apenas leitura)
     */
    private String dataCriacao;

    /**
     * Permite verificar se o agendamento está no passado
     */
    private Boolean estaNoPassado;
}