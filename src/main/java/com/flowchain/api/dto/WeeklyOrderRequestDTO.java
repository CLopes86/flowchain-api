package com.flowchain.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import jakarta.validation.constraints.NotNull;
import jakarta.validation.constraints.NotEmpty;

// @Valid aqui dentro de um DTO → valida também os objetos da lista
import jakarta.validation.Valid;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * O pedido semanal completo, tal como o cliente o envia.
 *
 * Cobre os requisitos RF01, RF02 e RF03 — submeter pedido
 * semanal a um fornecedor.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyOrderRequestDTO {

    /**
     * A unidade que faz o pedido.
     */
    @NotNull(message = "A unidade é obrigatória")
    private UUID unitId;

    /**
     * O fornecedor destinatário.
     */
    @NotNull(message = "O fornecedor é obrigatório")
    private UUID supplierId;

    /**
     * A semana a que o pedido se refere.
     * LocalDate (só data) — a hora não interessa aqui.
     */
    @NotNull(message = "A data da semana é obrigatória")
    private LocalDate weekDate;

    /**
     * As linhas do pedido.
     *
     * @NotEmpty → a lista não pode ser null nem vazia.
     *             Um pedido sem produtos não é um pedido.
     *
     * @Valid    → ESSENCIAL: manda o validador entrar DENTRO
     *             de cada objeto da lista e aplicar também as
     *             regras do OrderItemRequestDTO.
     *             Sem isto, as validações das linhas são ignoradas!
     */
    @NotEmpty(message = "O pedido tem de ter pelo menos um produto")
    @Valid
    private List<OrderItemRequestDTO> items;
}