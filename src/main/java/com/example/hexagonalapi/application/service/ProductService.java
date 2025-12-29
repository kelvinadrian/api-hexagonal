package com.example.hexagonalapi.application.service;

import com.example.hexagonalapi.application.port.out.ProductRepositoryPort;
import com.example.hexagonalapi.domain.exception.DuplicateResourceException;
import com.example.hexagonalapi.domain.exception.ResourceNotFoundException;
import com.example.hexagonalapi.domain.model.Product;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.math.BigDecimal;
import java.util.UUID;

@Service
@Transactional
public class ProductService {
    
    private final ProductRepositoryPort productRepositoryPort;
    
    public ProductService(ProductRepositoryPort productRepositoryPort) {
        this.productRepositoryPort = productRepositoryPort;
    }
    
    public Product create(String nome, String sku, BigDecimal preco) {
        if (productRepositoryPort.existsBySku(sku)) {
            throw new DuplicateResourceException("SKU já cadastrado: " + sku);
        }
        Product product = Product.create(nome, sku, preco);
        return productRepositoryPort.save(product);
    }
    
    @Transactional(readOnly = true)
    public Product getById(UUID id) {
        return productRepositoryPort.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Produto", id));
    }
    
    @Transactional(readOnly = true)
    public Page<Product> list(Pageable pageable) {
        return productRepositoryPort.findAll(pageable);
    }
    
    public Product update(UUID id, String nome, String sku, BigDecimal preco) {
        Product product = getById(id);
        
        if (!product.getSku().equals(sku) && productRepositoryPort.existsBySku(sku)) {
            throw new DuplicateResourceException("SKU já cadastrado: " + sku);
        }
        
        product.update(nome, sku, preco);
        return productRepositoryPort.save(product);
    }
    
    public void delete(UUID id) {
        if (!productRepositoryPort.findById(id).isPresent()) {
            throw new ResourceNotFoundException("Produto", id);
        }
        productRepositoryPort.deleteById(id);
    }
}

