package com.example.futvolei.model;

import com.fasterxml.jackson.annotation.JsonIgnore;
import com.fasterxml.jackson.annotation.JsonProperty;
import jakarta.persistence.*;
import jakarta.validation.constraints.*;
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
@Table(name = "alunos", indexes = {
        @Index(name = "idx_aluno_cpf", columnList = "cpf", unique = true),
        @Index(name = "idx_aluno_email", columnList = "email", unique = true)
})
public class Aluno {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    @Column(name = "id")
    private Long id;

    @Column(name = "nome_completo", nullable = false, length = 100)
    @NotBlank(message = "Nome completo é obrigatório")
    @Size(min = 5, max = 100, message = "Nome deve ter entre 5 e 100 caracteres")
    private String nomeCompleto;

    @Column(name = "cpf", nullable = false, length = 11, unique = true)
    @NotBlank(message = "CPF é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos")
    private String cpf;

    @Column(name = "email", nullable = false, length = 100, unique = true)
    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    private String email;

    @JsonProperty(access = JsonProperty.Access.WRITE_ONLY)
    @ToString.Exclude  // ✅ Não mostra senha em logs
    @Column(name = "senha", nullable = false, length = 100)
    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 8, message = "Senha deve ter mínimo 8 caracteres")
    private String senha;

    @Column(name = "telefone", length = 11)
    @Pattern(regexp = "^\\d{10,11}$", message = "Telefone inválido")
    private String telefone;

    @Column(name = "data_nascimento")
    private String dataNascimento;

    @Column(name = "endereco", length = 255)
    private String endereco;

    /**
     * Status: ATIVO, INATIVO, SUSPENSO
     */
    @Column(name = "status", nullable = false, length = 20)
    @Builder.Default
    private String status = "ATIVO";

    @Column(name = "data_criacao", nullable = false, updatable = false)
    @CreationTimestamp
    private LocalDateTime dataCriacao;

    @Column(name = "data_atualizacao")
    @UpdateTimestamp
    private LocalDateTime dataAtualizacao;

    /**
     * Relacionamento: Aluno participa de múltiplas Turmas
     */
    @ManyToMany(mappedBy = "alunos", cascade = {CascadeType.PERSIST, CascadeType.MERGE})
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Set<Turma> turmas = new HashSet<>();

    /**
     * Relacionamento: Aluno pode ter múltiplos Agendamentos
     */
    @OneToMany(mappedBy = "aluno", cascade = CascadeType.ALL, orphanRemoval = true)
    @Builder.Default
    @ToString.Exclude
    @EqualsAndHashCode.Exclude
    @JsonIgnore
    private Set<Agendamento> agendamentos = new HashSet<>();
}