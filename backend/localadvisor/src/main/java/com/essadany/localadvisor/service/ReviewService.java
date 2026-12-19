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

import java.math.BigDecimal;
import java.math.RoundingMode;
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
        Review saved = reviewRepository.save(review);
        updatePlaceRating(place);
        return saved;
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
        Place place = existing.getPlace();
        reviewRepository.delete(existing);
        updatePlaceRating(place);
    }

    public Review updateReview(UUID id, ReviewRequest request, User currentUser) {
        Review existing = reviewRepository.findById(id)
                .orElseThrow(() -> new ResourceNotFoundException("Review " + id + " not found"));
        requireOwnerOrAdmin(currentUser, existing);
        Place previousPlace = existing.getPlace();
        existing.setContent(request.content());
        existing.setRating(request.rating());
        Place currentPlace = previousPlace;
        if (!previousPlace.getId().equals(request.placeId())) {
            currentPlace = placeRepository.findById(request.placeId())
                    .orElseThrow(() -> new ResourceNotFoundException("Place " + request.placeId() + " not found"));
            existing.setPlace(currentPlace);
        }
        Review saved = reviewRepository.save(existing);
        updatePlaceRating(previousPlace);
        if (!currentPlace.getId().equals(previousPlace.getId())) {
            updatePlaceRating(currentPlace);
        }
        return saved;
    }

    @Transactional(readOnly = true)
    public Optional<Review> getReviewById(UUID id) {
        return reviewRepository.findById(id);
    }

    private void updatePlaceRating(Place place) {
        List<Review> reviews = reviewRepository.findByPlaceId(place.getId());
        int count = reviews.size();
        place.setRatingCount(count);
        if (count == 0) {
            place.setRatingAvg(null);
        } else {
            BigDecimal total = reviews.stream()
                    .map(review -> BigDecimal.valueOf(review.getRating()))
                    .reduce(BigDecimal.ZERO, BigDecimal::add);
            place.setRatingAvg(total.divide(BigDecimal.valueOf(count), 1, RoundingMode.HALF_UP));
        }
        placeRepository.save(place);
    }

    private void requireOwnerOrAdmin(User currentUser, Review review) {
        if (currentUser.getRole() != Role.ADMIN && !review.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You cannot modify this review");
        }
    }
}
