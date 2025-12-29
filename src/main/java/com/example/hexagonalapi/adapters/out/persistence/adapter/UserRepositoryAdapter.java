package com.example.hexagonalapi.adapters.out.persistence.adapter;

import com.example.hexagonalapi.adapters.out.persistence.entity.UserEntity;
import com.example.hexagonalapi.adapters.out.persistence.mapper.UserEntityMapper;
import com.example.hexagonalapi.adapters.out.persistence.repository.UserJpaRepository;
import com.example.hexagonalapi.application.port.out.UserRepositoryPort;
import com.example.hexagonalapi.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Component;

import java.util.Optional;
import java.util.UUID;

@Component
public class UserRepositoryAdapter implements UserRepositoryPort {
    
    private final UserJpaRepository jpaRepository;
    
    public UserRepositoryAdapter(UserJpaRepository jpaRepository) {
        this.jpaRepository = jpaRepository;
    }
    
    @Override
    public User save(User user) {
        UserEntity entity = UserEntityMapper.toEntity(user);
        UserEntity saved = jpaRepository.save(entity);
        return UserEntityMapper.toDomain(saved);
    }
    
    @Override
    public Optional<User> findById(UUID id) {
        return jpaRepository.findById(id.toString())
                .map(UserEntityMapper::toDomain);
    }
    
    @Override
    public Optional<User> findByEmail(String email) {
        return jpaRepository.findByEmail(email)
                .map(UserEntityMapper::toDomain);
    }
    
    @Override
    public Page<User> findAll(Pageable pageable) {
        return jpaRepository.findAll(pageable)
                .map(UserEntityMapper::toDomain);
    }
    
    @Override
    public void deleteById(UUID id) {
        jpaRepository.deleteById(id.toString());
    }
    
    @Override
    public boolean existsByEmail(String email) {
        return jpaRepository.existsByEmail(email);
    }
}

