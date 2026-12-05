package com.example.futvolei.dtos;

import lombok.AllArgsConstructor;
import lombok.Builder;
import lombok.Data;
import lombok.NoArgsConstructor;

import java.util.List;

/**
 * DTO para respostas paginadas
 * Utilizado em listas grandes
 */
@Data
@AllArgsConstructor
@NoArgsConstructor
@Builder
public class PaginacaoDto<T> {

    /**
     * Página atual (começa em 0)
     */
    private Integer paginaAtual;

    /**
     * Total de páginas
     */
    private Integer totalPaginas;

    /**
     * Tamanho da página
     */
    private Integer tamanho;

    /**
     * Total de elementos
     */
    private Long totalElementos;

    /**
     * Dados da página
     */
    private List<T> conteudo;

    /**
     * Indica se é a última página
     */
    private Boolean ultimaPagina;

    /**
     * Indica se é a primeira página
     */
    private Boolean primeiraPagina;
}