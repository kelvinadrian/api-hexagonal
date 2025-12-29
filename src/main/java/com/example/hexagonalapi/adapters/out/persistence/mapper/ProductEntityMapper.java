package com.example.hexagonalapi.adapters.out.persistence.mapper;

import com.example.hexagonalapi.adapters.out.persistence.entity.ProductEntity;
import com.example.hexagonalapi.domain.model.Product;

import java.util.UUID;

public class ProductEntityMapper {
    
    public static Product toDomain(ProductEntity entity) {
        if (entity == null) {
            return null;
        }
        return new Product(
            UUID.fromString(entity.getId()),
            entity.getNome(),
            entity.getSku(),
            entity.getPreco(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
    
    public static ProductEntity toEntity(Product domain) {
        if (domain == null) {
            return null;
        }
        ProductEntity entity = new ProductEntity();
        entity.setId(domain.getId().toString());
        entity.setNome(domain.getNome());
        entity.setSku(domain.getSku());
        entity.setPreco(domain.getPreco());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}

