package com.flowchain.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;

// @Query — permite escrever a consulta à mão, em JPQL
import org.springframework.data.jpa.repository.Query;

// @Param — liga um parâmetro do método a um :nome dentro da query
import org.springframework.data.repository.query.Param;

import com.flowchain.api.entity.OrderItem;
import com.flowchain.api.dto.ConsolidatedItemDTO;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

/**
 * Acesso a dados das linhas de pedido.
 */
public interface OrderItemRepository extends JpaRepository<OrderItem, UUID> {

    /**
     * Lista consolidada: soma as quantidades pedidas de cada produto,
     * por todas as unidades, a um fornecedor numa dada semana.
     *
     * Responde ao RF14 (Admin) e RF09 (Armazém): quanto encomendar
     * ao todo de cada produto.
     *
     * A query é JPQL — trabalha sobre ENTIDADES (OrderItem, Product),
     * não sobre tabelas. O Hibernate traduz para SQL.
     */
    @Query("""
           SELECT new com.flowchain.api.dto.ConsolidatedItemDTO(
                      p.name,
                      p.unitOfMeasure,
                      SUM(oi.quantity)
                  )
           FROM OrderItem oi
           JOIN oi.product p
           JOIN oi.weeklyOrder wo
           WHERE wo.supplier.id = :supplierId
             AND wo.weekDate = :weekDate
           GROUP BY p.name, p.unitOfMeasure
           ORDER BY p.name
           """)
    List<ConsolidatedItemDTO> consolidateBySupplierAndWeek(
            @Param("supplierId") UUID supplierId,
            @Param("weekDate") LocalDate weekDate);
}