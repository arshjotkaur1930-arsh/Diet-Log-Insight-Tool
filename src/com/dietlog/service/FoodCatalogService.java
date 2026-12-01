
package com.dietlog.service;

import java.util.List;
import java.util.Optional;
import java.util.UUID;

import com.dietlog.model.FoodItem;
import com.dietlog.repository.FoodRepository;
import com.dietlog.repository.MealRepository;

/**
 * Handles business operations related to the food catalogue.
 *
 * Coordinates food creation, searching, retrieval and deletion.
 */
public class FoodCatalogService {

    private final FoodRepository foodRepository;
    private final MealRepository mealRepository;

    public FoodCatalogService(
            FoodRepository foodRepository,
            MealRepository mealRepository) {

        if (foodRepository == null || mealRepository == null) {
            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.foodRepository = foodRepository;
        this.mealRepository = mealRepository;
    }

    public FoodItem addFood(
            String name,
            double calories,
            double protein,
            double carbohydrates,
            double fat) {

        String foodId = generateFoodId();

        FoodItem food = new FoodItem(
                foodId,
                name,
                calories,
                protein,
                carbohydrates,
                fat
        );

        foodRepository.save(food);

        return food;
    }

    public Optional<FoodItem> getFoodById(String foodId) {
        validateFoodId(foodId);
        return foodRepository.findById(foodId);
    }

    public List<FoodItem> getAllFoods() {
        return foodRepository.findAll();
    }

    public List<FoodItem> searchFoodByName(String name) {

        if (name == null || name.isBlank()) {
            throw new IllegalArgumentException(
                    "Search name cannot be empty."
            );
        }

        String searchTerm = name.trim();

        return foodRepository.findAll()
                .stream()
                .filter(food -> food.getName()
                        .toLowerCase()
                        .contains(searchTerm.toLowerCase()))
                .toList();
    }

    /**
     * Prevents deletion when meal records reference the food.
     */
    public void deleteFood(String foodId) {

        validateFoodId(foodId);

        if (!foodRepository.existsById(foodId)) {
            throw new IllegalArgumentException(
                    "Food item not found: " + foodId
            );
        }

        boolean isReferenced = mealRepository.findAll()
                .stream()
                .anyMatch(entry ->
                        entry.getFoodId().equals(foodId));

        if (isReferenced) {
            throw new IllegalStateException(
                    "Cannot delete food because meal records reference it."
            );
        }

        foodRepository.deleteById(foodId);
    }

    private String generateFoodId() {

        String foodId;

        do {
            foodId = "FOOD-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (foodRepository.existsById(foodId));

        return foodId;
    }

    private void validateFoodId(String foodId) {

        if (foodId == null || foodId.isBlank()) {
            throw new IllegalArgumentException(
                    "Food ID cannot be empty."
            );
        }
    }
}
