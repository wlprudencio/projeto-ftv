package com.example.futvolei.model;

import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;
import org.springframework.format.annotation.DateTimeFormat;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.time.LocalTime;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "agendamentos", indexes = {
        @Index(name = "idx_agendamento_data", columnList = "data"),
        @Index(name = "idx_agendamento_turma", columnList = "turma_id"),
        @Index(name = "idx_agendamento_professor", columnList = "professor_id"),
        @Index(name = "idx_agendamento_aluno", columnList = "aluno_id")
})
public class Agendamento {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    /**
     * ✅ CORRIGIDO: Agora usa um único campo "nivel"
     * Valores: INICIANTE, INTERMEDIARIO, AVANCADO
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "nivel", nullable = false, length = 20)
    @NotNull(message = "Nível é obrigatório")
    private Nivel nivel;

    /**
     * Enum de Níveis
     */
    public enum Nivel {
        INICIANTE("Iniciante"),
        INTERMEDIARIO("Intermediário"),
        AVANCADO("Avançado");

        private final String descricao;

        Nivel(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }

        /** Mesmo nível da turma (os dois enums têm os mesmos valores). */
        public static Nivel daTurma(Turma.Nivel nivel) {
            return nivel == null ? null : Nivel.valueOf(nivel.name());
        }
    }

    /**
     * ✅ CORRIGIDO: Data agora é LocalDate, não Date com length=50
     */
    @Column(name = "data", nullable = false)
    @NotNull(message = "Data é obrigatória")
    @DateTimeFormat(iso = DateTimeFormat.ISO.DATE)
    private LocalDate data;

    /**
     * ✅ CORRIGIDO: Hora agora é LocalTime
     */
    @Column(name = "hora", nullable = false)
    @NotNull(message = "Hora é obrigatória")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime hora;

    /**
     * Hora de término (opcional)
     */
    @Column(name = "hora_termino")
    @DateTimeFormat(pattern = "HH:mm")
    private LocalTime horaTermino;

    /**
     * Local/Quadra onde ocorrerá
     */
    @Column(name = "local", nullable = false, length = 100)
    @NotBlank(message = "Local é obrigatório")
    private String local;

    /**
     * Descrição/Observações
     */
    @Column(name = "descricao", length = 500)
    private String descricao;

    /**
     * Capacidade máxima de participantes
     */
    @Column(name = "capacidade")
    @Min(value = 1, message = "Capacidade mínima é 1")
    private Integer capacidade;

    /**
     * Status: AGENDADO, CONFIRMADO, CANCELADO, CONCLUÍDO
     */
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "AGENDADO";

    @Column(name = "data_criacao", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    @UpdateTimestamp
    private LocalDateTime dataAtualizacao;

    /**
     * ✅ NOVO: Relacionamento com Turma (ManyToOne)
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "turma_id", nullable = false)
    @NotNull(message = "Turma é obrigatória")
    private Turma turma;

    /**
     * ✅ NOVO: Relacionamento com Professor (ManyToOne)
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id", nullable = false)
    @NotNull(message = "Professor é obrigatório")
    private Professor professor;

    /**
     * ✅ NOVO: Relacionamento com Aluno (ManyToOne)
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "aluno_id")
    private Aluno aluno;

    /**
     * Método auxiliar para verificar se agendamento está no passado
     */
    public Boolean estaNoPassado() {
        LocalDateTime agora = LocalDateTime.now();
        LocalDateTime agendamentoDateTime = LocalDateTime.of(data, hora);
        return agendamentoDateTime.isBefore(agora);
    }

    /**
     * Método auxiliar para verificar se agendamento é hoje
     */
    public Boolean ehHoje() {
        return data.equals(LocalDate.now());
    }

    /**
     * Método auxiliar para confirmar agendamento
     */
    public void confirmar() {
        if ("CANCELADO".equals(this.status)) {
            throw new IllegalStateException("Não pode confirmar agendamento cancelado");
        }
        this.status = "CONFIRMADO";
    }

    /**
     * Método auxiliar para cancelar agendamento
     */
    public void cancelar() {
        if (estaNoPassado()) {
            throw new IllegalStateException("Não pode cancelar agendamento no passado");
        }
        this.status = "CANCELADO";
    }
}