package com.essadany.localadvisor.controller;

import com.essadany.localadvisor.dto.DtoMapper;
import com.essadany.localadvisor.dto.ReviewRequest;
import com.essadany.localadvisor.dto.ReviewResponse;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Review;
import com.essadany.localadvisor.service.CurrentUserService;
import com.essadany.localadvisor.service.ReviewService;
import io.swagger.v3.oas.annotations.security.SecurityRequirements;
import jakarta.validation.Valid;
import lombok.RequiredArgsConstructor;
import org.springframework.http.HttpStatus;
import org.springframework.http.ResponseEntity;
import org.springframework.security.core.Authentication;
import org.springframework.web.bind.annotation.DeleteMapping;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.PutMapping;
import org.springframework.web.bind.annotation.RequestBody;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseStatus;
import org.springframework.web.bind.annotation.RestController;

import java.net.URI;
import java.util.List;
import java.util.UUID;

@RestController
@RequestMapping("/api/v1/reviews")
@RequiredArgsConstructor
public class ReviewController {
    private final ReviewService reviewService;
    private final CurrentUserService currentUserService;

    @GetMapping
    @SecurityRequirements
    public List<ReviewResponse> getReviews(
            @RequestParam(required = false) UUID placeId,
            @RequestParam(required = false) UUID userId) {
        return reviewService.getReviews(placeId, userId).stream().map(DtoMapper::toResponse).toList();
    }

    @GetMapping("/{id}")
    @SecurityRequirements
    public ReviewResponse getReview(@PathVariable UUID id) {
        Review review = reviewService.getReviewById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
        return DtoMapper.toResponse(review);
    }

    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    public ResponseEntity<ReviewResponse> createReview(@Valid @RequestBody ReviewRequest request, Authentication authentication) {
        Review created = reviewService.createReview(request, currentUserService.requireUser(authentication));
        return ResponseEntity.created(URI.create("/api/v1/reviews/" + created.getId())).body(DtoMapper.toResponse(created));
    }

    @PutMapping("/{id}")
    public ReviewResponse updateReview(@PathVariable UUID id, @Valid @RequestBody ReviewRequest request, Authentication authentication) {
        return DtoMapper.toResponse(reviewService.updateReview(id, request, currentUserService.requireUser(authentication)));
    }

    @DeleteMapping("/{id}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    public ResponseEntity<Void> deleteReview(@PathVariable UUID id, Authentication authentication) {
        reviewService.deleteReview(id, currentUserService.requireUser(authentication));
        return ResponseEntity.noContent().build();
    }
}
