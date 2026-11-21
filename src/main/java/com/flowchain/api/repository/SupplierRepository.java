package com.flowchain.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flowchain.api.entity.Supplier;
import java.util.UUID;
import java.util.Optional;

/**
 * Acesso a dados dos fornecedores.
 *
 * JpaRepository<Supplier, UUID>:
 *   Supplier → a entidade gerida
 *   UUID     → o tipo da chave primária
 */
public interface SupplierRepository extends JpaRepository<Supplier, UUID> {

    /**
     * Procura um fornecedor pelo nome.
     * Spring Data deduz: SELECT * FROM suppliers WHERE name = ?
     * Usado no seeding, para não criar duplicados.
     */
    Optional<Supplier> findByName(String name);
}