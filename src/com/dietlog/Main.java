package com.dietlog;

import java.time.LocalDate;
import java.util.List;
import java.util.Map;
import java.util.Scanner;

import com.dietlog.model.FoodItem;
import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;
import com.dietlog.model.NutritionSummary;
import com.dietlog.model.UserProfile;

import com.dietlog.repository.JdbcUserRepository;
import com.dietlog.repository.JdbcFoodRepository;
import com.dietlog.repository.JdbcMealRepository;

import com.dietlog.service.ProfileService;
import com.dietlog.service.FoodCatalogService;
import com.dietlog.service.MealLogService;
import com.dietlog.service.ReportService;

import com.dietlog.util.InputValidator;

/**
 * Main entry point of the Diet Log Insight Tool.
 *
 * Initializes application dependencies and manages
 * console-based user interaction.
 */
public class Main {

    private final Scanner scanner;

    private final ProfileService profileService;
    private final FoodCatalogService foodService;
    private final MealLogService mealService;
    private final ReportService reportService;

    public Main() {

        scanner = new Scanner(System.in);

        // Initialize JDBC repositories
        JdbcUserRepository userRepository =
                new JdbcUserRepository();

        JdbcFoodRepository foodRepository =
                new JdbcFoodRepository();

        JdbcMealRepository mealRepository =
                new JdbcMealRepository();

        // Initialize services
        profileService = new ProfileService(
                userRepository,
                mealRepository
        );

        foodService = new FoodCatalogService(
                foodRepository,
                mealRepository
        );

        mealService = new MealLogService(
                userRepository,
                foodRepository,
                mealRepository
        );

        reportService = new ReportService(
                userRepository,
                mealService
        );
    }
    public static void main(String[] args) {

        Main application = new Main();

        application.start();
    }

    /**
     * Starts the main application menu.
     */
    private void start() {

        boolean running = true;

        System.out.println(
                "\n========================================"
        );

        System.out.println(
                "       DIET LOG INSIGHT TOOL"
        );

        System.out.println(
                "========================================"
        );

        while (running) {

            displayMenu();

            String choice = scanner.nextLine().trim();

            try {

                switch (choice) {

                    case "1":
                        createUserProfile();
                        break;

                    case "2":
                        viewUserProfiles();
                        break;

                    case "3":
                        addFoodItem();
                        break;

                    case "4":
                        viewFoodCatalogue();
                        break;

                    case "5":
                        logMeal();
                        break;

                    case "6":
                        viewMealHistory();
                        break;

                    case "7":
                        generateDailyReport();
                        break;

                    case "8":
                        generateWeeklyReport();
                        break;

                    case "9":
                        running = false;
                        System.out.println(
                                "\nThank you for using Diet Log Insight Tool!"
                        );
                        break;

                    default:
                        System.out.println(
                                "\nInvalid choice. Please select 1-9."
                        );
                }

            } catch (IllegalArgumentException exception) {

                System.out.println(
                        "\nInput Error: " + exception.getMessage()
                );

            } catch (IllegalStateException exception) {

                System.out.println(
                        "\nApplication Error: " + exception.getMessage()
                );

            } catch (Exception exception) {

                System.out.println(
                        "\nUnexpected Error: " + exception.getMessage()
                );
            }
        }

        scanner.close();
    }

    private void displayMenu() {

        System.out.println("\n--------------- MAIN MENU ---------------");

        System.out.println("1. Create User Profile");
        System.out.println("2. View User Profiles");
        System.out.println("3. Add Food Item");
        System.out.println("4. View Food Catalogue");
        System.out.println("5. Log Meal");
        System.out.println("6. View Meal History");
        System.out.println("7. Generate Daily Report");
        System.out.println("8. Generate Weekly Report");
        System.out.println("9. Exit");

        System.out.println("-----------------------------------------");

        System.out.print("Enter your choice: ");
    }

    /**
     * Creates a new user profile.
     */
    private void createUserProfile() {

        System.out.println("\n--- CREATE USER PROFILE ---");

        System.out.print("Enter name: ");

        String name = InputValidator.validateText(
                scanner.nextLine(),
                "Name"
        );

        System.out.print("Enter age: ");

        int age = InputValidator.parseInteger(
                scanner.nextLine(), 1, 120, "Age"
        );

        System.out.print("Daily calorie target: ");

        double calories = InputValidator.parsePositiveDouble(
                scanner.nextLine(), "Calories"
        );

        System.out.print("Daily protein target (g): ");

        double protein = InputValidator.parsePositiveDouble(
                scanner.nextLine(), "Protein"
        );

        System.out.print("Daily carbohydrate target (g): ");

        double carbohydrates = InputValidator.parsePositiveDouble(
                scanner.nextLine(), "Carbohydrates"
        );

        System.out.print("Daily fat target (g): ");

        double fat = InputValidator.parsePositiveDouble(
                scanner.nextLine(), "Fat"
        );

        UserProfile user = profileService.createProfile(
                name,
                age,
                calories,
                protein,
                carbohydrates,
                fat
        );

        System.out.println("\nProfile created successfully!");
        System.out.println(user);
    }

