package com.flowchain.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flowchain.api.entity.WeeklyOrder;
import java.util.UUID;

/**
 * Acesso a dados dos pedidos semanais.
 *
 * Por agora só precisamos dos métodos que vêm de borla
 * (save, findById, findAll). Métodos de pesquisa específicos
 * — por unidade, por fornecedor, por semana — virão quando
 * construirmos a lista consolidada (RF14).
 */
public interface WeeklyOrderRepository extends JpaRepository<WeeklyOrder, UUID> {
}