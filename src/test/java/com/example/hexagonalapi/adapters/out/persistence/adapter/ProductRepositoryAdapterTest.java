package com.example.hexagonalapi.adapters.out.persistence.adapter;

import com.example.hexagonalapi.adapters.out.persistence.entity.ProductEntity;
import com.example.hexagonalapi.adapters.out.persistence.repository.ProductJpaRepository;
import com.example.hexagonalapi.domain.model.Product;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.data.domain.Pageable;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("ProductRepositoryAdapter Tests")
class ProductRepositoryAdapterTest {

    @Mock
    private ProductJpaRepository jpaRepository;

    @InjectMocks
    private ProductRepositoryAdapter adapter;

    private UUID productId;
    private Product product;
    private ProductEntity productEntity;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        
        product = new Product(
            productId,
            "Notebook",
            "NB-001",
            new BigDecimal("2999.99"),
            now,
            now
        );
        
        productEntity = new ProductEntity();
        productEntity.setId(productId.toString());
        productEntity.setNome("Notebook");
        productEntity.setSku("NB-001");
        productEntity.setPreco(new BigDecimal("2999.99"));
        productEntity.setCreatedAt(now);
        productEntity.setUpdatedAt(now);
    }

    @Test
    @DisplayName("Deve salvar produto com sucesso")
    void shouldSaveProductSuccessfully() {
        // Given
        when(jpaRepository.save(any(ProductEntity.class))).thenReturn(productEntity);

        // When
        Product saved = adapter.save(product);

        // Then
        assertNotNull(saved);
        assertEquals(productId, saved.getId());
        assertEquals("Notebook", saved.getNome());
        assertEquals("NB-001", saved.getSku());
        assertEquals(new BigDecimal("2999.99"), saved.getPreco());
        verify(jpaRepository).save(any(ProductEntity.class));
    }

    @Test
    @DisplayName("Deve buscar produto por ID com sucesso")
    void shouldFindProductByIdSuccessfully() {
        // Given
        when(jpaRepository.findById(productId.toString())).thenReturn(Optional.of(productEntity));

        // When
        Optional<Product> found = adapter.findById(productId);

        // Then
        assertTrue(found.isPresent());
        assertEquals(productId, found.get().getId());
        assertEquals("Notebook", found.get().getNome());
        assertEquals("NB-001", found.get().getSku());
        verify(jpaRepository).findById(productId.toString());
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando produto não encontrado")
    void shouldReturnEmptyOptionalWhenProductNotFound() {
        // Given
        when(jpaRepository.findById(productId.toString())).thenReturn(Optional.empty());

        // When
        Optional<Product> found = adapter.findById(productId);

        // Then
        assertTrue(found.isEmpty());
        verify(jpaRepository).findById(productId.toString());
    }

    @Test
    @DisplayName("Deve buscar produto por SKU com sucesso")
    void shouldFindProductBySkuSuccessfully() {
        // Given
        String sku = "NB-001";
        when(jpaRepository.findBySku(sku)).thenReturn(Optional.of(productEntity));

        // When
        Optional<Product> found = adapter.findBySku(sku);

        // Then
        assertTrue(found.isPresent());
        assertEquals(sku, found.get().getSku());
        verify(jpaRepository).findBySku(sku);
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando SKU não encontrado")
    void shouldReturnEmptyOptionalWhenSkuNotFound() {
        // Given
        String sku = "NB-999";
        when(jpaRepository.findBySku(sku)).thenReturn(Optional.empty());

        // When
        Optional<Product> found = adapter.findBySku(sku);

        // Then
        assertTrue(found.isEmpty());
        verify(jpaRepository).findBySku(sku);
    }

    @Test
    @DisplayName("Deve listar produtos com paginação")
    void shouldFindAllProductsWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<ProductEntity> entityPage = new PageImpl<>(List.of(productEntity), pageable, 1);
        
        when(jpaRepository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<Product> result = adapter.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(productId, result.getContent().get(0).getId());
        verify(jpaRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Deve deletar produto por ID")
    void shouldDeleteProductById() {
        // Given
        doNothing().when(jpaRepository).deleteById(productId.toString());

        // When
        adapter.deleteById(productId);

        // Then
        verify(jpaRepository).deleteById(productId.toString());
    }

    @Test
    @DisplayName("Deve verificar se SKU existe")
    void shouldCheckIfSkuExists() {
        // Given
        String sku = "NB-001";
        when(jpaRepository.existsBySku(sku)).thenReturn(true);

        // When
        boolean exists = adapter.existsBySku(sku);

        // Then
        assertTrue(exists);
        verify(jpaRepository).existsBySku(sku);
    }

    @Test
    @DisplayName("Deve retornar false quando SKU não existe")
    void shouldReturnFalseWhenSkuDoesNotExist() {
        // Given
        String sku = "NB-999";
        when(jpaRepository.existsBySku(sku)).thenReturn(false);

        // When
        boolean exists = adapter.existsBySku(sku);

        // Then
        assertFalse(exists);
        verify(jpaRepository).existsBySku(sku);
    }
}

