package com.essadany.localadvisor.seed;

import com.essadany.localadvisor.dto.ReviewRequest;
import com.essadany.localadvisor.model.Category;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Role;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.repository.FavoriteRepository;
import com.essadany.localadvisor.repository.ImageRepository;
import com.essadany.localadvisor.repository.PlaceRepository;
import com.essadany.localadvisor.repository.ReviewRepository;
import com.essadany.localadvisor.repository.UserRepository;
import com.essadany.localadvisor.service.CategoryService;
import com.essadany.localadvisor.service.FavoriteService;
import com.essadany.localadvisor.service.ImageService;
import com.essadany.localadvisor.service.PlaceService;
import com.essadany.localadvisor.service.ReviewService;
import com.essadany.localadvisor.service.UserService;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.extension.ExtendWith;
import org.mockito.InjectMocks;
import org.mockito.Mock;
import org.mockito.junit.jupiter.MockitoExtension;
import org.springframework.security.crypto.password.PasswordEncoder;

import java.util.Map;
import java.util.Optional;
import java.util.UUID;

import static org.mockito.ArgumentMatchers.any;
import static org.mockito.ArgumentMatchers.anyString;
import static org.mockito.Mockito.never;
import static org.mockito.Mockito.times;
import static org.mockito.Mockito.verify;
import static org.mockito.Mockito.verifyNoInteractions;
import static org.mockito.Mockito.when;

@ExtendWith(MockitoExtension.class)
class DevDataSeederTest {

    @Mock
    private UserRepository userRepository;
    @Mock
    private PlaceRepository placeRepository;
    @Mock
    private ReviewRepository reviewRepository;
    @Mock
    private ImageRepository imageRepository;
    @Mock
    private FavoriteRepository favoriteRepository;
    @Mock
    private UserService userService;
    @Mock
    private CategoryService categoryService;
    @Mock
    private PlaceService placeService;
    @Mock
    private ReviewService reviewService;
    @Mock
    private ImageService imageService;
    @Mock
    private FavoriteService favoriteService;
    @Mock
    private PasswordEncoder passwordEncoder;

    @InjectMocks
    private DevDataSeeder seeder;

    @Test
    void seedsExpectedDatasetWhenDatabaseEmpty() {
        when(userRepository.findByEmail(anyString())).thenReturn(Optional.empty());
        when(userService.saveUser(any(User.class))).thenAnswer(invocation -> {
            User user = invocation.getArgument(0);
            user.setId(UUID.randomUUID());
            return user;
        });
        when(categoryService.getCategoryByName(anyString())).thenReturn(Optional.empty());
        when(categoryService.createCategory(any(Category.class))).thenAnswer(invocation -> {
            Category category = invocation.getArgument(0);
            category.setId(UUID.randomUUID());
            return category;
        });
        when(placeRepository.findFirstByName(anyString())).thenReturn(Optional.empty());
        when(placeService.createPlace(any(Place.class), any(UUID.class), any(User.class))).thenAnswer(invocation -> {
            Place place = invocation.getArgument(0);
            place.setId(UUID.randomUUID());
            return place;
        });
        when(reviewRepository.existsByUserAndPlace(any(User.class), any(Place.class))).thenReturn(false);
        when(imageRepository.existsByPlaceAndUrl(any(Place.class), anyString())).thenReturn(false);
        when(favoriteRepository.existsByUserAndPlace(any(User.class), any(Place.class))).thenReturn(false);

        seeder.run(null);

        verify(passwordEncoder, times(4)).encode(DevDataSeeder.TEST_PASSWORD);
        verify(userService, times(4)).saveUser(any(User.class));
        verify(categoryService, times(5)).createCategory(any(Category.class));
        verify(placeService, times(25)).createPlace(any(Place.class), any(UUID.class), any(User.class));
        verify(reviewService, times(27)).createReview(any(ReviewRequest.class), any(User.class));
        verify(imageService, times(25)).createImage(any(UUID.class), any(User.class), anyString());
        verify(favoriteService, times(12)).addFavorite(any(UUID.class), any(UUID.class));
    }

    @Test
    void doesNotWriteWhenDataAlreadyExists() {
        Map<String, User> existingUsers = Map.of(
                "admin@test.local", User.builder().id(UUID.randomUUID()).name("Admin Test")
                        .email("admin@test.local").password("x").role(Role.ADMIN).build(),
                "alice@test.local", User.builder().id(UUID.randomUUID()).name("Alice Test")
                        .email("alice@test.local").password("x").role(Role.USER).build(),
                "bob@test.local", User.builder().id(UUID.randomUUID()).name("Bob Test")
                        .email("bob@test.local").password("x").role(Role.USER).build(),
                "chloe@test.local", User.builder().id(UUID.randomUUID()).name("Chloé Test")
                        .email("chloe@test.local").password("x").role(Role.USER).build()
        );
        when(userRepository.findByEmail(anyString()))
                .thenAnswer(invocation -> Optional.ofNullable(existingUsers.get(invocation.getArgument(0, String.class))));
        when(categoryService.getCategoryByName(anyString()))
                .thenAnswer(invocation -> Optional.of(Category.builder()
                        .id(UUID.randomUUID())
                        .name(invocation.getArgument(0, String.class))
                        .build()));
        when(placeRepository.findFirstByName(anyString()))
                .thenAnswer(invocation -> Optional.of(Place.builder()
                        .id(UUID.randomUUID())
                        .name(invocation.getArgument(0, String.class))
                        .build()));
        when(reviewRepository.existsByUserAndPlace(any(User.class), any(Place.class))).thenReturn(true);
        when(imageRepository.existsByPlaceAndUrl(any(Place.class), anyString())).thenReturn(true);
        when(favoriteRepository.existsByUserAndPlace(any(User.class), any(Place.class))).thenReturn(true);

        seeder.run(null);

        verifyNoInteractions(passwordEncoder);
        verify(userService, never()).saveUser(any(User.class));
        verify(categoryService, never()).createCategory(any(Category.class));
        verify(placeService, never()).createPlace(any(Place.class), any(UUID.class), any(User.class));
        verify(reviewService, never()).createReview(any(ReviewRequest.class), any(User.class));
        verify(imageService, never()).createImage(any(UUID.class), any(User.class), anyString());
        verify(favoriteService, never()).addFavorite(any(UUID.class), any(UUID.class));
    }
}
