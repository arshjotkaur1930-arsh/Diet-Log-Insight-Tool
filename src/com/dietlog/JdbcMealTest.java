package com.dietlog;

import java.time.LocalDate;
import java.util.List;

import com.dietlog.model.UserProfile;
import com.dietlog.model.FoodItem;
import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;

import com.dietlog.repository.JdbcUserRepository;
import com.dietlog.repository.JdbcFoodRepository;
import com.dietlog.repository.JdbcMealRepository;

public class JdbcMealTest {

    public static void main(String[] args) {

        JdbcUserRepository userRepository =
                new JdbcUserRepository();

        JdbcFoodRepository foodRepository =
                new JdbcFoodRepository();

        JdbcMealRepository mealRepository =
                new JdbcMealRepository();

        String userId = "USR-MEAL-TEST";
        String foodId = "FOOD-MEAL-TEST";
        String mealId = "MEAL-JDBC-TEST";

        try {

            // Remove old test records if present
            mealRepository.deleteById(mealId);

            // Create temporary user
            userRepository.deleteById(userId);

            UserProfile user = new UserProfile(
                    userId, "Meal Test User", 21,
                    2000, 100, 250, 65
            );

            userRepository.save(user);

            // Create temporary food
            foodRepository.deleteById(foodId);

            FoodItem food = new FoodItem(
                    foodId, "Test Apple",
                    52, 0.3, 14, 0.2
            );

            foodRepository.save(food);

            System.out.println("Test user and food created!");

            // Create meal entry
            MealEntry meal = new MealEntry(
                    mealId,
                    userId,
                    foodId,
                    MealType.BREAKFAST,
                    LocalDate.now(),
                    150
            );

            // 1. Save meal
            mealRepository.save(meal);

            System.out.println(
                    "1. Meal inserted: "
                    + mealRepository.existsById(mealId)
            );

            // 2. Find all meals
            List<MealEntry> allMeals =
                    mealRepository.findAll();

            System.out.println(
                    "2. Find all meals: " + allMeals.size()
            );

            // 3. Find by user ID
            System.out.println(
                    "3. Find by user ID: "
                    + mealRepository.findByUserId(userId).size()
            );

            // 4. Find by date
            System.out.println(
                    "4. Find by date: "
                    + mealRepository.findByDate(LocalDate.now()).size()
            );

            // 5. Find by user ID and date
            System.out.println(
                    "5. Find by user and date: "
                    + mealRepository.findByUserIdAndDate(
                            userId, LocalDate.now()).size()
            );

            // 6. Check existence
            System.out.println(
                    "6. Meal exists: "
                    + mealRepository.existsById(mealId)
            );

            // 7. Delete meal
            mealRepository.deleteById(mealId);

            System.out.println(
                    "7. Meal deleted: "
                    + !mealRepository.existsById(mealId)
            );

        } catch (Exception e) {

            System.out.println("JDBC Meal Test Failed!");
            e.printStackTrace();

        } finally {

            // Clean up temporary records
            try {
                mealRepository.deleteById(mealId);
                foodRepository.deleteById(foodId);
                userRepository.deleteById(userId);

                System.out.println(
                        "Temporary test records cleaned successfully."
                );

            } catch (Exception e) {
                System.out.println(
                        "Cleanup failed: " + e.getMessage()
                );
            }
        }
    }
}
