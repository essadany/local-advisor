package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.config.JwtUtil;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.CustomUserDetailsService;
import com.essadany.localadvisor.service.PlaceService;
import org.junit.jupiter.api.Test;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.boot.test.context.SpringBootTest;
import org.springframework.boot.webmvc.test.autoconfigure.AutoConfigureMockMvc;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.userdetails.UserDetails;
import org.springframework.test.context.bean.override.mockito.MockitoBean;
import org.springframework.test.web.servlet.MockMvc;

import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.when;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.delete;
import static org.springframework.test.web.servlet.request.MockMvcRequestBuilders.get;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.jsonPath;
import static org.springframework.test.web.servlet.result.MockMvcResultMatchers.status;

@SpringBootTest
@AutoConfigureMockMvc
class PlaceControllerSecurityTest {

    @Autowired
    private MockMvc mockMvc;

    @MockitoBean
    private PlaceService placeService;

    @MockitoBean
    private CurrentUserService currentUserService;

    @MockitoBean
    private JwtUtil jwtUtil;

    @MockitoBean
    private CustomUserDetailsService customUserDetailsService;

    @Test
    void deletePlaceWithoutAuthReturns401() throws Exception {
        mockMvc.perform(delete("/api/v1/places/{id}", UUID.randomUUID()))
                .andExpect(status().isUnauthorized())
                .andExpect(jsonPath("$.error.code").value("unauthorized"));
    }

    @Test
    void getUnknownPlaceReturns404() throws Exception {
        when(placeService.getPlaceById(any(UUID.class)))
                .thenThrow(new ResourceNotFoundException("Place not found"));

        mockMvc.perform(get("/api/v1/places/{id}", UUID.randomUUID()))
                .andExpect(status().isNotFound())
                .andExpect(jsonPath("$.error.code").value("not_found"));
    }

    @Test
    void deletePlaceDeniedReturns403() throws Exception {
        UserDetails user = org.springframework.security.core.userdetails.User
                .withUsername("user@example.com")
                .password("x")
                .roles("USER")
                .build();
        when(jwtUtil.extractUsername("test-token")).thenReturn("user@example.com");
        when(jwtUtil.validateToken(any(String.class), any(UserDetails.class))).thenReturn(true);
        when(customUserDetailsService.loadUserByUsername("user@example.com")).thenReturn(user);
        when(currentUserService.requireUser(any())).thenThrow(new AccessDeniedException("Forbidden"));

        mockMvc.perform(delete("/api/v1/places/{id}", UUID.randomUUID())
                        .header("Authorization", "Bearer test-token"))
                .andExpect(status().isForbidden())
                .andExpect(jsonPath("$.error.code").value("forbidden"));
    }
}
