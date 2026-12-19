package com.essadany.localadvisor.seed;

import com.essadany.localadvisor.dto.ReviewRequest;
import com.essadany.localadvisor.model.Category;
import com.essadany.localadvisor.model.Image;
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
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;
import org.springframework.boot.ApplicationArguments;
import org.springframework.boot.ApplicationRunner;
import org.springframework.boot.autoconfigure.condition.ConditionalOnProperty;
import org.springframework.context.annotation.Profile;
import org.springframework.security.crypto.password.PasswordEncoder;
import org.springframework.stereotype.Component;
import org.springframework.transaction.annotation.Transactional;

import java.util.ArrayList;
import java.util.List;

@Component
@Profile("dev")
@ConditionalOnProperty(prefix = "app.seed", name = "enabled", havingValue = "true")
@RequiredArgsConstructor
@Slf4j
public class DevDataSeeder implements ApplicationRunner {

    static final String TEST_PASSWORD = "Password123!";

    private static final List<UserSeed> USERS = List.of(
            new UserSeed("Admin Test", "admin@test.local", Role.ADMIN),
            new UserSeed("Alice Test", "alice@test.local", Role.USER),
            new UserSeed("Bob Test", "bob@test.local", Role.USER),
            new UserSeed("Chloé Test", "chloe@test.local", Role.USER)
    );

    private static final List<CategorySeed> CATEGORIES = List.of(
            new CategorySeed("Restaurants", "Bonnes adresses pour manger", "https://api.iconify.design/lucide/utensils.svg?color=%23059669"),
            new CategorySeed("Cafés", "Cafés et salons de thé", "https://api.iconify.design/lucide/coffee.svg?color=%23059669"),
            new CategorySeed("Bars", "Bars et lieux de nuit", "https://api.iconify.design/lucide/wine.svg?color=%23059669"),
            new CategorySeed("Musées", "Musées et lieux culturels", "https://api.iconify.design/lucide/landmark.svg?color=%23059669"),
            new CategorySeed("Parcs", "Espaces verts et promenades", "https://api.iconify.design/lucide/trees.svg?color=%23059669")
    );

    private static final List<List<String>> PLACE_NAMES = List.of(
            List.of("Le Petit Bistro", "La Table de Lyon", "Chez Marcel", "Le Comptoir du Sud", "L'Atelier Gourmand"),
            List.of("Café de la Place", "Le Matin Calme", "Brûlerie Centrale", "Thé et Compagnie", "Le Coin Café"),
            List.of("Le Cellier", "La Cave à Bières", "Le Comptoir Nuit", "Bar des Amis", "L'Antidote"),
            List.of("Musée des Beaux-Arts", "Musée d'Histoire Naturelle", "Musée Moderne", "Musée de la Marine", "Musée du Textile"),
            List.of("Parc des Buttes", "Jardin Public", "Parc de la Tête d'Or", "Parc Saint-Pierre", "Square des Lilas")
    );

    private static final List<String> CITIES = List.of("Paris", "Lyon", "Marseille", "Bordeaux", "Lille");
    private static final List<String> ZIPS = List.of("75001", "69001", "13001", "33000", "59000");

    private final UserRepository userRepository;
    private final PlaceRepository placeRepository;
    private final ReviewRepository reviewRepository;
    private final ImageRepository imageRepository;
    private final FavoriteRepository favoriteRepository;
    private final UserService userService;
    private final CategoryService categoryService;
    private final PlaceService placeService;
    private final ReviewService reviewService;
    private final ImageService imageService;
    private final FavoriteService favoriteService;
    private final PasswordEncoder passwordEncoder;

