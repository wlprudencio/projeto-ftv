package com.example.futvolei.dtos;

import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Size;
import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para operações de autenticação e registro de usuário
 * Utilizado em login e registro
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class UsuarioDto {

    @NotBlank(message = "Email é obrigatório")
    @Email(message = "Email deve ser válido")
    @Size(max = 100, message = "Email não pode ter mais de 100 caracteres")
    private String email;

    @NotBlank(message = "Senha é obrigatória")
    @Size(min = 8, max = 50, message = "Senha deve ter entre 8 e 50 caracteres")
    private String senha;

    /**
     * Confirmação de senha (usado no registro)
     */
    @NotBlank(message = "Confirmação de senha é obrigatória")
    private String confirmarSenha;
}