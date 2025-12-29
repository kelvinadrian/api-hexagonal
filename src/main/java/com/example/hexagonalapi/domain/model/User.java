package com.example.hexagonalapi.domain.model;

import java.time.LocalDateTime;
import java.util.UUID;

public class User {
    private UUID id;
    private String nome;
    private String email;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public User() {
    }
    
    public User(UUID id, String nome, String email, LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.setNome(nome);
        this.setEmail(email);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    public static User create(String nome, String email) {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return new User(id, nome, email, now, now);
    }
    
    public void update(String nome, String email) {
        this.setNome(nome);
        this.setEmail(email);
        this.updatedAt = LocalDateTime.now();
    }
    
    // Getters and Setters
    public UUID getId() {
        return id;
    }
    
    public void setId(UUID id) {
        this.id = id;
    }
    
    public String getNome() {
        return nome;
    }
    
    public void setNome(String nome) {
        if (nome == null || nome.trim().isEmpty()) {
            throw new IllegalArgumentException("Nome não pode ser vazio");
        }
        this.nome = nome.trim();
    }
    
    public String getEmail() {
        return email;
    }
    
    public void setEmail(String email) {
        if (email == null || email.trim().isEmpty()) {
            throw new IllegalArgumentException("Email não pode ser vazio");
        }
        this.email = email.trim().toLowerCase();
    }
    
    public LocalDateTime getCreatedAt() {
        return createdAt;
    }
    
    public void setCreatedAt(LocalDateTime createdAt) {
        this.createdAt = createdAt;
    }
    
    public LocalDateTime getUpdatedAt() {
        return updatedAt;
    }
    
    public void setUpdatedAt(LocalDateTime updatedAt) {
        this.updatedAt = updatedAt;
    }
}

