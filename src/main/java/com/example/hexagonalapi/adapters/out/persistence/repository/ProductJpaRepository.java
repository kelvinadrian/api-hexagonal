package com.example.hexagonalapi.adapters.out.persistence.repository;

import com.example.hexagonalapi.adapters.out.persistence.entity.ProductEntity;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.Optional;

@Repository
public interface ProductJpaRepository extends JpaRepository<ProductEntity, String> {
    Optional<ProductEntity> findBySku(String sku);
    boolean existsBySku(String sku);
    Page<ProductEntity> findAll(Pageable pageable);
}

