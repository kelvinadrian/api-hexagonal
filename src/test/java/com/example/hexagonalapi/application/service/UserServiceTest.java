package com.example.hexagonalapi.application.service;

import com.example.hexagonalapi.application.port.out.UserRepositoryPort;
import com.example.hexagonalapi.domain.exception.DuplicateResourceException;
import com.example.hexagonalapi.domain.exception.ResourceNotFoundException;
import com.example.hexagonalapi.domain.model.User;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.*;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.*;

@ExtendWith(MockitoExtension.class)
@DisplayName("UserService Tests")
class UserServiceTest {

    @Mock
    private UserRepositoryPort userRepositoryPort;

    @InjectMocks
    private UserService userService;

    private UUID userId;
    private User user;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        user = new User(
            userId,
            "João Silva",
            "joao@example.com",
            LocalDateTime.now(),
            LocalDateTime.now()
        );
    }

    @Test
    @DisplayName("Deve criar usuário com sucesso")
    void shouldCreateUserSuccessfully() {
        // Given
        String nome = "João Silva";
        String email = "joao@example.com";
        
        when(userRepositoryPort.existsByEmail(email)).thenReturn(false);
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> {
            User u = invocation.getArgument(0);
            u.setId(userId);
            return u;
        });

        // When
        User created = userService.create(nome, email);

        // Then
        assertNotNull(created);
        assertNotNull(created.getId());
        assertEquals(nome, created.getNome());
        assertEquals(email.toLowerCase(), created.getEmail());
        verify(userRepositoryPort).existsByEmail(email);
        verify(userRepositoryPort).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao criar usuário com email duplicado")
    void shouldThrowExceptionWhenCreatingUserWithDuplicateEmail() {
        // Given
        String nome = "João Silva";
        String email = "joao@example.com";
        
        when(userRepositoryPort.existsByEmail(email)).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(
            DuplicateResourceException.class,
            () -> userService.create(nome, email)
        );
        
        assertEquals("Email já cadastrado: " + email, exception.getMessage());
        verify(userRepositoryPort).existsByEmail(email);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve buscar usuário por ID com sucesso")
    void shouldGetUserByIdSuccessfully() {
        // Given
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));

        // When
        User found = userService.getById(userId);

        // Then
        assertNotNull(found);
        assertEquals(userId, found.getId());
        assertEquals("João Silva", found.getNome());
        verify(userRepositoryPort).findById(userId);
    }

    @Test
    @DisplayName("Deve lançar exceção ao buscar usuário inexistente")
    void shouldThrowExceptionWhenUserNotFound() {
        // Given
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> userService.getById(userId)
        );
        
        assertTrue(exception.getMessage().contains("Usuário"));
        assertTrue(exception.getMessage().contains(userId.toString()));
        verify(userRepositoryPort).findById(userId);
    }

    @Test
    @DisplayName("Deve listar usuários com paginação")
    void shouldListUsersWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<User> userPage = new PageImpl<>(List.of(user), pageable, 1);
        
        when(userRepositoryPort.findAll(pageable)).thenReturn(userPage);

        // When
        Page<User> result = userService.list(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        verify(userRepositoryPort).findAll(pageable);
    }

    @Test
    @DisplayName("Deve atualizar usuário com sucesso")
    void shouldUpdateUserSuccessfully() {
        // Given
        String novoNome = "João Santos";
        String novoEmail = "joao.santos@example.com";
        
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.existsByEmail(novoEmail)).thenReturn(false);
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User updated = userService.update(userId, novoNome, novoEmail);

        // Then
        assertNotNull(updated);
        assertEquals(novoNome, updated.getNome());
        assertEquals(novoEmail.toLowerCase(), updated.getEmail());
        verify(userRepositoryPort).findById(userId);
        verify(userRepositoryPort).existsByEmail(novoEmail);
        verify(userRepositoryPort).save(any(User.class));
    }

    @Test
    @DisplayName("Deve atualizar usuário mantendo mesmo email")
    void shouldUpdateUserKeepingSameEmail() {
        // Given
        String novoNome = "João Santos";
        String mesmoEmail = user.getEmail();
        
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.save(any(User.class))).thenAnswer(invocation -> invocation.getArgument(0));

        // When
        User updated = userService.update(userId, novoNome, mesmoEmail);

        // Then
        assertNotNull(updated);
        assertEquals(novoNome, updated.getNome());
        assertEquals(mesmoEmail, updated.getEmail());
        verify(userRepositoryPort).findById(userId);
        verify(userRepositoryPort, never()).existsByEmail(anyString());
        verify(userRepositoryPort).save(any(User.class));
    }

    @Test
    @DisplayName("Deve lançar exceção ao atualizar com email duplicado")
    void shouldThrowExceptionWhenUpdatingWithDuplicateEmail() {
        // Given
        String novoNome = "João Santos";
        String emailDuplicado = "outro@example.com";
        
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        when(userRepositoryPort.existsByEmail(emailDuplicado)).thenReturn(true);

        // When & Then
        DuplicateResourceException exception = assertThrows(
            DuplicateResourceException.class,
            () -> userService.update(userId, novoNome, emailDuplicado)
        );
        
        assertEquals("Email já cadastrado: " + emailDuplicado, exception.getMessage());
        verify(userRepositoryPort).findById(userId);
        verify(userRepositoryPort).existsByEmail(emailDuplicado);
        verify(userRepositoryPort, never()).save(any(User.class));
    }

    @Test
    @DisplayName("Deve deletar usuário com sucesso")
    void shouldDeleteUserSuccessfully() {
        // Given
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.of(user));
        doNothing().when(userRepositoryPort).deleteById(userId);

        // When
        userService.delete(userId);

        // Then
        verify(userRepositoryPort).findById(userId);
        verify(userRepositoryPort).deleteById(userId);
    }

    @Test
    @DisplayName("Deve lançar exceção ao deletar usuário inexistente")
    void shouldThrowExceptionWhenDeletingNonExistentUser() {
        // Given
        when(userRepositoryPort.findById(userId)).thenReturn(Optional.empty());

        // When & Then
        ResourceNotFoundException exception = assertThrows(
            ResourceNotFoundException.class,
            () -> userService.delete(userId)
        );
        
        assertTrue(exception.getMessage().contains("Usuário"));
        verify(userRepositoryPort).findById(userId);
        verify(userRepositoryPort, never()).deleteById(any(UUID.class));
    }
}

