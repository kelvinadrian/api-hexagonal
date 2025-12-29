package com.example.hexagonalapi.adapters.out.persistence.adapter;

import com.example.hexagonalapi.adapters.out.persistence.entity.ProductEntity;
import com.example.hexagonalapi.adapters.out.persistence.mapper.ProductEntityMapper;
import com.example.hexagonalapi.adapters.out.persistence.repository.ProductJpaRepository;
import com.example.hexagonalapi.application.port.out.ProductRepositoryPort;
import com.example.hexagonalapi.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class ProductRepositoryAdapter implements ProductRepositoryPort {
    
    private final ProductJpaRepository jpaRepository;
    
    public ProductRepositoryAdapter(ProductJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    
    @Override
    public Product save(Product product) {
        ProductEntity entity = ProductEntityMapper.toEntity(product);
        ProductEntity saved = jpaRepository.save(entity);
        return ProductEntityMapper.toDomain(saved);
    }
    
    @Override
    public Optional<Product> findById(UUID id) {
        return jpaRepository.findById(id.toString())
                .map(ProductEntityMapper::toDomain);
    }
    
    @Override
    public Optional<Product> findBySku(String sku) {
        return jpaRepository.findBySku(sku)
                .map(ProductEntityMapper::toDomain);
    }
    
    @Override
    public Page<Product> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .map(ProductEntityMapper::toDomain);
    }
    
    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id.toString());
    }
    
    @Override
    public boolean existsBySku(String sku) {
        return jpaRepository.existsBySku(sku);
    }
}

