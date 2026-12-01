package com.dietlog.repository;

import java.time.LocalDate;
import java.util.List;

import com.dietlog.model.MealEntry;

/**
 * Defines operations for storing and retrieving meal entries.
 */
public interface MealRepository {

    void save(MealEntry entry);

    List<MealEntry> findAll();

    List<MealEntry> findByUserId(String userId);

    List<MealEntry> findByDate(LocalDate date);

    List<MealEntry> findByUserIdAndDate(
            String userId,
            LocalDate date
    );

    boolean existsById(String entryId);

    void deleteById(String entryId);
}