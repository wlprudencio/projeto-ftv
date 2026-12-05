package com.example.futvolei.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;
import java.time.LocalDateTime;

/**
 * DTO padrão para respostas da API
 * Utilizado em operações bem-sucedidas e com erro
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class ResponseDto<T> {

    /**
     * Status do código HTTP
     */
    private Integer status;

    /**
     * Mensagem descritiva
     */
    private String mensagem;

    /**
     * Dados da resposta (genérico)
     */
    private T dados;

    /**
     * Timestamp da resposta
     */
    @Builder.Default
    private LocalDateTime timestamp = LocalDateTime.now();

    /**
     * Construtor para sucesso
     */
    public static <T> ResponseDto<T> sucesso(T dados, String mensagem) {
        return ResponseDto.<T>builder()
                .status(200)
                .mensagem(mensagem)
                .dados(dados)
                .build();
    }

    /**
     * Construtor para erro
     */
    public static <T> ResponseDto<T> erro(Integer status, String mensagem) {
        return ResponseDto.<T>builder()
                .status(status)
                .mensagem(mensagem)
                .dados(null)
                .build();
    }

    /**
     * Construtor para criado
     */
    public static <T> ResponseDto<T> criado(T dados) {
        return ResponseDto.<T>builder()
                .status(201)
                .mensagem("Recurso criado com sucesso")
                .dados(dados)
                .build();
    }

    /**
     * Construtor para não encontrado
     */
    public static <T> ResponseDto<T> naoEncontrado(String mensagem) {
        return ResponseDto.<T>builder()
                .status(404)
                .mensagem(mensagem)
                .dados(null)
                .build();
    }
}