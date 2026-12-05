package com.example.futvolei.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import jakarta.persistence.*;
import jakarta.validation.constraints.Min;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.NotNull;
import lombok.*;
import org.hibernate.annotations.CreationTimestamp;
import org.hibernate.annotations.UpdateTimestamp;

import java.time.LocalDateTime;
import java.util.HashSet;
import java.util.Set;

@Data
@NoArgsConstructor
@AllArgsConstructor
@Builder
@Entity
@Table(name = "turmas", indexes = {
        @Index(name = "idx_turma_professor", columnList = "professor_id"),
        @Index(name = "idx_turma_nivel", columnList = "nivel")
})
public class Turma {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome", nullable = false, length = 100)
    @NotBlank(message = "Nome da turma é obrigatório")
    private String nome;

    /**
     * ✅ CORRIGIDO: Agora usa um único campo "nivel" em vez de 3 campos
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
    }

    @Column(name = "horario", nullable = false, length = 10)
    @NotBlank(message = "Horário é obrigatório")
    private String horario;

    /**
     * Dia da semana: SEGUNDA, TERCA, QUARTA, QUINTA, SEXTA, SABADO, DOMINGO
     */
    @Enumerated(EnumType.STRING)
    @Column(name = "dia_semana", nullable = false, length = 15)
    @NotNull(message = "Dia da semana é obrigatório")
    private DiaSemana diaSemana;

    /**
     * Enum de Dias da Semana
     */
    public enum DiaSemana {
        SEGUNDA("Segunda-feira"),
        TERCA("Terça-feira"),
        QUARTA("Quarta-feira"),
        QUINTA("Quinta-feira"),
        SEXTA("Sexta-feira"),
        SABADO("Sábado"),
        DOMINGO("Domingo");

        private final String descricao;

        DiaSemana(String descricao) {
            this.descricao = descricao;
        }

        public String getDescricao() {
            return descricao;
        }
    }

    @Column(name = "capacidade", nullable = false)
    @NotNull(message = "Capacidade é obrigatória")
    @Min(value = 1, message = "Capacidade mínima é 1")
    private Integer capacidade;

    /**
     * Local/Quadra onde a turma funciona
     */
    @Column(name = "local", nullable = false, length = 100)
    @NotBlank(message = "Local é obrigatório")
    private String local;

    /**
     * Status: ATIVA, CANCELADA, PAUSADA, FINALIZADA
     */
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "ATIVA";

    @Column(name = "data_criacao", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    @UpdateTimestamp
    private LocalDateTime dataAtualizacao;

    /**
     * ✅ NOVO: Relacionamento com Professor (ManyToOne)
     */
    @ManyToOne(fetch = FetchType.EAGER)
    @JoinColumn(name = "professor_id", nullable = false)
    @NotNull(message = "Professor é obrigatório")
    private Professor professor;

    /**
     * ✅ NOVO: Relacionamento com Alunos (ManyToMany)
     */
    @ManyToMany(cascade = {CascadeType.PERSIST, CascadeType.MERGE}, fetch = FetchType.LAZY)
    @JoinTable(
            name = "turma_alunos",
            joinColumns = @JoinColumn(name = "turma_id"),
            inverseJoinColumns = @JoinColumn(name = "aluno_id")
    )
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Set<Aluno> alunos = new HashSet<>();

    /**
     * ✅ NOVO: Relacionamento com Agendamentos (OneToMany)
     */
    @OneToMany(mappedBy = "turma", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Set<Agendamento> agendamentos = new HashSet<>();

    /**
     * Método auxiliar para obter quantidade de alunos
     */
    public Integer getAlunosMatriculados() {
        return alunos != null ? alunos.size() : 0;
    }

    /**
     * Método auxiliar para verificar se tem vaga
     */
    public Boolean temVaga() {
        return getAlunosMatriculados() < capacidade;
    }

    /**
     * Método auxiliar para matricular aluno
     */
    public void matricularAluno(Aluno aluno) {
        if (!temVaga()) {
            throw new IllegalStateException("Turma está cheia");
        }
        alunos.add(aluno);
        aluno.getTurmas().add(this);
    }

    /**
     * Método auxiliar para remover aluno
     */
    public void removerAluno(Aluno aluno) {
        alunos.remove(aluno);
        aluno.getTurmas().remove(this);
    }
}