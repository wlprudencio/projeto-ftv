package com.example.futvolei.dtos;

import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para operações com turmas
 * Utilizado em cadastro, atualização e respostas API
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class TurmaDto {

    private Long id;

    /**
     * Nível da turma (INICIANTE, INTERMEDIARIO, AVANCADO)
     */
    @NotBlank(message = "Nível é obrigatório")
    private String nivel;

    /**
     * ID do professor responsável
     */
    @NotNull(message = "Professor é obrigatório")
    private Long professorId;

    /**
     * Nome descritivo da turma
     */
    @NotBlank(message = "Nome da turma é obrigatório")
    @Size(min = 3, max = 100, message = "Nome deve ter entre 3 e 100 caracteres")
    private String nome;

    /**
     * Horário da turma (ex: "14:30")
     */
    @NotBlank(message = "Horário é obrigatório")
    private String horario;

    /**
     * Dia da semana (SEGUNDA, TERCA, QUARTA, QUINTA, SEXTA, SABADO, DOMINGO)
     */
    @NotBlank(message = "Dia da semana é obrigatório")
    private String diaSemana;

    /**
     * Capacidade máxima da turma
     */
    @NotNull(message = "Capacidade é obrigatória")
    private Integer capacidade;

    /**
     * Quantidade de alunos matriculados
     */
    private Integer alunosMatriculados;

    /**
     * Status da turma (ATIVA, CANCELADA, PAUSADA)
     */
    private String status;

    /**
     * Lista de IDs dos alunos matriculados
     */
    private List<Long> alunoIds;

    /**
     * Nome do professor (apenas leitura)
     */
    private String nomeProfessor;

    /**
     * Data de criação (apenas leitura)
     */
    private String dataCriacao;
}