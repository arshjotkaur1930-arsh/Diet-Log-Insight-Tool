package com.dietlog.service;

import java.time.LocalDate;
import java.util.List;
import java.util.UUID;

import com.dietlog.model.FoodItem;
import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;
import com.dietlog.model.NutritionSummary;
import com.dietlog.repository.FoodRepository;
import com.dietlog.repository.MealRepository;
import com.dietlog.repository.UserRepository;

/**
 * Handles meal logging and nutritional calculations.
 *
 * Coordinates user profiles, food catalogue and meal records.
 */
public class MealLogService {

    private final UserRepository userRepository;
    private final FoodRepository foodRepository;
    private final MealRepository mealRepository;

    public MealLogService(
            UserRepository userRepository,
            FoodRepository foodRepository,
            MealRepository mealRepository) {

        if (userRepository == null
                || foodRepository == null
                || mealRepository == null) {

            throw new IllegalArgumentException(
                    "Repositories cannot be null."
            );
        }

        this.userRepository = userRepository;
        this.foodRepository = foodRepository;
        this.mealRepository = mealRepository;
    }

    /**
     * Records food consumption for a user.
     */
    public MealEntry logMeal(
            String userId,
            String foodId,
            MealType mealType,
            LocalDate date,
            double quantityInGrams) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be empty."
            );
        }

        if (foodId == null || foodId.isBlank()) {
            throw new IllegalArgumentException(
                    "Food ID cannot be empty."
            );
        }

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "User profile not found."
            );
        }

        FoodItem food = foodRepository.findById(foodId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Food item not found."
                        ));

        if (mealType == null) {
            throw new IllegalArgumentException(
                    "Meal type cannot be null."
            );
        }

        if (date == null) {
            throw new IllegalArgumentException(
                    "Meal date cannot be null."
            );
        }

        if (!Double.isFinite(quantityInGrams)
                || quantityInGrams <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be positive."
            );
        }

        MealEntry entry = new MealEntry(
                generateEntryId(),
                userId,
                foodId,
                mealType,
                date,
                quantityInGrams
        );

        mealRepository.save(entry);

        return entry;
    }

    /**
     * Calculates nutritional values for a single meal entry.
     */
    public NutritionSummary calculateEntryNutrition(
            MealEntry entry) {

        if (entry == null) {
            throw new IllegalArgumentException(
                    "Meal entry cannot be null."
            );
        }

        FoodItem food = foodRepository.findById(entry.getFoodId())
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "Food item not found."
                        ));

        double multiplier = entry.getQuantityInGrams() / 100.0;

        return new NutritionSummary(
                food.getCaloriesPer100g() * multiplier,
                food.getProteinPer100g() * multiplier,
                food.getCarbohydratesPer100g() * multiplier,
                food.getFatPer100g() * multiplier
        );
    }

    /**
     * Calculates total nutritional consumption for a user on a date.
     */
    public NutritionSummary calculateDailyNutrition(
            String userId,
            LocalDate date) {

        validateUserAndDate(userId, date);

        NutritionSummary summary = new NutritionSummary();

        List<MealEntry> entries =
                mealRepository.findByUserIdAndDate(userId, date);

        for (MealEntry entry : entries) {

            NutritionSummary nutrition =
                    calculateEntryNutrition(entry);

            summary.addNutrition(
                    nutrition.getTotalCalories(),
                    nutrition.getTotalProtein(),
                    nutrition.getTotalCarbohydrates(),
                    nutrition.getTotalFat()
            );
        }

        return summary;
    }

    /**
     * Retrieves all meals recorded by a user.
     */
    public List<MealEntry> getMealHistory(String userId) {

        validateUserId(userId);

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "User profile not found."
            );
        }

        return mealRepository.findByUserId(userId);
    }

    /**
     * Retrieves meals recorded by a user on a specific date.
     */
    public List<MealEntry> getDailyMeals(
            String userId,
            LocalDate date) {

        validateUserAndDate(userId, date);

        return mealRepository.findByUserIdAndDate(userId, date);
    }

    /**
     * Deletes an existing meal entry.
     */
    public void deleteMeal(String entryId) {

        if (entryId == null || entryId.isBlank()) {
            throw new IllegalArgumentException(
                    "Entry ID cannot be empty."
            );
        }

        if (!mealRepository.existsById(entryId)) {
            throw new IllegalArgumentException(
                    "Meal entry not found."
            );
        }

        mealRepository.deleteById(entryId);
    }

    private String generateEntryId() {

        String entryId;

        do {
            entryId = "MEAL-" + UUID.randomUUID()
                    .toString()
                    .substring(0, 8)
                    .toUpperCase();

        } while (mealRepository.existsById(entryId));

        return entryId;
    }

    private void validateUserId(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be empty."
            );
        }
    }

    private void validateUserAndDate(
            String userId,
            LocalDate date) {

        validateUserId(userId);

        if (date == null) {
            throw new IllegalArgumentException(
                    "Date cannot be null."
            );
        }

        if (!userRepository.existsById(userId)) {
            throw new IllegalArgumentException(
                    "User profile not found."
            );
        }
    }
}