package com.example.hexagonalapi.adapters.out.persistence.mapper;

import com.example.hexagonalapi.adapters.out.persistence.entity.UserEntity;
import com.example.hexagonalapi.domain.model.User;

import java.util.UUID;

public class UserEntityMapper {
    
    public static User toDomain(UserEntity entity) {
        if (entity == null) {
            return null;
        }
        return new User(
            UUID.fromString(entity.getId()),
            entity.getNome(),
            entity.getEmail(),
            entity.getCreatedAt(),
            entity.getUpdatedAt()
        );
    }
    
    public static UserEntity toEntity(User domain) {
        if (domain == null) {
            return null;
        }
        UserEntity entity = new UserEntity();
        entity.setId(domain.getId().toString());
        entity.setNome(domain.getNome());
        entity.setEmail(domain.getEmail());
        entity.setCreatedAt(domain.getCreatedAt());
        entity.setUpdatedAt(domain.getUpdatedAt());
        return entity;
    }
}

