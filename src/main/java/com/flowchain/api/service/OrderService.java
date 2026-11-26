package com.flowchain.api.service;

// @Service — marca a classe como bean de lógica de negócio.
// O Spring cria a instância no arranque e guarda-a no contentor.
import org.springframework.stereotype.Service;

// @Transactional — tudo ou nada: commit no fim, rollback se houver exceção
import org.springframework.transaction.annotation.Transactional;

import com.flowchain.api.entity.Unit;
import com.flowchain.api.entity.Supplier;
import com.flowchain.api.entity.Product;
import com.flowchain.api.entity.WeeklyOrder;
import com.flowchain.api.entity.OrderItem;
import com.flowchain.api.entity.OrderStatus;

import com.flowchain.api.dto.WeeklyOrderRequestDTO;
import com.flowchain.api.dto.WeeklyOrderResponseDTO;
import com.flowchain.api.dto.OrderItemRequestDTO;
import com.flowchain.api.dto.OrderItemResponseDTO;

import com.flowchain.api.repository.UnitRepository;
import com.flowchain.api.repository.SupplierRepository;
import com.flowchain.api.repository.ProductRepository;
import com.flowchain.api.repository.WeeklyOrderRepository;
import com.flowchain.api.repository.OrderItemRepository;

import java.util.List;
import java.util.ArrayList;

/**
 * Lógica de negócio dos pedidos semanais.
 *
 * Orquestra a criação de um pedido: valida as referências
 * (unidade, fornecedor, produtos), guarda o cabeçalho e as
 * linhas, e devolve a resposta.
 *
 * Não sabe nada de HTTP — isso é do Controller.
 * Cobre os requisitos RF01, RF02 e RF03.
 */
@Service
public class OrderService {

    /**
     * Injeção de dependência por construtor.
     *
     * O Spring vê de que beans esta classe precisa, procura-os
     * no contentor, e passa-os aqui. Nunca escrevemos "new".
     *
     * final → não podem ser substituídos depois de injetados.
     */
    private final UnitRepository unitRepository;
    private final SupplierRepository supplierRepository;
    private final ProductRepository productRepository;
    private final WeeklyOrderRepository weeklyOrderRepository;
    private final OrderItemRepository orderItemRepository;

    public OrderService(UnitRepository unitRepository,
                        SupplierRepository supplierRepository,
                        ProductRepository productRepository,
                        WeeklyOrderRepository weeklyOrderRepository,
                        OrderItemRepository orderItemRepository) {
        this.unitRepository = unitRepository;
        this.supplierRepository = supplierRepository;
        this.productRepository = productRepository;
        this.weeklyOrderRepository = weeklyOrderRepository;
        this.orderItemRepository = orderItemRepository;
    }

    /**
     * Cria um pedido semanal com as suas linhas.
     *
     * @Transactional → tudo ou nada: se qualquer passo falhar,
     * NADA é gravado. Evita pedidos guardados pela metade.
     *
     * @param dto dados enviados pelo cliente
     * @return o pedido criado, em formato de resposta
     * @throws IllegalArgumentException se a unidade, o fornecedor
     *         ou algum produto não existirem
     *         (apanhada pelo GlobalExceptionHandler → 400)
     */
    @Transactional
    public WeeklyOrderResponseDTO createOrder(WeeklyOrderRequestDTO dto) {

        // 1. Encontrar a unidade.
        //    findById devolve Optional<Unit> — pode não existir.
        //    orElseThrow: "dá-me o valor; se a caixa estiver vazia,
        //    lança esta exceção".
        Unit unit = unitRepository.findById(dto.getUnitId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Unidade não encontrada: " + dto.getUnitId()));

        // 2. Encontrar o fornecedor.
        Supplier supplier = supplierRepository.findById(dto.getSupplierId())
                .orElseThrow(() -> new IllegalArgumentException(
                        "Fornecedor não encontrado: " + dto.getSupplierId()));

        // 3. Construir o cabeçalho do pedido.
        WeeklyOrder order = new WeeklyOrder();
        order.setUnit(unit);
        order.setSupplier(supplier);
        order.setWeekDate(dto.getWeekDate());

        // REGRA DE NEGÓCIO: um pedido nasce SEMPRE em PENDING.
        // O estado não vem do cliente — senão alguém podia criar
        // um pedido já "DELIVERED" sem nada ter sido entregue.
        order.setStatus(OrderStatus.PENDING);

        // save() devolve a entidade já com o ID gerado pela BD
        // e o createdAt preenchido pelo @CreationTimestamp
        WeeklyOrder savedOrder = weeklyOrderRepository.saveAndFlush(order);

        // 4. Construir e guardar cada linha,
        //    preenchendo ao mesmo tempo a lista da resposta.
        List<OrderItemResponseDTO> itemsResponse = new ArrayList<>();

        for (OrderItemRequestDTO itemDto : dto.getItems()) {

            Product product = productRepository.findById(itemDto.getProductId())
                    .orElseThrow(() -> new IllegalArgumentException(
                            "Produto não encontrado: " + itemDto.getProductId()));

            OrderItem item = new OrderItem();
            item.setWeeklyOrder(savedOrder);   // liga a linha ao cabeçalho
            item.setProduct(product);
            item.setQuantity(itemDto.getQuantity());
            item.setNotes(itemDto.getNotes());

            orderItemRepository.save(item);

            // Converter para DTO de resposta: nomes em vez de IDs
            itemsResponse.add(new OrderItemResponseDTO(
                    product.getName(),
                    product.getUnitOfMeasure(),
                    item.getQuantity(),
                    item.getNotes()
            ));
        }

        // 5. Montar a resposta pública.
        //    Nomes, não entidades. E o enum vira String com .name()
        return new WeeklyOrderResponseDTO(
                savedOrder.getId(),
                unit.getName(),
                supplier.getName(),
                savedOrder.getWeekDate(),
                savedOrder.getStatus().name(),
                savedOrder.getCreatedAt(),
                itemsResponse
        );
    }
}