package com.example.hexagonalapi.domain.model;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

public class Product {
    private UUID id;
    private String nome;
    private String sku;
    private BigDecimal preco;
    private LocalDateTime createdAt;
    private LocalDateTime updatedAt;
    
    public Product() {
    }
    
    public Product(UUID id, String nome, String sku, BigDecimal preco, 
                   LocalDateTime createdAt, LocalDateTime updatedAt) {
        this.id = id;
        this.setNome(nome);
        this.setSku(sku);
        this.setPreco(preco);
        this.createdAt = createdAt;
        this.updatedAt = updatedAt;
    }
    
    public static Product create(String nome, String sku, BigDecimal preco) {
        UUID id = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        return new Product(id, nome, sku, preco, now, now);
    }
    
    public void update(String nome, String sku, BigDecimal preco) {
        this.setNome(nome);
        this.setSku(sku);
        this.setPreco(preco);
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
    
    public String getSku() {
        return sku;
    }
    
    public void setSku(String sku) {
        if (sku == null || sku.trim().isEmpty()) {
            throw new IllegalArgumentException("SKU não pode ser vazio");
        }
        this.sku = sku.trim().toUpperCase();
    }
    
    public BigDecimal getPreco() {
        return preco;
    }
    
    public void setPreco(BigDecimal preco) {
        if (preco == null) {
            throw new IllegalArgumentException("Preço não pode ser nulo");
        }
        if (preco.compareTo(BigDecimal.ZERO) < 0) {
            throw new IllegalArgumentException("Preço não pode ser negativo");
        }
        this.preco = preco;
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

