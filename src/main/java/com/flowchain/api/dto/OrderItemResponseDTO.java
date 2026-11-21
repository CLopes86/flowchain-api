
package com.flowchain.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.math.BigDecimal;

/**
 * Uma linha do pedido, tal como a API a devolve.
 *
 * Em vez do ID do produto, leva o NOME e a UNIDADE DE MEDIDA —
 * é o que faz sentido mostrar a uma pessoa:
 *   "Bacalhau — 20.50 kg"
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemResponseDTO {

    /**
     * Nome do produto (ex: "Bacalhau").
     * Vem de product.getName() — "achatámos" a relação.
     */
    private String productName;

    /**
     * Unidade de medida (ex: "kg").
     * Sem isto, a quantidade não significa nada:
     * "20.50" de quê? De kg, de caixas, de sacos?
     */
    private String unitOfMeasure;

    /**
     * Quantidade pedida.
     */
    private BigDecimal quantity;

    /**
     * Observações da linha (pode vir null).
     */
    private String notes;
}