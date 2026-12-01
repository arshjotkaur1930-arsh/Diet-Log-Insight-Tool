package com.dietlog.repository;

import java.util.List;
import java.util.Optional;

import com.dietlog.model.UserProfile;

/**
 * Defines operations for storing and retrieving user profiles.
 */
public interface UserRepository {

    void save(UserProfile user);

    Optional<UserProfile> findById(String userId);

    List<UserProfile> findAll();

    boolean existsById(String userId);

    void deleteById(String userId);
}