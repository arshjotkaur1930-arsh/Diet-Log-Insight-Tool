package com.dietlog;

import java.util.Optional;

import com.dietlog.model.FoodItem;
import com.dietlog.repository.JdbcFoodRepository;

public class JdbcFoodTest {

    public static void main(String[] args) {

        JdbcFoodRepository repository = new JdbcFoodRepository();

        String testId = "FOOD-JDBC-TEST";

        try {

            // Remove an old test record if present
            repository.deleteById(testId);

            // Create a test food item
            FoodItem food = new FoodItem(
                    testId,
                    "Test Apple",
                    52,
                    0.3,
                    14,
                    0.2
            );

            // Insert food into MySQL
            repository.save(food);

            System.out.println("1. Food inserted successfully!");

            // Retrieve food by ID
            Optional<FoodItem> result =
                    repository.findById(testId);

            if (result.isPresent()) {
                System.out.println("2. Food retrieved successfully!");
                System.out.println(result.get());
            }

            // Check food existence
            System.out.println(
                    "3. Food exists: " + repository.existsById(testId)
            );

            // Display total food records
            System.out.println(
                    "4. Total foods: " + repository.findAll().size()
            );

            // Delete test food
            repository.deleteById(testId);

            System.out.println(
                    "5. Food deleted: " + !repository.existsById(testId)
            );

        } catch (Exception e) {
            System.out.println("JDBC Food Test Failed!");
            e.printStackTrace();
        }
    }
}
