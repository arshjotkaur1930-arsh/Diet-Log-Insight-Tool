package com.dietlog.repository;

import java.util.List;
import java.util.Optional;

import com.dietlog.model.FoodItem;

/**
 * Defines operations for managing food catalogue records.
 */
public interface FoodRepository {

    void save(FoodItem food);

    Optional<FoodItem> findById(String foodId);

    List<FoodItem> findAll();

    boolean existsById(String foodId);

    void deleteById(String foodId);
}