package com.essadany.localadvisor.service;

import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Role;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.stereotype.Service;

import java.util.UUID;

@Service
@RequiredArgsConstructor
public class CurrentUserService {
    private final UserRepository userRepository;

    public User requireUser(Authentication authentication) {
        if (authentication == null || authentication.getName() == null) {
            throw new AccessDeniedException("Authentication required");
        }
        return userRepository.findByEmail(authentication.getName())
                .orElseThrow(() -> new ResourceNotFoundException("Authenticated user not found"));
    }

    public void requireSelfOrAdmin(Authentication authentication, UUID userId) {
        User current = requireUser(authentication);
        if (current.getRole() != Role.ADMIN && !current.getId().equals(userId)) {
            throw new AccessDeniedException("You cannot access this resource");
        }
    }

    public boolean isAdmin(Authentication authentication) {
        return requireUser(authentication).getRole() == Role.ADMIN;
    }
}
