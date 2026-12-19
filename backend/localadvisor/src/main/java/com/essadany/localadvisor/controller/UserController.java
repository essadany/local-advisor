package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.UserResponse;
import com.essadany.localadvisor.dto.UserUpdateRequest;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.UserService;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/users")
@RequiredArgsConstructor
public class UserController {
    private final UserService userService;
    private final CurrentUserService currentUserService;

    @GetMapping
    public List<UserResponse> getUsers(Authentication authentication) {
        currentUserService.requireUser(authentication);
        if (!currentUserService.isAdmin(authentication)) {
            throw new org.springframework.security.access.AccessDeniedException("Admin role required");
        }
        return userService.getAllUsers().stream().map(DtoMapper::toResponse).toList();
    }

    @GetMapping("/me")
    public UserResponse getCurrentUser(Authentication authentication) {
        return DtoMapper.toResponse(currentUserService.requireUser(authentication));
    }

    @GetMapping("/{id}")
    public UserResponse getUser(@PathVariable UUID id, Authentication authentication) {
        currentUserService.requireSelfOrAdmin(authentication, id);
        return DtoMapper.toResponse(userService.getUserById(id));
    }

    @PutMapping("/{id}")
    public UserResponse updateUser(@PathVariable UUID id, @Valid @RequestBody UserUpdateRequest request, Authentication authentication) {
        currentUserService.requireSelfOrAdmin(authentication, id);
        User existing = userService.getUserById(id);
        if (request.name() != null) {
            existing.setName(request.name());
        }
        if (request.email() != null) {
            existing.setEmail(request.email());
        }
        return DtoMapper.toResponse(userService.updateUser(existing));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteUser(@PathVariable UUID id, Authentication authentication) {
        currentUserService.requireSelfOrAdmin(authentication, id);
        userService.getUserById(id);
        userService.deleteUser(id);
        return ResponseEntity.noContent().build();
    }
}
