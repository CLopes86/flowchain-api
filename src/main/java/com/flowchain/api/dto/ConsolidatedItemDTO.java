package com.flowchain.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * Uma linha da lista consolidada: o total pedido de um produto,
 * somando os pedidos de todas as unidades.
 *
 * Exemplo: { "Bacalhau", "kg", 65.00 }
 *
 * NÃO corresponde a nenhuma tabela — é uma PROJEÇÃO, ou seja,
 * o resultado de um cálculo (SUM + GROUP BY). Nasce na query
 * e vive só até à resposta.
 *
 * Cobre o RF14 (Admin) e o RF09 (Armazém): saber quanto encomendar
 * de cada produto a um fornecedor, numa dada semana.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class ConsolidatedItemDTO {

    /**
     * Nome do produto (ex: "Bacalhau").
     */
    private String productName;

    /**
     * Unidade de medida (ex: "kg").
     * Sem isto o total não significa nada: 65 de quê?
     */
    private String unitOfMeasure;

    /**
     * Soma das quantidades pedidas por todas as unidades.
     *
     * BigDecimal — e aqui a precisão importa ainda mais:
     * estamos a SOMAR dezenas de valores. Com double, os
     * pequenos erros de arredondamento acumulavam-se e o
     * total vinha errado.
     */
    private BigDecimal totalQuantity;
}