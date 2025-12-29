package com.example.hexagonalapi.application.service;

import com.example.hexagonalapi.application.port.out.UserRepositoryPort;
import com.example.hexagonalapi.domain.exception.DuplicateResourceException;
import com.example.hexagonalapi.domain.exception.ResourceNotFoundException;
import com.example.hexagonalapi.domain.model.User;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.UUID;

@Service
@Transactional
public class UserService {
    
    private final UserRepositoryPort userRepositoryPort;
    
    public UserService(UserRepositoryPort userRepositoryPort) {
        this.userRepositoryPort = userRepositoryPort;
    }
    
    public User create(String nome, String email) {
        if (userRepositoryPort.existsByEmail(email)) {
            throw new DuplicateResourceException("Email já cadastrado: " + email);
        }
        User user = User.create(nome, email);
        return userRepositoryPort.save(user);
    }
    
    @Transactional(readOnly = true)
    public User getById(UUID id) {
        return userRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Usuário", id));
    }
    
    @Transactional(readOnly = true)
    public Page<User> list(Pageable pageable) {
        return userRepositoryPort.findAll(pageable);
    }
    
    public User update(UUID id, String nome, String email) {
        User user = getById(id);
        
        if (!user.getEmail().equals(email) && userRepositoryPort.existsByEmail(email)) {
            throw new DuplicateResourceException("Email já cadastrado: " + email);
        }
        
        user.update(nome, email);
        return userRepositoryPort.save(user);
    }
    
    public void delete(UUID id) {
        if (!userRepositoryPort.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Usuário", id);
        }
        userRepositoryPort.deleteById(id);
    }
}

