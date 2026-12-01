package com.dietlog.service;

import static org.junit.jupiter.api.Assertions.*;

import java.time.LocalDate;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;

import com.dietlog.model.FoodItem;
import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;
import com.dietlog.repository.FoodRepository;
import com.dietlog.repository.MealRepository;

class FoodCatalogServiceTest {

    private FakeFoodRepository foodRepository;
    private FakeMealRepository mealRepository;
    private FoodCatalogService foodService;

    @BeforeEach
    void setUp() {
        foodRepository = new FakeFoodRepository();
        mealRepository = new FakeMealRepository();

        foodService = new FoodCatalogService(
                foodRepository, mealRepository
        );
    }

    @Test
    void shouldAddFoodSuccessfully() {

        FoodItem food = foodService.addFood(
                "Apple", 52, 0.3, 14, 0.2
        );

        assertNotNull(food);
        assertTrue(food.getFoodId().startsWith("FOOD-"));
        assertEquals("Apple", food.getName());
        assertTrue(foodRepository.existsById(food.getFoodId()));
    }

    @Test
    void shouldRetrieveExistingFood() {

        FoodItem food = new FoodItem(
                "FOOD-101", "Banana", 89, 1.1, 22.8, 0.3
        );

        foodRepository.save(food);

        Optional<FoodItem> result =
                foodService.getFoodById("FOOD-101");

        assertTrue(result.isPresent());
        assertEquals("Banana", result.get().getName());
    }

    @Test
    void shouldRejectEmptyFoodId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> foodService.getFoodById(" ")
        );
    }

    @Test
    void shouldReturnAllFoods() {

        foodRepository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        foodRepository.save(new FoodItem(
                "FOOD-102", "Banana", 89, 1.1, 22.8, 0.3
        ));

        List<FoodItem> foods = foodService.getAllFoods();

        assertEquals(2, foods.size());
    }

    @Test
    void shouldSearchFoodByNameIgnoringCase() {

        foodRepository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        foodRepository.save(new FoodItem(
                "FOOD-102", "Banana", 89, 1.1, 22.8, 0.3
        ));

        List<FoodItem> result =
                foodService.searchFoodByName("APP");

        assertEquals(1, result.size());
        assertEquals("Apple", result.get(0).getName());
    }

    @Test
    void shouldRejectEmptySearchName() {

        assertThrows(
                IllegalArgumentException.class,
                () -> foodService.searchFoodByName(" ")
        );
    }

    @Test
    void shouldPreventDeletingFoodUsedInMeal() {

        foodRepository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        mealRepository.save(new MealEntry(
                "MEAL-101",
                "USR-101",
                "FOOD-101",
                MealType.BREAKFAST,
                LocalDate.now(),
                100
        ));

        assertThrows(
                IllegalStateException.class,
                () -> foodService.deleteFood("FOOD-101")
        );

        assertTrue(foodRepository.existsById("FOOD-101"));
    }

    @Test
    void shouldDeleteFoodWithoutMealReferences() {

        foodRepository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        assertDoesNotThrow(
                () -> foodService.deleteFood("FOOD-101")
        );

        assertFalse(foodRepository.existsById("FOOD-101"));
    }

    @Test
    void shouldRejectDeletingNonExistingFood() {

        assertThrows(
                IllegalArgumentException.class,
                () -> foodService.deleteFood("FOOD-999")
        );
    }

    // In-memory fake repository for testing

    private static class FakeFoodRepository
            implements FoodRepository {

        private final Map<String, FoodItem> foods =
                new HashMap<>();

        @Override
        public void save(FoodItem food) {
            foods.put(food.getFoodId(), food);
        }

        @Override
        public Optional<FoodItem> findById(String foodId) {
            return Optional.ofNullable(foods.get(foodId));
        }

        @Override
        public List<FoodItem> findAll() {
            return new ArrayList<>(foods.values());
        }

        @Override
        public boolean existsById(String foodId) {
            return foods.containsKey(foodId);
        }

        @Override
        public void deleteById(String foodId) {
            foods.remove(foodId);
        }
    }

    private static class FakeMealRepository
            implements MealRepository {

        private final List<MealEntry> meals =
                new ArrayList<>();

        @Override
        public void save(MealEntry entry) {
            meals.add(entry);
        }

        @Override
        public List<MealEntry> findAll() {
            return new ArrayList<>(meals);
        }

        @Override
        public List<MealEntry> findByUserId(String userId) {
            return meals.stream()
                    .filter(meal -> meal.getUserId().equals(userId))
                    .toList();
        }

        @Override
        public List<MealEntry> findByDate(LocalDate date) {
            return meals.stream()
                    .filter(meal -> meal.getDate().equals(date))
                    .toList();
        }

        @Override
        public List<MealEntry> findByUserIdAndDate(
                String userId, LocalDate date) {

            return meals.stream()
                    .filter(meal ->
                            meal.getUserId().equals(userId)
                            && meal.getDate().equals(date))
                    .toList();
        }

        @Override
        public boolean existsById(String entryId) {
            return meals.stream()
                    .anyMatch(meal ->
                            meal.getEntryId().equals(entryId));
        }

        @Override
        public void deleteById(String entryId) {
            meals.removeIf(meal ->
                    meal.getEntryId().equals(entryId));
        }
    }
}
