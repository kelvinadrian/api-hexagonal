package com.example.hexagonalapi.adapters.in.web.controller;

import com.example.hexagonalapi.adapters.in.web.dto.request.CreateProductRequest;
import com.example.hexagonalapi.adapters.in.web.dto.request.UpdateProductRequest;
import com.example.hexagonalapi.application.service.ProductService;
import com.example.hexagonalapi.domain.exception.DuplicateResourceException;
import com.example.hexagonalapi.domain.exception.ResourceNotFoundException;
import com.example.hexagonalapi.domain.model.Product;
import com.fasterxml.jackson.databind.ObjectMapper;
import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.autoconfigure.web.servlet.WebMvcTest;
import org.springframework.boot.test.mock.mockito.MockBean;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.PageImpl;
import org.springframework.data.domain.PageRequest;
import org.springframework.http.MediaType;
import org.springframework.test.web.servlet.MockMvc;

import java.math.BigDecimal;
import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(ProductController.class)
@DisplayName("ProductController Tests")
class ProductControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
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
    void shouldCreateProductSuccessfully() throws Exception {
        // Given
        CreateProductRequest request = new CreateProductRequest(
            "Notebook",
            "NB-001",
            new BigDecimal("2999.99")
        );
        
        when(productService.create(anyString(), anyString(), any(BigDecimal.class)))
                .thenReturn(product);

        // When & Then
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.nome").value("Notebook"))
                .andExpect(jsonPath("$.sku").value("NB-001"))
                .andExpect(jsonPath("$.preco").value(2999.99))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        verify(productService).create("Notebook", "NB-001", new BigDecimal("2999.99"));
    }

    @Test
    @DisplayName("Deve retornar erro 400 quando request for inválido")
    void shouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
        // Given
        CreateProductRequest request = new CreateProductRequest("", "", new BigDecimal("-100"));

        // When & Then
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).create(anyString(), anyString(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("Deve buscar produto por ID com sucesso")
    void shouldGetProductByIdSuccessfully() throws Exception {
        // Given
        when(productService.getById(productId)).thenReturn(product);

        // When & Then
        mockMvc.perform(get("/api/v1/products/{id}", productId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(productId.toString()))
                .andExpect(jsonPath("$.nome").value("Notebook"))
                .andExpect(jsonPath("$.sku").value("NB-001"))
                .andExpect(jsonPath("$.preco").value(2999.99));

        verify(productService).getById(productId);
    }

    @Test
    @DisplayName("Deve retornar erro 404 quando produto não encontrado")
    void shouldReturnNotFoundWhenProductNotFound() throws Exception {
        // Given
        when(productService.getById(productId))
                .thenThrow(new ResourceNotFoundException("Produto", productId));

        // When & Then
        mockMvc.perform(get("/api/v1/products/{id}", productId))
                .andExpect(status().isNotFound());

        verify(productService).getById(productId);
    }

    @Test
    @DisplayName("Deve listar produtos com paginação")
    void shouldListProductsWithPagination() throws Exception {
        // Given
        Page<Product> productPage = new PageImpl<>(
            List.of(product),
            PageRequest.of(0, 10),
            1
        );
        
        when(productService.list(any())).thenReturn(productPage);

        // When & Then
        mockMvc.perform(get("/api/v1/products")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(productId.toString()))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(productService).list(any());
    }

    @Test
    @DisplayName("Deve atualizar produto com sucesso")
    void shouldUpdateProductSuccessfully() throws Exception {
        // Given
        UpdateProductRequest request = new UpdateProductRequest(
            "Notebook Pro",
            "NB-002",
            new BigDecimal("3999.99")
        );
        Product updatedProduct = new Product(
            productId,
            "Notebook Pro",
            "NB-002",
            new BigDecimal("3999.99"),
            product.getCreatedAt(),
            LocalDateTime.now()
        );
        
        when(productService.update(eq(productId), anyString(), anyString(), any(BigDecimal.class)))
                .thenReturn(updatedProduct);

        // When & Then
        mockMvc.perform(put("/api/v1/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("Notebook Pro"))
                .andExpect(jsonPath("$.sku").value("NB-002"))
                .andExpect(jsonPath("$.preco").value(3999.99));

        verify(productService).update(
            productId,
            "Notebook Pro",
            "NB-002",
            new BigDecimal("3999.99")
        );
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao atualizar com request inválido")
    void shouldReturnBadRequestWhenUpdateRequestIsInvalid() throws Exception {
        // Given
        UpdateProductRequest request = new UpdateProductRequest("", "", new BigDecimal("-100"));

        // When & Then
        mockMvc.perform(put("/api/v1/products/{id}", productId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(productService, never()).update(any(), anyString(), anyString(), any(BigDecimal.class));
    }

    @Test
    @DisplayName("Deve deletar produto com sucesso")
    void shouldDeleteProductSuccessfully() throws Exception {
        // Given
        doNothing().when(productService).delete(productId);

        // When & Then
        mockMvc.perform(delete("/api/v1/products/{id}", productId))
                .andExpect(status().isNoContent());

        verify(productService).delete(productId);
    }

    @Test
    @DisplayName("Deve retornar erro 404 ao deletar produto inexistente")
    void shouldReturnNotFoundWhenDeletingNonExistentProduct() throws Exception {
        // Given
        doThrow(new ResourceNotFoundException("Produto", productId))
                .when(productService).delete(productId);

        // When & Then
        mockMvc.perform(delete("/api/v1/products/{id}", productId))
                .andExpect(status().isNotFound());

        verify(productService).delete(productId);
    }

    @Test
    @DisplayName("Deve retornar erro 409 ao criar produto com SKU duplicado")
    void shouldReturnConflictWhenCreatingProductWithDuplicateSku() throws Exception {
        // Given
        CreateProductRequest request = new CreateProductRequest(
            "Notebook",
            "NB-001",
            new BigDecimal("2999.99")
        );
        
        when(productService.create(anyString(), anyString(), any(BigDecimal.class)))
                .thenThrow(new DuplicateResourceException("SKU já cadastrado: NB-001"));

        // When & Then
        mockMvc.perform(post("/api/v1/products")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(productService).create("Notebook", "NB-001", new BigDecimal("2999.99"));
    }
}

