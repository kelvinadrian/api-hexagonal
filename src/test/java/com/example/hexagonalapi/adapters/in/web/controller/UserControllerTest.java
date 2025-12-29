package com.example.hexagonalapi.adapters.in.web.controller;

import com.example.hexagonalapi.adapters.in.web.dto.request.CreateUserRequest;
import com.example.hexagonalapi.adapters.in.web.dto.request.UpdateUserRequest;
import com.example.hexagonalapi.application.service.UserService;
import com.example.hexagonalapi.domain.exception.DuplicateResourceException;
import com.example.hexagonalapi.domain.exception.ResourceNotFoundException;
import com.example.hexagonalapi.domain.model.User;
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

import java.time.LocalDateTime;
import java.util.List;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.eq;
import static org.mockito.Mockito.*;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.*;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.*;

@WebMvcTest(UserController.class)
@DisplayName("UserController Tests")
class UserControllerTest {

    @Autowired
    private MockMvc mockMvc;

    @Autowired
    private ObjectMapper objectMapper;

    @MockBean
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
    void shouldCreateUserSuccessfully() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest("João Silva", "joao@example.com");
        
        when(userService.create(anyString(), anyString())).thenReturn(user);

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isCreated())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao@example.com"))
                .andExpect(jsonPath("$.createdAt").exists())
                .andExpect(jsonPath("$.updatedAt").exists());

        verify(userService).create("João Silva", "joao@example.com");
    }

    @Test
    @DisplayName("Deve retornar erro 400 quando request for inválido")
    void shouldReturnBadRequestWhenRequestIsInvalid() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest("", "invalid-email");

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).create(anyString(), anyString());
    }

    @Test
    @DisplayName("Deve buscar usuário por ID com sucesso")
    void shouldGetUserByIdSuccessfully() throws Exception {
        // Given
        when(userService.getById(userId)).thenReturn(user);

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.id").value(userId.toString()))
                .andExpect(jsonPath("$.nome").value("João Silva"))
                .andExpect(jsonPath("$.email").value("joao@example.com"));

        verify(userService).getById(userId);
    }

    @Test
    @DisplayName("Deve retornar erro 404 quando usuário não encontrado")
    void shouldReturnNotFoundWhenUserNotFound() throws Exception {
        // Given
        when(userService.getById(userId))
                .thenThrow(new ResourceNotFoundException("Usuário", userId));

        // When & Then
        mockMvc.perform(get("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound());

        verify(userService).getById(userId);
    }

    @Test
    @DisplayName("Deve listar usuários com paginação")
    void shouldListUsersWithPagination() throws Exception {
        // Given
        Page<User> userPage = new PageImpl<>(
            List.of(user),
            PageRequest.of(0, 10),
            1
        );
        
        when(userService.list(any())).thenReturn(userPage);

        // When & Then
        mockMvc.perform(get("/api/v1/users")
                .param("page", "0")
                .param("size", "10"))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.content").isArray())
                .andExpect(jsonPath("$.content[0].id").value(userId.toString()))
                .andExpect(jsonPath("$.totalElements").value(1));

        verify(userService).list(any());
    }

    @Test
    @DisplayName("Deve atualizar usuário com sucesso")
    void shouldUpdateUserSuccessfully() throws Exception {
        // Given
        UpdateUserRequest request = new UpdateUserRequest("João Santos", "joao.santos@example.com");
        User updatedUser = new User(
            userId,
            "João Santos",
            "joao.santos@example.com",
            user.getCreatedAt(),
            LocalDateTime.now()
        );
        
        when(userService.update(eq(userId), anyString(), anyString())).thenReturn(updatedUser);

        // When & Then
        mockMvc.perform(put("/api/v1/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isOk())
                .andExpect(jsonPath("$.nome").value("João Santos"))
                .andExpect(jsonPath("$.email").value("joao.santos@example.com"));

        verify(userService).update(userId, "João Santos", "joao.santos@example.com");
    }

    @Test
    @DisplayName("Deve retornar erro 400 ao atualizar com request inválido")
    void shouldReturnBadRequestWhenUpdateRequestIsInvalid() throws Exception {
        // Given
        UpdateUserRequest request = new UpdateUserRequest("", "invalid-email");

        // When & Then
        mockMvc.perform(put("/api/v1/users/{id}", userId)
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isBadRequest());

        verify(userService, never()).update(any(), anyString(), anyString());
    }

    @Test
    @DisplayName("Deve deletar usuário com sucesso")
    void shouldDeleteUserSuccessfully() throws Exception {
        // Given
        doNothing().when(userService).delete(userId);

        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNoContent());

        verify(userService).delete(userId);
    }

    @Test
    @DisplayName("Deve retornar erro 404 ao deletar usuário inexistente")
    void shouldReturnNotFoundWhenDeletingNonExistentUser() throws Exception {
        // Given
        doThrow(new ResourceNotFoundException("Usuário", userId))
                .when(userService).delete(userId);

        // When & Then
        mockMvc.perform(delete("/api/v1/users/{id}", userId))
                .andExpect(status().isNotFound());

        verify(userService).delete(userId);
    }

    @Test
    @DisplayName("Deve retornar erro 409 ao criar usuário com email duplicado")
    void shouldReturnConflictWhenCreatingUserWithDuplicateEmail() throws Exception {
        // Given
        CreateUserRequest request = new CreateUserRequest("João Silva", "joao@example.com");
        
        when(userService.create(anyString(), anyString()))
                .thenThrow(new DuplicateResourceException("Email já cadastrado: joao@example.com"));

        // When & Then
        mockMvc.perform(post("/api/v1/users")
                .contentType(MediaType.APPLICATION_JSON)
                .content(objectMapper.writeValueAsString(request)))
                .andExpect(status().isConflict());

        verify(userService).create("João Silva", "joao@example.com");
    }
}

