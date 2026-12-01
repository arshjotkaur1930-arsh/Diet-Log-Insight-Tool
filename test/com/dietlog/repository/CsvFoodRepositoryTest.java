package com.dietlog.repository;

import static org.junit.jupiter.api.Assertions.*;

import java.io.IOException;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.List;
import java.util.Optional;

import org.junit.jupiter.api.BeforeEach;
import org.junit.jupiter.api.Test;
import org.junit.jupiter.api.io.TempDir;

import com.dietlog.model.FoodItem;

class CsvFoodRepositoryTest {

    @TempDir
    Path tempDir;

    private CsvFoodRepository repository;
    private Path filePath;

    @BeforeEach
    void setUp() {
        filePath = tempDir.resolve("foods.csv");
        repository = new CsvFoodRepository(filePath);
    }

    @Test
    void shouldCreateCsvFileWithHeader() throws IOException {

        assertTrue(Files.exists(filePath));

        String content = Files.readString(filePath);

        assertTrue(content.contains(
                "foodId,name,calories,protein,carbohydrates,fat"
        ));
    }

    @Test
    void shouldSaveAndRetrieveFood() {

        FoodItem food = new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        );

        repository.save(food);

        Optional<FoodItem> result =
                repository.findById("FOOD-101");

        assertTrue(result.isPresent());
        assertEquals("Apple", result.get().getName());
        assertEquals(52, result.get().getCaloriesPer100g(), 0.001);
    }

    @Test
    void shouldRejectNullFood() {

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(null)
        );
    }

    @Test
    void shouldRejectDuplicateFoodId() {

        FoodItem food = new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        );

        repository.save(food);

        assertThrows(
                IllegalArgumentException.class,
                () -> repository.save(food)
        );
    }

    @Test
    void shouldReturnAllSavedFoods() {

        repository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        repository.save(new FoodItem(
                "FOOD-102", "Banana", 89, 1.1, 22.8, 0.3
        ));

        List<FoodItem> foods = repository.findAll();

        assertEquals(2, foods.size());
    }

    @Test
    void shouldCheckWhetherFoodExists() {

        repository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        assertTrue(repository.existsById("FOOD-101"));
        assertFalse(repository.existsById("FOOD-999"));
    }

    @Test
    void shouldDeleteFoodSuccessfully() {

        repository.save(new FoodItem(
                "FOOD-101", "Apple", 52, 0.3, 14, 0.2
        ));

        repository.deleteById("FOOD-101");

        assertFalse(repository.existsById("FOOD-101"));
        assertTrue(repository.findAll().isEmpty());
    }

    @Test
    void shouldPreserveCommasAndQuotesInFoodName() {

        String foodName = "Apple, \"Fresh\"";

        repository.save(new FoodItem(
                "FOOD-101", foodName, 52, 0.3, 14, 0.2
        ));

        FoodItem result =
                repository.findById("FOOD-101").orElseThrow();

        assertEquals(foodName, result.getName());
    }

    @Test
    void shouldRejectMalformedCsvRecord() throws IOException {

        Files.writeString(
                filePath,
                "foodId,name,calories,protein,carbohydrates,fat\n"
                        + "FOOD-101,\"Apple,52,0.3,14,0.2\n",
                StandardCharsets.UTF_8
        );

        assertThrows(
                IllegalStateException.class,
                () -> repository.findAll()
        );
    }
}
