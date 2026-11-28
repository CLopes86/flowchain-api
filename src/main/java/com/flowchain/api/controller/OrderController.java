package com.flowchain.api.controller;

// Anotações REST do Spring:
// @RestController → classe é um controller REST (respostas em JSON)
// @RequestMapping → caminho base da URL
// @PostMapping / @GetMapping → endpoints por método HTTP
// @RequestBody    → extrai o corpo (JSON) do pedido
// @RequestParam   → extrai parâmetros da query string (?nome=valor)
import org.springframework.web.bind.annotation.*;

// ResponseEntity → a resposta HTTP completa (status + corpo)
import org.springframework.http.ResponseEntity;

// HttpStatus → enum com os códigos HTTP (CREATED = 201)
import org.springframework.http.HttpStatus;

// @PreAuthorize → define QUEM pode chamar cada método
import org.springframework.security.access.prepost.PreAuthorize;

// @DateTimeFormat — diz ao Spring como interpretar a data que vem em texto
import org.springframework.format.annotation.DateTimeFormat;

// @Valid → ativa as validações declaradas no DTO
import jakarta.validation.Valid;

import com.flowchain.api.dto.WeeklyOrderRequestDTO;
import com.flowchain.api.dto.WeeklyOrderResponseDTO;
import com.flowchain.api.dto.ConsolidatedItemDTO;
import com.flowchain.api.service.OrderService;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Controller dos pedidos semanais.
 *
 * Endpoints disponíveis:
 *   POST /api/orders              → submete um pedido semanal (RF01-03)
 *   GET  /api/orders/consolidated → lista consolidada por fornecedor
 *                                   (RF14 Admin, RF09 Armazém)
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
     * Quem submete pedidos são as unidades (e o Admin, por ter
     * visão total). Lembra-te: o prefixo "ROLE_" é acrescentado
     * automaticamente.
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

    /**
     * Lista consolidada de pedidos a um fornecedor, numa semana.
     *
     * HTTP Method: GET
     * URL: /api/orders/consolidated?supplierId=<uuid>&weekDate=2026-11-30
     * Resposta: 200 OK + lista de produtos com quantidades totais
     *           400 Bad Request se o fornecedor não existir
     *           403 Forbidden se o role não permitir
     *
     * Quem vê: ADMIN (RF14) e WAREHOUSE (RF09) — são eles que fazem
     * a encomenda ao fornecedor. Uma unidade individual não tem de
     * ver o que as outras pediram.
     *
     * @RequestParam → lê os valores da query string da URL.
     * Num GET os filtros vão na URL, não no corpo (convenção REST).
     *
     * @DateTimeFormat(ISO.DATE) → a data chega como texto
     * ("2026-11-30"). Esta anotação diz ao Spring para a interpretar
     * no formato ISO (aaaa-MM-dd) e converter para LocalDate.
     */
    @PreAuthorize("hasAnyRole('ADMIN', 'WAREHOUSE')")
    @GetMapping("/consolidated")
    public ResponseEntity<List<ConsolidatedItemDTO>> getConsolidated(
            @RequestParam UUID supplierId,
            @RequestParam @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate weekDate) {

        List<ConsolidatedItemDTO> result =
                orderService.getConsolidatedList(supplierId, weekDate);

        // 200 OK — estamos a LER, não a criar nada (seria 201)
        return ResponseEntity.ok(result);
    }
}