    /**
     * Displays all registered users.
     */
    private void viewUserProfiles() {

        List<UserProfile> users =
                profileService.getAllProfiles();

        System.out.println("\n--- USER PROFILES ---");

        if (users.isEmpty()) {
            System.out.println("No user profiles found.");
            return;
        }

        users.forEach(System.out::println);
    }

    /**
     * Adds a food item to the catalogue.
     */
    private void addFoodItem() {

        System.out.println("\n--- ADD FOOD ITEM ---");

        System.out.print("Food name: ");

        String name = InputValidator.validateText(
                scanner.nextLine(),
                "Food name"
        );

        System.out.println("Enter nutritional values per 100 grams.");

        System.out.print("Calories: ");

        double calories = InputValidator.parseNonNegativeDouble(
                scanner.nextLine(), "Calories"
        );

        System.out.print("Protein (g): ");

        double protein = InputValidator.parseNonNegativeDouble(
                scanner.nextLine(), "Protein"
        );

        System.out.print("Carbohydrates (g): ");

        double carbohydrates = InputValidator.parseNonNegativeDouble(
                scanner.nextLine(), "Carbohydrates"
        );

        System.out.print("Fat (g): ");

        double fat = InputValidator.parseNonNegativeDouble(
                scanner.nextLine(), "Fat"
        );

        FoodItem food = foodService.addFood(
                name,
                calories,
                protein,
                carbohydrates,
                fat
        );

        System.out.println("\nFood added successfully!");
        System.out.println(food);
    }

    /**
     * Displays the complete food catalogue.
     */
    private void viewFoodCatalogue() {

        List<FoodItem> foods = foodService.getAllFoods();

        System.out.println("\n--- FOOD CATALOGUE ---");

        if (foods.isEmpty()) {
            System.out.println("No food items available.");
            return;
        }

        foods.forEach(System.out::println);
    }

    /**
     * Records a meal for a registered user.
     */
    private void logMeal() {

        System.out.println("\n--- LOG MEAL ---");

        System.out.print("Enter User ID: ");
        String userId = scanner.nextLine().trim();

        System.out.print("Enter Food ID: ");
        String foodId = scanner.nextLine().trim();

        System.out.println(
                "Meal types: BREAKFAST, LUNCH, DINNER, SNACKS"
        );

        System.out.print("Enter meal type: ");

        MealType mealType;

        try {
            mealType = MealType.valueOf(
                    scanner.nextLine().trim().toUpperCase()
            );
        } catch (IllegalArgumentException exception) {
            throw new IllegalArgumentException(
                    "Invalid meal type. Choose BREAKFAST, LUNCH, DINNER or SNACKS."
            );
        }

        System.out.print("Enter date (yyyy-MM-dd): ");

        LocalDate date = InputValidator.parseDate(
                scanner.nextLine()
        );

        System.out.print("Enter quantity in grams: ");

        double quantity = InputValidator.parsePositiveDouble(
                scanner.nextLine(),
                "Quantity"
        );

        MealEntry entry = mealService.logMeal(
                userId,
                foodId,
                mealType,
                date,
                quantity
        );

        NutritionSummary nutrition =
                mealService.calculateEntryNutrition(entry);

        System.out.println("\nMeal recorded successfully!");
        System.out.println(entry);

        System.out.println("\nNutritional values:");

        System.out.println(nutrition);
    }

    /**
     * Displays the complete meal history of a user.
     */
    private void viewMealHistory() {

        System.out.println("\n--- MEAL HISTORY ---");

        System.out.print("Enter User ID: ");

        String userId = scanner.nextLine().trim();

        List<MealEntry> entries =
                mealService.getMealHistory(userId);

        if (entries.isEmpty()) {
            System.out.println("No meal records found.");
            return;
        }

        entries.forEach(System.out::println);
    }

    /**
     * Generates a daily nutritional report.
     */
    private void generateDailyReport() {

        System.out.println("\n--- DAILY NUTRITION REPORT ---");

        System.out.print("Enter User ID: ");

        String userId = scanner.nextLine().trim();

        System.out.print("Enter date (yyyy-MM-dd): ");

        LocalDate date = InputValidator.parseDate(
                scanner.nextLine()
        );

        System.out.println(
                reportService.generateDailyReport(userId, date)
        );
    }

    /**
     * Generates a seven-day nutritional report.
     */
    private void generateWeeklyReport() {

        System.out.println("\n--- WEEKLY NUTRITION REPORT ---");

        System.out.print("Enter User ID: ");

        String userId = scanner.nextLine().trim();

        System.out.print("Enter ending date (yyyy-MM-dd): ");

        LocalDate date = InputValidator.parseDate(
                scanner.nextLine()
        );

        Map<LocalDate, NutritionSummary> report =
                reportService.generateWeeklyReport(userId, date);

        System.out.println(
                reportService.formatWeeklyReport(userId, date)
        );
    }
}