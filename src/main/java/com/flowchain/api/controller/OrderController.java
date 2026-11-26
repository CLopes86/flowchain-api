package com.flowchain.api.controller;

// Anotações REST do Spring:
// @RestController → classe é um controller REST (respostas em JSON)
// @RequestMapping → caminho base da URL
// @PostMapping    → endpoint para pedidos POST
// @RequestBody    → extrai o corpo (JSON) do pedido
import org.springframework.web.bind.annotation.*;

// ResponseEntity → a resposta HTTP completa (status + corpo)
import org.springframework.http.ResponseEntity;

// HttpStatus → enum com os códigos HTTP (CREATED = 201)
import org.springframework.http.HttpStatus;

// @PreAuthorize → define QUEM pode chamar este método
import org.springframework.security.access.prepost.PreAuthorize;

// @Valid → ativa as validações declaradas no DTO
import jakarta.validation.Valid;

import com.flowchain.api.dto.WeeklyOrderRequestDTO;
import com.flowchain.api.dto.WeeklyOrderResponseDTO;
import com.flowchain.api.service.OrderService;

/**
 * Controller dos pedidos semanais.
 *
 * Endpoint disponível:
 *   POST /api/orders → submete um pedido semanal (RF01, RF02, RF03)
 *
 * Não tem lógica de negócio: recebe o pedido, chama o
 * OrderService e devolve a resposta.
 */
@RestController
@RequestMapping("/api/orders")
public class OrderController {

    /**
     * Injeção de dependência por construtor.
     * O Spring vai ao contentor buscar o OrderService e passa-o aqui.
     */
    private final OrderService orderService;

    public OrderController(OrderService orderService) {
        this.orderService = orderService;
    }

    /**
     * Submete um novo pedido semanal.
     *
     * HTTP Method: POST
     * URL: /api/orders
     * Body: { unitId, supplierId, weekDate, items: [...] }
     * Resposta: 201 Created + o pedido criado
     *           400 Bad Request se os dados forem inválidos
     *           403 Forbidden se o role não permitir
     *
     * @PreAuthorize → hasAnyRole aceita vários papéis de uma vez.
     * Equivale a hasRole('UNIT') or hasRole('ADMIN'), mas mais legível.
     * Lembra-te: o prefixo "ROLE_" é acrescentado automaticamente.
     *
     * @Valid → valida o DTO E, graças ao @Valid no campo items,
     * também cada linha do pedido (validação em cascata).
     */
    @PreAuthorize("hasAnyRole('UNIT', 'ADMIN')")
    @PostMapping
    public ResponseEntity<WeeklyOrderResponseDTO> createOrder(
            @Valid @RequestBody WeeklyOrderRequestDTO dto) {

        // Toda a lógica está no Service
        WeeklyOrderResponseDTO response = orderService.createOrder(dto);

        // 201 Created — o código correto quando se cria um recurso novo
        return ResponseEntity.status(HttpStatus.CREATED).body(response);
    }
}
