package com.example.hexagonalapi.application.service;

import com.example.hexagonalapi.application.port.out.ProductRepositoryPort;
import com.example.hexagonalapi.domain.exception.DuplicateResourceException;
import com.example.hexagonalapi.domain.exception.ResourceNotFoundException;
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
@DisplayName("ProductService Tests")
class ProductServiceTest {

    @Mock
    private ProductRepositoryPort productRepositoryPort;

    @InjectMocks
    private ProductService productService;

    private UUID productId;
    private Product product;

    @BeforeEach
    void setUp() {
        productId = UUID.randomUUID();
        product = new Product(
            productId,
            "Notebook",
            "NB-001",
            new BigDecimal("2999.99"),
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("Deve criar produto com sucesso")
    void shouldCreateProductSuccessfully() {
        // Given
        String nome = "Notebook";
        String sku = "NB-001";
        BigDecimal preco = new BigDecimal("2999.99");
        
        when(productRepositoryPort.existsBySku(sku)).thenReturn(false);
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(invocation -> {
            Product p = invocation.getArgument(0);
            p.setId(productId);
            return p;
        });

        // When
        Product created = productService.create(nome, sku, preco);

        // Then
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(nome, created.getNome());
        assertEquals(sku.toUpperCase(), created.getSku());
        assertEquals(preco, created.getPreco());
        verify(productRepositoryPort).existsBySku(sku);
        verify(productRepositoryPort).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar produto com SKU duplicado")
    void shouldThrowExceptionWhenCreatingProductWithDuplicateSku() {
        // Given
        String nome = "Notebook";
        String sku = "NB-001";
        BigDecimal preco = new BigDecimal("2999.99");
        
        when(productRepositoryPort.existsBySku(sku)).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(
            DuplicateResourceException.class,
            () -> productService.create(nome, sku, preco)
        );
        
        assertEquals("SKU já cadastrado: " + sku, exception.getMessage());
        verify(productRepositoryPort).existsBySku(sku);
        verify(productRepositoryPort, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve buscar produto por ID com sucesso")
    void shouldGetProductByIdSuccessfully() {
        // Given
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));

        // When
        Product found = productService.getById(productId);

        // Then
        assertNotNull(found);
        assertEquals(productId, found.getId());
        assertEquals("Notebook", found.getNome());
        assertEquals("NB-001", found.getSku());
        verify(productRepositoryPort).findById(productId);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar produto inexistente")
    void shouldThrowExceptionWhenProductNotFound() {
        // Given
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> productService.getById(productId)
        );
        
        assertTrue(exception.getMessage().contains("Produto"));
        assertTrue(exception.getMessage().contains(productId.toString()));
        verify(productRepositoryPort).findById(productId);
    }

    @Test
    @DisplayName("Deve listar produtos com paginação")
    void shouldListProductsWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<Product> productPage = new PageImpl<>(List.of(product), pageable, 1);
        
        when(productRepositoryPort.findAll(pageable)).thenReturn(productPage);

        // When
        Page<Product> result = productService.list(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(productRepositoryPort).findAll(pageable);
    }

    @Test
    @DisplayName("Deve atualizar produto com sucesso")
    void shouldUpdateProductSuccessfully() {
        // Given
        String novoNome = "Notebook Pro";
        String novoSku = "NB-002";
        BigDecimal novoPreco = new BigDecimal("3999.99");
        
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));
        when(productRepositoryPort.existsBySku(novoSku)).thenReturn(false);
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Product updated = productService.update(productId, novoNome, novoSku, novoPreco);

        // Then
        assertNotNull(updated);
        assertEquals(novoNome, updated.getNome());
        assertEquals(novoSku.toUpperCase(), updated.getSku());
        assertEquals(novoPreco, updated.getPreco());
        verify(productRepositoryPort).findById(productId);
        verify(productRepositoryPort).existsBySku(novoSku);
        verify(productRepositoryPort).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve atualizar produto mantendo mesmo SKU")
    void shouldUpdateProductKeepingSameSku() {
        // Given
        String novoNome = "Notebook Pro";
        String mesmoSku = product.getSku();
        BigDecimal novoPreco = new BigDecimal("3999.99");
        
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));
        when(productRepositoryPort.save(any(Product.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        Product updated = productService.update(productId, novoNome, mesmoSku, novoPreco);

        // Then
        assertNotNull(updated);
        assertEquals(novoNome, updated.getNome());
        assertEquals(mesmoSku, updated.getSku());
        assertEquals(novoPreco, updated.getPreco());
        verify(productRepositoryPort).findById(productId);
        verify(productRepositoryPort, never()).existsBySku(anyString());
        verify(productRepositoryPort).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar com SKU duplicado")
    void shouldThrowExceptionWhenUpdatingWithDuplicateSku() {
        // Given
        String novoNome = "Notebook Pro";
        String skuDuplicado = "NB-002";
        BigDecimal novoPreco = new BigDecimal("3999.99");
        
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));
        when(productRepositoryPort.existsBySku(skuDuplicado)).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(
            DuplicateResourceException.class,
            () -> productService.update(productId, novoNome, skuDuplicado, novoPreco)
        );
        
        assertEquals("SKU já cadastrado: " + skuDuplicado, exception.getMessage());
        verify(productRepositoryPort).findById(productId);
        verify(productRepositoryPort).existsBySku(skuDuplicado);
        verify(productRepositoryPort, never()).save(any(Product.class));
    }

    @Test
    @DisplayName("Deve deletar produto com sucesso")
    void shouldDeleteProductSuccessfully() {
        // Given
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.of(product));
        doNothing().when(productRepositoryPort).deleteById(productId);

        // When
        productService.delete(productId);

        // Then
        verify(productRepositoryPort).findById(productId);
        verify(productRepositoryPort).deleteById(productId);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar produto inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentProduct() {
        // Given
        when(productRepositoryPort.findById(productId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> productService.delete(productId)
        );
        
        assertTrue(exception.getMessage().contains("Produto"));
        verify(productRepositoryPort).findById(productId);
        verify(productRepositoryPort, never()).deleteById(any(UUID.class));
    }
}

