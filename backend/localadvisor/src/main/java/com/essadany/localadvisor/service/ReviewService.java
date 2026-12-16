package com.essadany.localadvisor.service;

import com.essadany.localadvisor.dto.ReviewRequest;
import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Review;
import com.essadany.localadvisor.model.Role;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.repository.PlaceRepository;
import com.essadany.localadvisor.repository.ReviewRepository;
import com.essadany.localadvisor.repository.UserRepository;
import lombok.RequiredArgsConstructor;
import org.springframework.security.access.AccessDeniedException;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

@Service
@Transactional
@RequiredArgsConstructor
public class ReviewService {
    private final ReviewRepository reviewRepository;
    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;

    public Review createReview(ReviewRequest request, User currentUser) {
        Place place = placeRepository.findById(request.placeId())
                .orElseThrow(() -> new ResourceNotFoundException("Place " + request.placeId() + " not found"));
        Review review = new Review();
        review.setContent(request.content());
        review.setRating(request.rating());
        review.setUser(currentUser);
        review.setPlace(place);
        return reviewRepository.save(review);
    }

    @Transactional(readOnly = true)
    public List<Review> getReviews(UUID placeId, UUID userId) {
        if (placeId != null) {
            return reviewRepository.findByPlaceId(placeId);
        }
        if (userId != null) {
            return reviewRepository.findByUserId(userId);
        }
        return reviewRepository.findAll();
    }

    public void deleteReview(UUID id, User currentUser) {
        Review existing = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
        requireOwnerOrAdmin(currentUser, existing);
        reviewRepository.delete(existing);
    }

    public Review updateReview(UUID id, ReviewRequest request, User currentUser) {
        Review existing = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
        requireOwnerOrAdmin(currentUser, existing);
        existing.setContent(request.content());
        existing.setRating(request.rating());
        if (!existing.getPlace().getId().equals(request.placeId())) {
            Place place = placeRepository.findById(request.placeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Place " + request.placeId() + " not found"));
            existing.setPlace(place);
        }
        return reviewRepository.save(existing);
    }

    @Transactional(readOnly = true)
    public Optional<Review> getReviewById(UUID id) {
        return reviewRepository.findById(id);
    }

    private void requireOwnerOrAdmin(User currentUser, Review review) {
        if (currentUser.getRole() != Role.ADMIN && !review.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You cannot modify this review");
        }
    }
}
