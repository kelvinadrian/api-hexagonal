package com.example.hexagonalapi.adapters.in.web.controller;

import com.example.hexagonalapi.adapters.in.web.dto.request.CreateProductRequest;
import com.example.hexagonalapi.adapters.in.web.dto.request.UpdateProductRequest;
import com.example.hexagonalapi.adapters.in.web.dto.response.ProductResponse;
import com.example.hexagonalapi.application.service.ProductService;
import com.example.hexagonalapi.domain.model.Product;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/products")
public class ProductController {
    
    private final ProductService productService;
    
    public ProductController(ProductService productService) {
        this.productService = productService;
    }
    
    @PostMapping
    public ResponseEntity<ProductResponse> create(@Valid @RequestBody CreateProductRequest request) {
        Product product = productService.create(
            request.nome(),
            request.sku(),
            request.preco()
        );
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(product));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<ProductResponse> getById(@PathVariable UUID id) {
        Product product = productService.getById(id);
        return ResponseEntity.ok(toResponse(product));
    }
    
    @GetMapping
    public ResponseEntity<Page<ProductResponse>> list(
            @PageableDefault(size = 10) Pageable pageable) {
        Page<Product> products = productService.list(pageable);
        Page<ProductResponse> responses = products.map(this::toResponse);
        return ResponseEntity.ok(responses);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<ProductResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateProductRequest request) {
        Product product = productService.update(
            id,
            request.nome(),
            request.sku(),
            request.preco()
        );
        return ResponseEntity.ok(toResponse(product));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        productService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    private ProductResponse toResponse(Product product) {
        return new ProductResponse(
            product.getId(),
            product.getNome(),
            product.getSku(),
            product.getPreco(),
            product.getCreatedAt(),
            product.getUpdatedAt()
        );
    }
}

