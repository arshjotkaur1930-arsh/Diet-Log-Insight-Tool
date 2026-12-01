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

class ReportServiceTest {

    private FakeUserRepository userRepository;
    private FakeFoodRepository foodRepository;
    private FakeMealRepository mealRepository;

    private MealLogService mealLogService;
    private ReportService reportService;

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
                USER_ID,
                "Test User",
                20,
                2000,
                100,
                250,
                70
        ));

        foodRepository.save(new FoodItem(
                FOOD_ID,
                "Apple",
                100,
                10,
                20,
                5
        ));

        mealLogService = new MealLogService(
                userRepository,
                foodRepository,
                mealRepository
        );

        reportService = new ReportService(
                userRepository,
                mealLogService
        );
    }

    @Test
    void shouldGenerateDailyReportSuccessfully() {

        mealRepository.save(new MealEntry(
                "MEAL-101",
                USER_ID,
                FOOD_ID,
                MealType.BREAKFAST,
                TEST_DATE,
                100
        ));

        String report = reportService.generateDailyReport(
                USER_ID, TEST_DATE
        );

        assertNotNull(report);
        assertTrue(report.contains("DAILY NUTRITION REPORT"));
        assertTrue(report.contains("Test User"));
        assertTrue(report.contains("18-11-2026"));
        assertTrue(report.contains("Calories"));
        assertTrue(report.contains("Protein"));
        assertTrue(report.contains("Carbohydrates"));
        assertTrue(report.contains("Fat"));
    }

    @Test
    void shouldIncludeCorrectNutritionValuesInDailyReport() {

        mealRepository.save(new MealEntry(
                "MEAL-101",
                USER_ID,
                FOOD_ID,
                MealType.LUNCH,
                TEST_DATE,
                200
        ));

        String report = reportService.generateDailyReport(
                USER_ID, TEST_DATE
        );

        assertTrue(report.contains("200.00 / 2000.00 kcal"));
        assertTrue(report.contains("20.00 / 100.00 g"));
        assertTrue(report.contains("40.00 / 250.00 g"));
        assertTrue(report.contains("10.00 / 70.00 g"));
    }

    @Test
    void shouldRejectEmptyUserIdForDailyReport() {

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.generateDailyReport(
                        " ", TEST_DATE
                )
        );
    }

    @Test
    void shouldRejectNonExistingUserForDailyReport() {

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.generateDailyReport(
                        "USR-999", TEST_DATE
                )
        );
    }

    @Test
    void shouldRejectNullDateForDailyReport() {

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.generateDailyReport(
                        USER_ID, null
                )
        );
    }

    @Test
    void shouldGenerateSevenDayWeeklyReport() {

        Map<LocalDate, NutritionSummary> report =
                reportService.generateWeeklyReport(
                        USER_ID, TEST_DATE
                );

        assertNotNull(report);
        assertEquals(7, report.size());

        assertTrue(report.containsKey(
                TEST_DATE.minusDays(6)
        ));

        assertTrue(report.containsKey(TEST_DATE));
    }

    @Test
    void shouldGenerateWeeklyReportInDateOrder() {

        Map<LocalDate, NutritionSummary> report =
                reportService.generateWeeklyReport(
                        USER_ID, TEST_DATE
                );

        List<LocalDate> dates =
                new ArrayList<>(report.keySet());

        assertEquals(TEST_DATE.minusDays(6), dates.get(0));
        assertEquals(TEST_DATE, dates.get(6));
    }

    @Test
    void shouldRejectNullDateForWeeklyReport() {

        assertThrows(
                IllegalArgumentException.class,
                () -> reportService.generateWeeklyReport(
                        USER_ID, null
                )
        );
    }

    @Test
    void shouldFormatWeeklyReportSuccessfully() {

        String report = reportService.formatWeeklyReport(
                USER_ID, TEST_DATE
        );

        assertNotNull(report);
        assertTrue(report.contains("WEEKLY NUTRITION REPORT"));
        assertTrue(report.contains("Test User"));
        assertTrue(report.contains("12-11-2026"));
        assertTrue(report.contains("18-11-2026"));
        assertTrue(report.contains("Calories"));
        assertTrue(report.contains("Protein"));
        assertTrue(report.contains("Carbs"));
        assertTrue(report.contains("Fat"));
    }

    @Test
    void shouldIncludeCorrectWeeklyNutritionValues() {

        mealRepository.save(new MealEntry(
                "MEAL-101",
                USER_ID,
                FOOD_ID,
                MealType.DINNER,
                TEST_DATE,
                100
        ));

        String report = reportService.formatWeeklyReport(
                USER_ID, TEST_DATE
        );

        assertTrue(report.contains("18-11-2026"));
        assertTrue(report.contains("100.00"));
        assertTrue(report.contains("10.00"));
        assertTrue(report.contains("20.00"));
        assertTrue(report.contains("5.00"));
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
