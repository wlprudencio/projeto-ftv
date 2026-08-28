package com.example.futvolei.dtos;

import jakarta.validation.constraints.*;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para operações com alunos
 * Utilizado em cadastro, atualização e respostas API
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class AlunoDto {

    private Long id;

    @NotBlank(message = "Nome completo é obrigatório")
    @Size(min = 5, max = 100, message = "Nome deve ter entre 5 e 100 caracteres")
    private String nomeCompleto;

    @NotBlank(message = "CPF é obrigatório")
    @Pattern(regexp = "\\d{11}", message = "CPF deve conter exatamente 11 dígitos")
    private String cpf;

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    @Size(max = 100, message = "Email não pode ter mais de 100 caracteres")
    private String email;

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 8, max = 50, message = "Senha deve ter entre 8 e 50 caracteres")
    private String senha;

    /**
     * Confirmação de senha (usado no cadastro)
     */
    @NotBlank(message = "Confirmação de senha é obrigatória")
    private String confirmarSenha;

    /**
     * Data de registro (apenas leitura)
     */
    private String dataRegistro;

    /**
     * Status do aluno (ATIVO, INATIVO, SUSPENSO)
     */
    private String status;
}