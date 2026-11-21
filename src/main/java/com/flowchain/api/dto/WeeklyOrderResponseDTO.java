package com.flowchain.api.dto;

import lombok.Data;
import lombok.NoArgsConstructor;
import lombok.AllArgsConstructor;

import java.time.LocalDate;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

/**
 * O pedido semanal completo, tal como a API o devolve.
 *
 * Note-se o que NÃO vai aqui: as entidades Unit, Supplier e
 * Product completas. Só os dados que o cliente precisa de ver.
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WeeklyOrderResponseDTO {

    /**
     * ID do pedido criado.
     *
     * Este sim é devolvido: o cliente precisa dele para, mais
     * tarde, consultar o pedido ou mudar o seu estado.
     */
    private UUID id;

    /**
     * Nome da unidade que fez o pedido (ex: "Gamma").
     */
    private String unitName;

    /**
     * Nome do fornecedor (ex: "Recheio").
     */
    private String supplierName;

    /**
     * Semana a que o pedido se refere.
     */
    private LocalDate weekDate;

    /**
     * Estado do pedido em String: "PENDING", "CONFIRMED", "DELIVERED".
     *
     * String em vez do enum OrderStatus — o cliente não precisa
     * de conhecer os tipos internos do nosso Java.
     * (Mesma decisão do role no LoginResponseDTO.)
     */
    private String status;

    /**
     * Data e hora de submissão.
     */
    private LocalDateTime createdAt;

    /**
     * As linhas do pedido.
     * DTO aninhado outra vez — mas agora na saída.
     */
    private List<OrderItemResponseDTO> items;
}