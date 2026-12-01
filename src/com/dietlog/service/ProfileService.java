
package com.dietlog.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.dietlog.model.UserProfile;
import com.dietlog.repository.UserRepository;
import com.dietlog.repository.MealRepository;

/**
 * Handles business operations related to user profiles.
 *
 * Coordinates profile creation, retrieval and deletion
 * through repository abstractions.
 */
public class ProfileService {

    private final UserRepository userRepository;
    private final MealRepository mealRepository;

    public ProfileService(
            UserRepository userRepository,
            MealRepository mealRepository) {

        if (userRepository == null || mealRepository == null) {
            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.userRepository = userRepository;
        this.mealRepository = mealRepository;
    }

    public UserProfile createProfile(
            String name,
            int age,
            double calorieTarget,
            double proteinTarget,
            double carbohydrateTarget,
            double fatTarget) {

        String userId = generateUserId();

        UserProfile profile = new UserProfile(
                userId,
                name,
                age,
                calorieTarget,
                proteinTarget,
                carbohydrateTarget,
                fatTarget
        );

        userRepository.save(profile);

        return profile;
    }

    public Optional<UserProfile> getProfileById(String userId) {
        validateUserId(userId);
        return userRepository.findById(userId);
    }

    public List<UserProfile> getAllProfiles() {
        return userRepository.findAll();
    }

    /**
     * Prevents deletion when meal history exists.
     */
    public void deleteProfile(String userId) {

        validateUserId(userId);

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "User profile not found: " + userId
            );
        }

        if (!mealRepository.findByUserId(userId).isEmpty()) {
            throw new IllegalStateException(
                    "Cannot delete user because meal records exist."
            );
        }

        userRepository.deleteById(userId);
    }

    private String generateUserId() {

        String userId;

        do {
            userId = "USR-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (userRepository.existsById(userId));

        return userId;
    }

    private void validateUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be empty."
            );
        }
    }
}
