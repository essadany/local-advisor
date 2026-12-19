package com.essadany.localadvisor.service;

import com.essadany.localadvisor.dto.ReviewRequest;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Review;
import com.essadany.localadvisor.model.Role;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.repository.PlaceRepository;
import com.essadany.localadvisor.repository.ReviewRepository;
import com.essadany.localadvisor.repository.UserRepository;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;

import java.math.BigDecimal;
import java.util.List;
import java.util.Optional;
import java.util.UUID;

import static org.junit.jupiter.api.Assertions.assertEquals;
import static org.junit.jupiter.api.Assertions.assertNull;
import static org.junit.jupiter.api.Assertions.assertSame;
import static org.mockito.ArgumentMatchers.any;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class ReviewServiceTest {

    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private UserRepository userRepository;
    @Mock
    private PlaceRepository placeRepository;

    @InjectMocks
    private ReviewService reviewService;

    @Test
    void createReviewRecalculatesPlaceRating() {
        UUID placeId = UUID.randomUUID();
        User user = User.builder().id(UUID.randomUUID()).role(Role.USER).build();
        Place place = Place.builder().id(placeId).name("Bistro").build();
        Review saved = Review.builder().id(UUID.randomUUID()).rating(4).place(place).user(user).build();

        when(placeRepository.findById(placeId)).thenReturn(Optional.of(place));
        when(reviewRepository.save(any(Review.class))).thenReturn(saved);
        when(reviewRepository.findByPlaceId(placeId)).thenReturn(List.of(
                Review.builder().rating(2).build(),
                Review.builder().rating(5).build()
        ));

        Review result = reviewService.createReview(new ReviewRequest(placeId, "Très bien", 4), user);

        assertSame(saved, result);
        assertEquals(new BigDecimal("3.5"), place.getRatingAvg());
        assertEquals(2, place.getRatingCount());
        verify(placeRepository).save(place);
    }

    @Test
    void deleteReviewClearsPlaceRatingWhenLastReviewIsRemoved() {
        UUID reviewId = UUID.randomUUID();
        UUID placeId = UUID.randomUUID();
        User user = User.builder().id(UUID.randomUUID()).role(Role.USER).build();
        Place place = Place.builder().id(placeId).ratingAvg(new BigDecimal("4.0")).ratingCount(1).build();
        Review review = Review.builder().id(reviewId).rating(4).place(place).user(user).build();

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(reviewRepository.findByPlaceId(placeId)).thenReturn(List.of());

        reviewService.deleteReview(reviewId, user);

        assertNull(place.getRatingAvg());
        assertEquals(0, place.getRatingCount());
        verify(reviewRepository).delete(review);
        verify(placeRepository).save(place);
    }

    @Test
    void updateReviewRecalculatesBothPlacesWhenReviewMoves() {
        UUID reviewId = UUID.randomUUID();
        UUID oldPlaceId = UUID.randomUUID();
        UUID newPlaceId = UUID.randomUUID();
        User user = User.builder().id(UUID.randomUUID()).role(Role.USER).build();
        Place oldPlace = Place.builder().id(oldPlaceId).ratingAvg(new BigDecimal("4.0")).ratingCount(1).build();
        Place newPlace = Place.builder().id(newPlaceId).build();
        Review review = Review.builder().id(reviewId).rating(4).place(oldPlace).user(user).build();

        when(reviewRepository.findById(reviewId)).thenReturn(Optional.of(review));
        when(placeRepository.findById(newPlaceId)).thenReturn(Optional.of(newPlace));
        when(reviewRepository.save(review)).thenReturn(review);
        when(reviewRepository.findByPlaceId(oldPlaceId)).thenReturn(List.of());
        when(reviewRepository.findByPlaceId(newPlaceId)).thenReturn(List.of(Review.builder().rating(5).build()));

        reviewService.updateReview(reviewId, new ReviewRequest(newPlaceId, "Déplacé", 5), user);

        assertNull(oldPlace.getRatingAvg());
        assertEquals(0, oldPlace.getRatingCount());
        assertEquals(new BigDecimal("5.0"), newPlace.getRatingAvg());
        assertEquals(1, newPlace.getRatingCount());
        verify(placeRepository).save(oldPlace);
        verify(placeRepository).save(newPlace);
    }
}
