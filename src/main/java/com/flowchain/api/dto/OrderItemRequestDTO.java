package com.flowchain.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.DecimalMin;

import java.math.BigDecimal;
import java.util.UUID;

/**
 * Uma linha do pedido, tal como o cliente a envia.
 *
 * { "productId": "...", "quantity": 20.5, "notes": "se possível" }
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class OrderItemRequestDTO {

    /**
     * ID do produto pedido.
     *
     * @NotNull (e não @NotBlank): o @NotBlank é só para Strings
     * — verifica que não está vazia nem só com espaços.
     * Para um UUID, o que faz sentido verificar é se veio ou não.
     */
    @NotNull(message = "O produto é obrigatório")
    private UUID productId;

    /**
     * Quantidade pedida.
     *
     * BigDecimal e nunca double — precisão exata em quantidades.
     *
     * @DecimalMin("0.01") → tem de ser maior que zero.
     * Pedir "0 kg de bacalhau" não faz sentido nenhum,
     * e negativo muito menos.
     */
    @NotNull(message = "A quantidade é obrigatória")
    @DecimalMin(value = "0.01", message = "A quantidade tem de ser maior que zero")
    private BigDecimal quantity;

    /**
     * Observações — opcional, por isso sem validação.
     */
    private String notes;
}