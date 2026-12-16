package com.essadany.localadvisor.service;

import com.essadany.localadvisor.exception.ResourceNotFoundException;
import com.essadany.localadvisor.model.Image;
import com.essadany.localadvisor.model.Place;
import com.essadany.localadvisor.model.Role;
import com.essadany.localadvisor.model.User;
import com.essadany.localadvisor.repository.ImageRepository;
import com.essadany.localadvisor.repository.PlaceRepository;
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
public class ImageService {
    private final ImageRepository imageRepository;
    private final PlaceRepository placeRepository;
    private final UserRepository userRepository;

    public Image createImage(UUID placeId, User currentUser, String imageUrl) {
        Place place = placeRepository.findById(placeId)
                .orElseThrow(() -> new ResourceNotFoundException("Place " + placeId + " not found"));

        Image image = new Image();
        image.setUrl(imageUrl);
        image.setPlace(place);
        image.setUser(currentUser);

        return imageRepository.save(image);
    }

    @Transactional(readOnly = true)
    public List<Image> getImages(UUID placeId, UUID userId) {
        if (placeId != null) {
            Place place = placeRepository.findById(placeId)
                    .orElseThrow(() -> new ResourceNotFoundException("Place " + placeId + " not found"));
            return imageRepository.findAllByPlace(place);
        }
        if (userId != null) {
            User user = userRepository.findById(userId)
                    .orElseThrow(() -> new ResourceNotFoundException("User " + userId + " not found"));
            return imageRepository.findAllByUser(user);
        }
        return imageRepository.findAll();
    }

    @Transactional(readOnly = true)
    public Optional<Image> getImageById(UUID imageId) {
        return imageRepository.findById(imageId);
    }

    public void deleteImage(UUID imageId, User currentUser) {
        Image image = imageRepository.findById(imageId)
                .orElseThrow(() -> new ResourceNotFoundException("Image " + imageId + " not found"));
        if (currentUser.getRole() != Role.ADMIN && !image.getUser().getId().equals(currentUser.getId())) {
            throw new AccessDeniedException("You cannot delete this image");
        }
        imageRepository.delete(image);
    }
}
