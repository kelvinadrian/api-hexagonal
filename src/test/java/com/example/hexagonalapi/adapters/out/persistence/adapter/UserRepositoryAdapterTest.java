package com.example.hexagonalapi.adapters.out.persistence.adapter;

import com.example.hexagonalapi.adapters.out.persistence.entity.UserEntity;
import com.example.hexagonalapi.adapters.out.persistence.repository.UserJpaRepository;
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
@DisplayName("UserRepositoryAdapter Tests")
class UserRepositoryAdapterTest {

    @Mock
    private UserJpaRepository jpaRepository;

    @InjectMocks
    private UserRepositoryAdapter adapter;

    private UUID userId;
    private User user;
    private UserEntity userEntity;

    @BeforeEach
    void setUp() {
        userId = UUID.randomUUID();
        LocalDateTime now = LocalDateTime.now();
        
        user = new User(
            userId,
            "João Silva",
            "joao@example.com",
            now,
            now
        );
        
        userEntity = new UserEntity();
        userEntity.setId(userId.toString());
        userEntity.setNome("João Silva");
        userEntity.setEmail("joao@example.com");
        userEntity.setCreatedAt(now);
        userEntity.setUpdatedAt(now);
    }

    @Test
    @DisplayName("Deve salvar usuário com sucesso")
    void shouldSaveUserSuccessfully() {
        // Given
        when(jpaRepository.save(any(UserEntity.class))).thenReturn(userEntity);

        // When
        User saved = adapter.save(user);

        // Then
        assertNotNull(saved);
        assertEquals(userId, saved.getId());
        assertEquals("João Silva", saved.getNome());
        assertEquals("joao@example.com", saved.getEmail());
        verify(jpaRepository).save(any(UserEntity.class));
    }

    @Test
    @DisplayName("Deve buscar usuário por ID com sucesso")
    void shouldFindUserByIdSuccessfully() {
        // Given
        when(jpaRepository.findById(userId.toString())).thenReturn(Optional.of(userEntity));

        // When
        Optional<User> found = adapter.findById(userId);

        // Then
        assertTrue(found.isPresent());
        assertEquals(userId, found.get().getId());
        assertEquals("João Silva", found.get().getNome());
        verify(jpaRepository).findById(userId.toString());
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando usuário não encontrado")
    void shouldReturnEmptyOptionalWhenUserNotFound() {
        // Given
        when(jpaRepository.findById(userId.toString())).thenReturn(Optional.empty());

        // When
        Optional<User> found = adapter.findById(userId);

        // Then
        assertTrue(found.isEmpty());
        verify(jpaRepository).findById(userId.toString());
    }

    @Test
    @DisplayName("Deve buscar usuário por email com sucesso")
    void shouldFindUserByEmailSuccessfully() {
        // Given
        String email = "joao@example.com";
        when(jpaRepository.findByEmail(email)).thenReturn(Optional.of(userEntity));

        // When
        Optional<User> found = adapter.findByEmail(email);

        // Then
        assertTrue(found.isPresent());
        assertEquals(email, found.get().getEmail());
        verify(jpaRepository).findByEmail(email);
    }

    @Test
    @DisplayName("Deve retornar Optional vazio quando email não encontrado")
    void shouldReturnEmptyOptionalWhenEmailNotFound() {
        // Given
        String email = "naoexiste@example.com";
        when(jpaRepository.findByEmail(email)).thenReturn(Optional.empty());

        // When
        Optional<User> found = adapter.findByEmail(email);

        // Then
        assertTrue(found.isEmpty());
        verify(jpaRepository).findByEmail(email);
    }

    @Test
    @DisplayName("Deve listar usuários com paginação")
    void shouldFindAllUsersWithPagination() {
        // Given
        Pageable pageable = PageRequest.of(0, 10);
        Page<UserEntity> entityPage = new PageImpl<>(List.of(userEntity), pageable, 1);
        
        when(jpaRepository.findAll(pageable)).thenReturn(entityPage);

        // When
        Page<User> result = adapter.findAll(pageable);

        // Then
        assertNotNull(result);
        assertEquals(1, result.getTotalElements());
        assertEquals(1, result.getContent().size());
        assertEquals(userId, result.getContent().get(0).getId());
        verify(jpaRepository).findAll(pageable);
    }

    @Test
    @DisplayName("Deve deletar usuário por ID")
    void shouldDeleteUserById() {
        // Given
        doNothing().when(jpaRepository).deleteById(userId.toString());

        // When
        adapter.deleteById(userId);

        // Then
        verify(jpaRepository).deleteById(userId.toString());
    }

    @Test
    @DisplayName("Deve verificar se email existe")
    void shouldCheckIfEmailExists() {
        // Given
        String email = "joao@example.com";
        when(jpaRepository.existsByEmail(email)).thenReturn(true);

        // When
        boolean exists = adapter.existsByEmail(email);

        // Then
        assertTrue(exists);
        verify(jpaRepository).existsByEmail(email);
    }

    @Test
    @DisplayName("Deve retornar false quando email não existe")
    void shouldReturnFalseWhenEmailDoesNotExist() {
        // Given
        String email = "naoexiste@example.com";
        when(jpaRepository.existsByEmail(email)).thenReturn(false);

        // When
        boolean exists = adapter.existsByEmail(email);

        // Then
        assertFalse(exists);
        verify(jpaRepository).existsByEmail(email);
    }
}

