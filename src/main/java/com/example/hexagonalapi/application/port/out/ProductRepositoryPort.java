package com.example.hexagonalapi.application.port.out;

import com.example.hexagonalapi.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface ProductRepositoryPort {
    Product save(Product product);
    Optional<Product> findById(UUID id);
    Optional<Product> findBySku(String sku);
    Page<Product> findAll(Pageable pageable);
    void deleteById(UUID id);
    boolean existsBySku(String sku);
}