    @Override
    @Transactional
    public void run(ApplicationArguments args) {
        List<User> users = USERS.stream().map(this::ensureUser).toList();
        User admin = users.getFirst();
        List<User> reviewers = users.subList(1, users.size());

        List<Place> places = new ArrayList<>();
        List<String> placeNames = new ArrayList<>();
        List<String> placeIcons = new ArrayList<>();
        int placeIndex = 0;
        for (int categoryIndex = 0; categoryIndex < CATEGORIES.size(); categoryIndex++) {
            Category category = ensureCategory(CATEGORIES.get(categoryIndex));
            for (String placeName : PLACE_NAMES.get(categoryIndex)) {
                int cityIndex = placeIndex % CITIES.size();
                Place place = ensurePlace(placeName, category, admin, placeIndex, CITIES.get(cityIndex), ZIPS.get(cityIndex));
                places.add(place);
                placeNames.add(placeName);
                placeIcons.add(category.getIcon());
                placeIndex++;
            }
        }

        int reviewCount = 0;
        for (int index = 0; index < places.size(); index++) {
            Place place = places.get(index);
            String placeName = placeNames.get(index);
            if (index % 2 == 0) {
                ensureReview(reviewers.get(0), place, 3 + index % 3, "Avis de test d'Alice sur " + placeName + ".");
                reviewCount++;
            }
            if (index % 3 == 0) {
                ensureReview(reviewers.get(1), place, 2 + index % 4, "Avis de test de Bob sur " + placeName + ".");
                reviewCount++;
            }
            if (index % 5 == 0) {
                ensureReview(reviewers.get(2), place, 3 + index % 3, "Avis de test de Chloé sur " + placeName + ".");
                reviewCount++;
            }
        }

        int imageCount = 0;
        for (int index = 0; index < places.size(); index++) {
            ensureImage(reviewers.get(index % reviewers.size()), places.get(index), placeIcons.get(index));
            imageCount++;
        }

        int favoriteCount = 0;
        for (int index = 0; index < places.size(); index++) {
            Place place = places.get(index);
            if (index % 5 == 0) {
                ensureFavorite(reviewers.get(0), place);
                favoriteCount++;
            }
            if (index % 7 == 0) {
                ensureFavorite(reviewers.get(1), place);
                favoriteCount++;
            }
            if (index % 11 == 0) {
                ensureFavorite(reviewers.get(2), place);
                favoriteCount++;
            }
        }

        log.info("Dev seed ready: {} users, {} categories, {} places, {} reviews, {} images, {} favorites",
                users.size(), CATEGORIES.size(), places.size(), reviewCount, imageCount, favoriteCount);
    }

    private User ensureUser(UserSeed seed) {
        return userRepository.findByEmail(seed.email())
                .map(existing -> {
                    if (existing.getRole() != seed.role()) {
                        existing.setRole(seed.role());
                        return userService.saveUser(existing);
                    }
                    return existing;
                })
                .orElseGet(() -> userService.saveUser(User.builder()
                        .name(seed.name())
                        .email(seed.email())
                        .password(passwordEncoder.encode(TEST_PASSWORD))
                        .role(seed.role())
                        .build()));
    }

    private Category ensureCategory(CategorySeed seed) {
        return categoryService.getCategoryByName(seed.name())
                .map(existing -> {
                    if (!seed.description().equals(existing.getDescription())
                            || !seed.icon().equals(existing.getIcon())) {
                        existing.setDescription(seed.description());
                        existing.setIcon(seed.icon());
                        return categoryService.updateCategory(existing.getId(), existing);
                    }
                    return existing;
                })
                .orElseGet(() -> categoryService.createCategory(Category.builder()
                        .name(seed.name())
                        .description(seed.description())
                        .icon(seed.icon())
                        .build()));
    }

    private Place ensurePlace(String name, Category category, User admin, int index, String city, String zip) {
        return placeRepository.findFirstByName(name)
                .orElseGet(() -> placeService.createPlace(Place.builder()
                        .name(name)
                        .address((index + 1) + " rue de la République")
                        .city(city)
                        .zip(zip)
                        .country("France")
                        .website("https://example.com/places/place-" + index)
                        .phone("+33 1 00 00 00 " + String.format("%02d", index))
                        .description("Lieu de test à " + city + " pour valider LocalAdvisor.")
                        .build(), category.getId(), admin));
    }

    private void ensureReview(User user, Place place, int rating, String content) {
        if (!reviewRepository.existsByUserAndPlace(user, place)) {
            reviewService.createReview(new ReviewRequest(place.getId(), content, rating), user);
        }
    }

    private void ensureImage(User user, Place place, String url) {
        List<Image> images = imageRepository.findAllByPlace(place);
        if (images.isEmpty()) {
            imageService.createImage(place.getId(), user, url);
            return;
        }
        Image image = images.getFirst();
        if (!url.equals(image.getUrl())) {
            image.setUrl(url);
            imageRepository.save(image);
        }
    }

    private void ensureFavorite(User user, Place place) {
        if (!favoriteRepository.existsByUserAndPlace(user, place)) {
            favoriteService.addFavorite(user.getId(), place.getId());
        }
    }

    private record UserSeed(String name, String email, Role role) {
    }

    private record CategorySeed(String name, String description, String icon) {
    }
}
