package com.flowchain.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flowchain.api.entity.OrderItem;
import java.util.UUID;

/**
 * Acesso a dados das linhas de pedido.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {
}
