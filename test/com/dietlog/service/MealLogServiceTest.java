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
import com.dietlog.model.NutritionSummary;
import com.dietlog.model.UserProfile;
import com.dietlog.repository.FoodRepository;
import com.dietlog.repository.MealRepository;
import com.dietlog.repository.UserRepository;

class MealLogServiceTest {

    private FakeUserRepository userRepository;
    private FakeFoodRepository foodRepository;
    private FakeMealRepository mealRepository;
    private MealLogService mealService;

    private final String USER_ID = "USR-101";
    private final String FOOD_ID = "FOOD-101";
    private final LocalDate TEST_DATE =
            LocalDate.of(2026, 11, 18);

    @BeforeEach
    void setUp() {

        userRepository = new FakeUserRepository();
        foodRepository = new FakeFoodRepository();
        mealRepository = new FakeMealRepository();

        userRepository.save(new UserProfile(
                USER_ID, "Test User", 20,
                2000, 100, 250, 70
        ));

        foodRepository.save(new FoodItem(
                FOOD_ID, "Apple",
                100, 10, 20, 5
        ));

        mealService = new MealLogService(
                userRepository,
                foodRepository,
                mealRepository
        );
    }

    @Test
    void shouldLogMealSuccessfully() {

        MealEntry entry = mealService.logMeal(
                USER_ID, FOOD_ID,
                MealType.BREAKFAST,
                TEST_DATE, 150
        );

        assertNotNull(entry);
        assertTrue(entry.getEntryId().startsWith("MEAL-"));
        assertEquals(USER_ID, entry.getUserId());
        assertEquals(FOOD_ID, entry.getFoodId());
        assertEquals(150, entry.getQuantityInGrams());
        assertTrue(mealRepository.existsById(entry.getEntryId()));
    }

    @Test
    void shouldRejectEmptyUserId() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.logMeal(
                        " ", FOOD_ID,
                        MealType.LUNCH, TEST_DATE, 100
                )
        );
    }

    @Test
    void shouldRejectNonExistingUser() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.logMeal(
                        "USR-999", FOOD_ID,
                        MealType.LUNCH, TEST_DATE, 100
                )
        );
    }

    @Test
    void shouldRejectNonExistingFood() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.logMeal(
                        USER_ID, "FOOD-999",
                        MealType.LUNCH, TEST_DATE, 100
                )
        );
    }

    @Test
    void shouldRejectNullMealType() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.logMeal(
                        USER_ID, FOOD_ID,
                        null, TEST_DATE, 100
                )
        );
    }

    @Test
    void shouldRejectNullMealDate() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.logMeal(
                        USER_ID, FOOD_ID,
                        MealType.DINNER, null, 100
                )
        );
    }

    @Test
    void shouldRejectInvalidQuantity() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.logMeal(
                        USER_ID, FOOD_ID,
                        MealType.DINNER, TEST_DATE, 0
                )
        );
    }

    @Test
    void shouldCalculateEntryNutritionCorrectly() {

        MealEntry entry = new MealEntry(
                "MEAL-101",
                USER_ID,
                FOOD_ID,
                MealType.BREAKFAST,
                TEST_DATE,
                200
        );

        NutritionSummary summary =
                mealService.calculateEntryNutrition(entry);

        assertEquals(200, summary.getTotalCalories(), 0.001);
        assertEquals(20, summary.getTotalProtein(), 0.001);
        assertEquals(40, summary.getTotalCarbohydrates(), 0.001);
        assertEquals(10, summary.getTotalFat(), 0.001);
    }

    @Test
    void shouldRejectNullMealEntryForNutritionCalculation() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.calculateEntryNutrition(null)
        );
    }

    @Test
    void shouldCalculateDailyNutritionCorrectly() {

        mealRepository.save(new MealEntry(
                "MEAL-101", USER_ID, FOOD_ID,
                MealType.BREAKFAST, TEST_DATE, 100
        ));

        mealRepository.save(new MealEntry(
                "MEAL-102", USER_ID, FOOD_ID,
                MealType.LUNCH, TEST_DATE, 200
        ));

        NutritionSummary summary =
                mealService.calculateDailyNutrition(
                        USER_ID, TEST_DATE
                );

        assertEquals(300, summary.getTotalCalories(), 0.001);
        assertEquals(30, summary.getTotalProtein(), 0.001);
        assertEquals(60, summary.getTotalCarbohydrates(), 0.001);
        assertEquals(15, summary.getTotalFat(), 0.001);
    }

    @Test
    void shouldRetrieveMealHistory() {

        mealRepository.save(new MealEntry(
                "MEAL-101", USER_ID, FOOD_ID,
                MealType.BREAKFAST, TEST_DATE, 100
        ));

        List<MealEntry> history =
                mealService.getMealHistory(USER_ID);

        assertEquals(1, history.size());
        assertEquals(USER_ID, history.get(0).getUserId());
    }

    @Test
    void shouldRetrieveDailyMeals() {

        mealRepository.save(new MealEntry(
                "MEAL-101", USER_ID, FOOD_ID,
                MealType.BREAKFAST, TEST_DATE, 100
        ));

        List<MealEntry> meals =
                mealService.getDailyMeals(USER_ID, TEST_DATE);

        assertEquals(1, meals.size());
        assertEquals(TEST_DATE, meals.get(0).getDate());
    }

    @Test
    void shouldDeleteMealSuccessfully() {

        mealRepository.save(new MealEntry(
                "MEAL-101", USER_ID, FOOD_ID,
                MealType.BREAKFAST, TEST_DATE, 100
        ));

        assertDoesNotThrow(
                () -> mealService.deleteMeal("MEAL-101")
        );

        assertFalse(mealRepository.existsById("MEAL-101"));
    }

    @Test
    void shouldRejectDeletingNonExistingMeal() {

        assertThrows(
                IllegalArgumentException.class,
                () -> mealService.deleteMeal("MEAL-999")
        );
    }

    // Fake User Repository

    private static class FakeUserRepository
            implements UserRepository {

        private final Map<String, UserProfile> users =
                new HashMap<>();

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

    // Fake Food Repository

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

    // Fake Meal Repository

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
                    .filter(meal ->
                            meal.getUserId().equals(userId))
                    .toList();
        }

        @Override
        public List<MealEntry> findByDate(LocalDate date) {
            return meals.stream()
                    .filter(meal ->
                            meal.getDate().equals(date))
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
