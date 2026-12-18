package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.CategoryRequest;
import com.essadany.localadvisor.dto.CategoryResponse;
import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.PlaceResponse;
import com.essadany.localadvisor.exception.ConflictException;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Category;
import com.essadany.localadvisor.service.CategoryService;
import com.essadany.localadvisor.service.CurrentUserService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/categories")
@RequiredArgsConstructor
public class CategoryController {
    private final CategoryService categoryService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @SecurityRequirements
    public List<CategoryResponse> getCategories() {
        return categoryService.getAllCategories().stream().map(DtoMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    public CategoryResponse getCategory(@PathVariable UUID id) {
        Category category = categoryService.getCategoryById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Category " + id + " not found"));
        return DtoMapper.toResponse(category);
    }

    @GetMapping("/{id}/places")
    @SecurityRequirements
    public List<PlaceResponse> getCategoryPlaces(@PathVariable UUID id) {
        return categoryService.getPlacesByCategoryId(id).stream().map(DtoMapper::toResponse).toList();
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<CategoryResponse> createCategory(@Valid @RequestBody CategoryRequest request, Authentication authentication) {
        requireAdmin(authentication);
        if (categoryService.getCategoryByName(request.name()).isPresent()) {
            throw new ConflictException("Category '" + request.name() + "' already exists");
        }
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        category.setIcon(request.icon());
        Category created = categoryService.createCategory(category);
        return ResponseEntity.created(URI.create("/api/v1/categories/" + created.getId())).body(DtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public CategoryResponse updateCategory(@PathVariable UUID id, @Valid @RequestBody CategoryRequest request, Authentication authentication) {
        requireAdmin(authentication);
        getCategory(id);
        Category category = new Category();
        category.setName(request.name());
        category.setDescription(request.description());
        category.setIcon(request.icon());
        return DtoMapper.toResponse(categoryService.updateCategory(id, category));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteCategory(@PathVariable UUID id, Authentication authentication) {
        requireAdmin(authentication);
        getCategory(id);
        categoryService.deleteCategory(id);
        return ResponseEntity.noContent().build();
    }

    private void requireAdmin(Authentication authentication) {
        if (!currentUserService.isAdmin(authentication)) {
            throw new AccessDeniedException("Admin role required");
        }
    }
}
