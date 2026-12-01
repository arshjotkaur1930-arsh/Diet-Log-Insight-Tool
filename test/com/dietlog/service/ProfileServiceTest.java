package com.dietlog.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dietlog.model.MealEntry;
import com.dietlog.model.UserProfile;
import com.dietlog.repository.MealRepository;
import com.dietlog.repository.UserRepository;

class ProfileServiceTest {

    private ProfileService profileService;
    private FakeUserRepository userRepository;
    private FakeMealRepository mealRepository;

    @BeforeEach
    void setUp() {
        userRepository = new FakeUserRepository();
        mealRepository = new FakeMealRepository();

        profileService = new ProfileService(
                userRepository,
                mealRepository
        );
    }

    @Test
    void shouldCreateUserProfileSuccessfully() {

        UserProfile profile = profileService.createProfile(
                "Arsh",
                19,
                2000,
                100,
                250,
                60
        );

        assertNotNull(profile);
        assertEquals("Arsh", profile.getName());
        assertTrue(profile.getUserId().startsWith("USR-"));
        assertTrue(userRepository.existsById(profile.getUserId()));
    }

    @Test
    void shouldRejectInvalidUserAge() {

        assertThrows(
                IllegalArgumentException.class,
                () -> profileService.createProfile(
                        "Arsh",
                        -1,
                        2000,
                        100,
                        250,
                        60
                )
        );
    }

    @Test
    void shouldRetrieveExistingUserProfile() {

        UserProfile created = profileService.createProfile(
                "Arsh",
                19,
                2000,
                100,
                250,
                60
        );

        Optional<UserProfile> result =
                profileService.getProfileById(created.getUserId());

        assertTrue(result.isPresent());
        assertEquals(created.getUserId(), result.get().getUserId());
    }

    @Test
    void shouldRejectEmptyUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> profileService.getProfileById(" ")
        );
    }

    @Test
    void shouldPreventDeletingUserWithMealRecords() {

        UserProfile profile = profileService.createProfile(
                "Arsh",
                19,
                2000,
                100,
                250,
                60
        );

        mealRepository.hasMealRecords = true;

        assertThrows(
                IllegalStateException.class,
                () -> profileService.deleteProfile(profile.getUserId())
        );

        assertTrue(userRepository.existsById(profile.getUserId()));
    }

    @Test
    void shouldDeleteUserWithoutMealRecords() {

        UserProfile profile = profileService.createProfile(
                "Arsh",
                19,
                2000,
                100,
                250,
                60
        );

        profileService.deleteProfile(profile.getUserId());

        assertFalse(userRepository.existsById(profile.getUserId()));
    }

    @Test
    void shouldRejectDeletingNonExistingUser() {

        assertThrows(
                IllegalArgumentException.class,
                () -> profileService.deleteProfile("USR-INVALID")
        );
    }

    // In-memory user repository for testing
    private static class FakeUserRepository implements UserRepository {

        private final Map<String, UserProfile> users = new HashMap<>();

        @Override
        public void save(UserProfile user) {
            users.put(user.getUserId(), user);
        }

        @Override
        public Optional<UserProfile> findById(String userId) {
            return Optional.ofNullable(users.get(userId));
        }

        @Override
        public List<UserProfile> findAll() {
            return new ArrayList<>(users.values());
        }

        @Override
        public boolean existsById(String userId) {
            return users.containsKey(userId);
        }

        @Override
        public void deleteById(String userId) {
            users.remove(userId);
        }
    }

    // In-memory meal repository for testing
    private static class FakeMealRepository implements MealRepository {

        private boolean hasMealRecords = false;

        @Override
        public void save(MealEntry entry) {
        }

        @Override
        public List<MealEntry> findAll() {
            return Collections.emptyList();
        }

        @Override
        public List<MealEntry> findByUserId(String userId) {
            return hasMealRecords
                    ? Collections.singletonList(null)
                    : Collections.emptyList();
        }

        @Override
        public List<MealEntry> findByDate(LocalDate date) {
            return Collections.emptyList();
        }

        @Override
        public List<MealEntry> findByUserIdAndDate(
                String userId,
                LocalDate date) {
            return Collections.emptyList();
        }

        @Override
        public boolean existsById(String entryId) {
            return false;
        }

        @Override
        public void deleteById(String entryId) {
        }
    }
}
