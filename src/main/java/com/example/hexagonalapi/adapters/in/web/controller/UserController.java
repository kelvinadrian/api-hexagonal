package com.example.hexagonalapi.adapters.in.web.controller;

import com.example.hexagonalapi.adapters.in.web.dto.request.CreateUserRequest;
import com.example.hexagonalapi.adapters.in.web.dto.request.UpdateUserRequest;
import com.example.hexagonalapi.adapters.in.web.dto.response.UserResponse;
import com.example.hexagonalapi.application.service.UserService;
import com.example.hexagonalapi.domain.model.User;
import jakarta.validation.Valid;
import org.springframework.data.domain.Page;
import org.springframework.data.domain.Pageable;
import org.springframework.data.web.PageableDefault;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
public class UserController {
    
    private final UserService userService;
    
    public UserController(UserService userService) {
        this.userService = userService;
    }
    
    @PostMapping
    public ResponseEntity<UserResponse> create(@Valid @RequestBody CreateUserRequest request) {
        User user = userService.create(request.nome(), request.email());
        return ResponseEntity.status(HttpStatus.CREATED).body(toResponse(user));
    }
    
    @GetMapping("/{id}")
    public ResponseEntity<UserResponse> getById(@PathVariable UUID id) {
        User user = userService.getById(id);
        return ResponseEntity.ok(toResponse(user));
    }
    
    @GetMapping
    public ResponseEntity<Page<UserResponse>> list(
            @PageableDefault(size = 10) Pageable pageable) {
        Page<User> users = userService.list(pageable);
        Page<UserResponse> responses = users.map(this::toResponse);
        return ResponseEntity.ok(responses);
    }
    
    @PutMapping("/{id}")
    public ResponseEntity<UserResponse> update(
            @PathVariable UUID id,
            @Valid @RequestBody UpdateUserRequest request) {
        User user = userService.update(id, request.nome(), request.email());
        return ResponseEntity.ok(toResponse(user));
    }
    
    @DeleteMapping("/{id}")
    public ResponseEntity<Void> delete(@PathVariable UUID id) {
        userService.delete(id);
        return ResponseEntity.noContent().build();
    }
    
    private UserResponse toResponse(User user) {
        return new UserResponse(
            user.getId(),
            user.getNome(),
            user.getEmail(),
            user.getCreatedAt(),
            user.getUpdatedAt()
        );
    }
}

