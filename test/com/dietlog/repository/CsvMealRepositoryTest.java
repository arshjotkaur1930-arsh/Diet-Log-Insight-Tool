package com.dietlog.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.time.LocalDate;
import java.util.List;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;

class CsvMealRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvMealRepository repository;
    private Path filePath;

    private final LocalDate TEST_DATE =
            LocalDate.of(2026, 11, 18);

    @BeforeEach
    void setUp() {
        filePath = tempDir.resolve("meals.csv");
        repository = new CsvMealRepository(filePath);
    }

    @Test
    void shouldCreateCsvFileWithHeader() throws IOException {

        assertTrue(Files.exists(filePath));

        String content = Files.readString(filePath);

        assertTrue(content.contains(
                "entryId,userId,foodId,mealType,date,quantityInGrams"
        ));
    }

    @Test
    void shouldSaveAndRetrieveMeal() {

        MealEntry meal = createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        );

        repository.save(meal);

        List<MealEntry> meals = repository.findAll();

        assertEquals(1, meals.size());
        assertEquals("MEAL-101", meals.get(0).getEntryId());
        assertEquals("USR-101", meals.get(0).getUserId());
        assertEquals("FOOD-101", meals.get(0).getFoodId());
        assertEquals(TEST_DATE, meals.get(0).getDate());
        assertEquals(100, meals.get(0).getQuantityInGrams());
    }

    @Test
    void shouldRejectNullMealEntry() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void shouldRejectDuplicateMealId() {

        MealEntry meal = createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        );

        repository.save(meal);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(meal)
        );
    }

    @Test
    void shouldFindMealsByUserId() {

        repository.save(createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        ));

        repository.save(createMeal(
                "MEAL-102", "USR-102", "FOOD-102"
        ));

        List<MealEntry> result =
                repository.findByUserId("USR-101");

        assertEquals(1, result.size());
        assertEquals("USR-101", result.get(0).getUserId());
    }

    @Test
    void shouldFindMealsByDate() {

        repository.save(createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        ));

        List<MealEntry> result =
                repository.findByDate(TEST_DATE);

        assertEquals(1, result.size());
        assertEquals(TEST_DATE, result.get(0).getDate());
    }

    @Test
    void shouldFindMealsByUserIdAndDate() {

        repository.save(createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        ));

        repository.save(createMeal(
                "MEAL-102", "USR-102", "FOOD-102"
        ));

        List<MealEntry> result =
                repository.findByUserIdAndDate(
                        "USR-101", TEST_DATE
                );

        assertEquals(1, result.size());
        assertEquals("MEAL-101", result.get(0).getEntryId());
    }

    @Test
    void shouldCheckWhetherMealExists() {

        repository.save(createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        ));

        assertTrue(repository.existsById("MEAL-101"));
        assertFalse(repository.existsById("MEAL-999"));
    }

    @Test
    void shouldDeleteMealSuccessfully() {

        repository.save(createMeal(
                "MEAL-101", "USR-101", "FOOD-101"
        ));

        repository.deleteById("MEAL-101");

        assertFalse(repository.existsById("MEAL-101"));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldRejectMalformedCsvRecord() throws IOException {

        Files.writeString(
                filePath,
                "entryId,userId,foodId,mealType,date,quantityInGrams\n"
                        + "MEAL-101,USR-101,FOOD-101,INVALID_MEAL,"
                        + "2026-11-18,100\n",
                StandardCharsets.UTF_8
        );

        assertThrows(
                IllegalStateException.class,
                () -> repository.findAll()
        );
    }

    private MealEntry createMeal(
            String entryId,
            String userId,
            String foodId) {

        return new MealEntry(
                entryId,
                userId,
                foodId,
                MealType.BREAKFAST,
                TEST_DATE,
                100
        );
    }
}
