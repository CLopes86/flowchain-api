package com.flowchain.api.repository;

import org.springframework.data.jpa.repository.JpaRepository;
import com.flowchain.api.entity.Product;
import java.util.UUID;
import java.util.Optional;

/**
 * Acesso a dados do catálogo de produtos.
 */
public interface ProductRepository extends JpaRepository<Product, UUID> {

    Optional<Product> findByName(String name);
}