package com.example.hexagonalapi.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("Product Domain Model Tests")
class ProductTest {

    @Test
    @DisplayName("Deve criar um produto com sucesso")
    void shouldCreateProductSuccessfully() {
        // Given
        String nome = "Notebook";
        String sku = "NB-001";
        BigDecimal preco = new BigDecimal("2999.99");

        // When
        Product product = Product.create(nome, sku, preco);

        // Then
        assertNotNull(product);
        assertNotNull(product.getId());
        assertEquals(nome, product.getNome());
        assertEquals(sku.toUpperCase(), product.getSku());
        assertEquals(preco, product.getPreco());
        assertNotNull(product.getCreatedAt());
        assertNotNull(product.getUpdatedAt());
        assertEquals(product.getCreatedAt(), product.getUpdatedAt());
    }

    @Test
    @DisplayName("Deve atualizar produto com sucesso")
    void shouldUpdateProductSuccessfully() {
        // Given
        Product product = Product.create("Notebook", "NB-001", new BigDecimal("2999.99"));
        LocalDateTime originalUpdatedAt = product.getUpdatedAt();

        // When
        product.update("Notebook Pro", "NB-002", new BigDecimal("3999.99"));

        // Then
        assertEquals("Notebook Pro", product.getNome());
        assertEquals("NB-002", product.getSku());
        assertEquals(new BigDecimal("3999.99"), product.getPreco());
        assertTrue(product.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    @DisplayName("Deve lançar exceção quando nome for nulo")
    void shouldThrowExceptionWhenNomeIsNull() {
        // Given
        Product product = new Product();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setNome(null)
        );
        assertEquals("Nome não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando nome for vazio")
    void shouldThrowExceptionWhenNomeIsEmpty() {
        // Given
        Product product = new Product();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setNome("   ")
        );
        assertEquals("Nome não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando SKU for nulo")
    void shouldThrowExceptionWhenSkuIsNull() {
        // Given
        Product product = new Product();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setSku(null)
        );
        assertEquals("SKU não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando SKU for vazio")
    void shouldThrowExceptionWhenSkuIsEmpty() {
        // Given
        Product product = new Product();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setSku("   ")
        );
        assertEquals("SKU não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando preço for nulo")
    void shouldThrowExceptionWhenPrecoIsNull() {
        // Given
        Product product = new Product();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setPreco(null)
        );
        assertEquals("Preço não pode ser nulo", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando preço for negativo")
    void shouldThrowExceptionWhenPrecoIsNegative() {
        // Given
        Product product = new Product();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> product.setPreco(new BigDecimal("-100.00"))
        );
        assertEquals("Preço não pode ser negativo", exception.getMessage());
    }

    @Test
    @DisplayName("Deve aceitar preço zero")
    void shouldAcceptZeroPrice() {
        // Given
        BigDecimal preco = BigDecimal.ZERO;

        // When
        Product product = Product.create("Produto Grátis", "PG-001", preco);

        // Then
        assertEquals(BigDecimal.ZERO, product.getPreco());
    }

    @Test
    @DisplayName("Deve normalizar SKU para uppercase")
    void shouldNormalizeSkuToUppercase() {
        // Given
        String sku = "nb-001";

        // When
        Product product = Product.create("Notebook", sku, new BigDecimal("2999.99"));

        // Then
        assertEquals("NB-001", product.getSku());
    }

    @Test
    @DisplayName("Deve remover espaços em branco do nome")
    void shouldTrimNome() {
        // Given
        String nome = "  Notebook  ";

        // When
        Product product = Product.create(nome, "NB-001", new BigDecimal("2999.99"));

        // Then
        assertEquals("Notebook", product.getNome());
    }

    @Test
    @DisplayName("Deve criar produto com construtor completo")
    void shouldCreateProductWithFullConstructor() {
        // Given
        UUID id = UUID.randomUUID();
        String nome = "Notebook";
        String sku = "NB-001";
        BigDecimal preco = new BigDecimal("2999.99");
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        // When
        Product product = new Product(id, nome, sku, preco, createdAt, updatedAt);

        // Then
        assertEquals(id, product.getId());
        assertEquals(nome, product.getNome());
        assertEquals(sku.toUpperCase(), product.getSku());
        assertEquals(preco, product.getPreco());
        assertEquals(createdAt, product.getCreatedAt());
        assertEquals(updatedAt, product.getUpdatedAt());
    }
}

