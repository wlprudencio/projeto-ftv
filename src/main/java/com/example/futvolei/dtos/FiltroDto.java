package com.example.futvolei.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * DTO para parâmetros de filtro e paginação
 * Utilizado em endpoints de listagem
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class FiltroDto {

    /**
     * Página (começa em 0)
     */
    @Builder.Default
    private Integer pagina = 0;

    /**
     * Quantidade de elementos por página
     */
    @Builder.Default
    private Integer tamanho = 10;

    /**
     * Campo para ordenação
     */
    private String ordenarPor;

    /**
     * Direção da ordenação (ASC, DESC)
     */
    @Builder.Default
    private String direcao = "ASC";

    /**
     * Termo de busca genérico
     */
    private String busca;

    /**
     * Filtro por status
     */
    private String status;

    /**
     * Filtro por data inicial (formato: yyyy-MM-dd)
     */
    private String dataInicio;

    /**
     * Filtro por data final (formato: yyyy-MM-dd)
     */
    private String dataFim;

    /**
     * Filtro por nível
     */
    private String nivel;
}