package com.example.hexagonalapi.application.port.out;

import com.example.hexagonalapi.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;

import java.util.Optional;
import java.util.UUID;

public interface UserRepositoryPort {
    User save(User user);
    Optional<User> findById(UUID id);
    Optional<User> findByEmail(String email);
    Page<User> findAll(Pageable pageable);
    void deleteById(UUID id);
    boolean existsByEmail(String email);
}

