package com.example.hexagonalapi.domain.model;

import org.junit.jupiter.api.DisplayName;
import org.junit.jupiter.api.Test;

import java.time.LocalDateTime;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;

@DisplayName("User Domain Model Tests")
class UserTest {

    @Test
    @DisplayName("Deve criar um usuário com sucesso")
    void shouldCreateUserSuccessfully() {
        // Given
        String nome = "João Silva";
        String email = "joao@example.com";

        // When
        User user = User.create(nome, email);

        // Then
        assertNotNull(user);
        assertNotNull(user.getId());
        assertEquals(nome, user.getNome());
        assertEquals(email.toLowerCase(), user.getEmail());
        assertNotNull(user.getCreatedAt());
        assertNotNull(user.getUpdatedAt());
        assertEquals(user.getCreatedAt(), user.getUpdatedAt());
    }

    @Test
    @DisplayName("Deve atualizar nome e email do usuário")
    void shouldUpdateUserSuccessfully() {
        // Given
        User user = User.create("João Silva", "joao@example.com");
        LocalDateTime originalUpdatedAt = user.getUpdatedAt();
        
        // When
        user.update("João Santos", "joao.santos@example.com");

        // Then
        assertEquals("João Santos", user.getNome());
        assertEquals("joao.santos@example.com", user.getEmail());
        assertTrue(user.getUpdatedAt().isAfter(originalUpdatedAt));
    }

    @Test
    @DisplayName("Deve lançar exceção quando nome for nulo")
    void shouldThrowExceptionWhenNomeIsNull() {
        // Given
        User user = new User();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> user.setNome(null)
        );
        assertEquals("Nome não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando nome for vazio")
    void shouldThrowExceptionWhenNomeIsEmpty() {
        // Given
        User user = new User();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> user.setNome("   ")
        );
        assertEquals("Nome não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando email for nulo")
    void shouldThrowExceptionWhenEmailIsNull() {
        // Given
        User user = new User();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> user.setEmail(null)
        );
        assertEquals("Email não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve lançar exceção quando email for vazio")
    void shouldThrowExceptionWhenEmailIsEmpty() {
        // Given
        User user = new User();

        // When & Then
        IllegalArgumentException exception = assertThrows(
            IllegalArgumentException.class,
            () -> user.setEmail("   ")
        );
        assertEquals("Email não pode ser vazio", exception.getMessage());
    }

    @Test
    @DisplayName("Deve normalizar email para lowercase")
    void shouldNormalizeEmailToLowercase() {
        // Given
        String email = "JOAO@EXAMPLE.COM";

        // When
        User user = User.create("João", email);

        // Then
        assertEquals("joao@example.com", user.getEmail());
    }

    @Test
    @DisplayName("Deve remover espaços em branco do nome")
    void shouldTrimNome() {
        // Given
        String nome = "  João Silva  ";

        // When
        User user = User.create(nome, "joao@example.com");

        // Then
        assertEquals("João Silva", user.getNome());
    }

    @Test
    @DisplayName("Deve criar usuário com construtor completo")
    void shouldCreateUserWithFullConstructor() {
        // Given
        UUID id = UUID.randomUUID();
        String nome = "João Silva";
        String email = "joao@example.com";
        LocalDateTime createdAt = LocalDateTime.now();
        LocalDateTime updatedAt = LocalDateTime.now();

        // When
        User user = new User(id, nome, email, createdAt, updatedAt);

        // Then
        assertEquals(id, user.getId());
        assertEquals(nome, user.getNome());
        assertEquals(email.toLowerCase(), user.getEmail());
        assertEquals(createdAt, user.getCreatedAt());
        assertEquals(updatedAt, user.getUpdatedAt());
    }
}

