package com.dietlog.service;

import java.time.LocalDate;
import java.time.format.DateTimeFormatter;
import java.util.LinkedHashMap;
import java.util.Locale;
import java.util.Map;

import com.dietlog.model.NutritionSummary;
import com.dietlog.model.UserProfile;
import com.dietlog.repository.UserRepository;

/**
 * Generates daily and weekly nutritional reports.
 *
 * Compares actual nutritional consumption against
 * the user's configured daily targets.
 */
public class ReportService {

    private static final DateTimeFormatter DATE_FORMAT =
            DateTimeFormatter.ofPattern("dd-MM-yyyy");

    private final UserRepository userRepository;
    private final MealLogService mealLogService;

    public ReportService(
            UserRepository userRepository,
            MealLogService mealLogService) {

        if (userRepository == null || mealLogService == null) {
            throw new IllegalArgumentException(
                    "Service dependencies cannot be null."
            );
        }

        this.userRepository = userRepository;
        this.mealLogService = mealLogService;
    }

    /**
     * Generates a daily nutritional report for a user.
     */
    public String generateDailyReport(
            String userId,
            LocalDate date) {

        UserProfile user = getUser(userId);
        validateDate(date);

        NutritionSummary summary =
                mealLogService.calculateDailyNutrition(userId, date);

        StringBuilder report = new StringBuilder();

        report.append("\n========================================\n");
        report.append("          DAILY NUTRITION REPORT\n");
        report.append("========================================\n");

        report.append("User: ").append(user.getName()).append("\n");
        report.append("Date: ")
                .append(date.format(DATE_FORMAT))
                .append("\n\n");

        report.append("NUTRITION SUMMARY\n");
        report.append("----------------------------------------\n");

        appendNutrient(
                report,
                "Calories",
                summary.getTotalCalories(),
                user.getDailyCalorieTarget(),
                "kcal"
        );

        appendNutrient(
                report,
                "Protein",
                summary.getTotalProtein(),
                user.getProteinTarget(),
                "g"
        );

        appendNutrient(
                report,
                "Carbohydrates",
                summary.getTotalCarbohydrates(),
                user.getCarbohydrateTarget(),
                "g"
        );

        appendNutrient(
                report,
                "Fat",
                summary.getTotalFat(),
                user.getFatTarget(),
                "g"
        );

        report.append("\nTARGET PROGRESS\n");
        report.append("----------------------------------------\n");

        appendProgress(
                report,
                "Calories",
                summary.getTotalCalories(),
                user.getDailyCalorieTarget()
        );

        appendProgress(
                report,
                "Protein",
                summary.getTotalProtein(),
                user.getProteinTarget()
        );

        appendProgress(
                report,
                "Carbohydrates",
                summary.getTotalCarbohydrates(),
                user.getCarbohydrateTarget()
        );

        appendProgress(
                report,
                "Fat",
                summary.getTotalFat(),
                user.getFatTarget()
        );

        report.append("========================================\n");

        return report.toString();
    }

    /**
     * Generates a seven-day nutritional summary.
     *
     * The selected date is treated as the final day.
     */
    public Map<LocalDate, NutritionSummary> generateWeeklyReport(
            String userId,
            LocalDate endDate) {

        getUser(userId);
        validateDate(endDate);

        Map<LocalDate, NutritionSummary> weeklyReport =
                new LinkedHashMap<>();

        for (int day = 6; day >= 0; day--) {

            LocalDate date = endDate.minusDays(day);

            NutritionSummary summary =
                    mealLogService.calculateDailyNutrition(
                            userId,
                            date
                    );

            weeklyReport.put(date, summary);
        }

        return weeklyReport;
    }

    /**
     * Displays a formatted weekly nutritional report.
     */
    public String formatWeeklyReport(
            String userId,
            LocalDate endDate) {

        UserProfile user = getUser(userId);

        Map<LocalDate, NutritionSummary> weeklyData =
                generateWeeklyReport(userId, endDate);

        StringBuilder report = new StringBuilder();

        report.append("\n========================================\n");
        report.append("          WEEKLY NUTRITION REPORT\n");
        report.append("========================================\n");

        report.append("User: ").append(user.getName()).append("\n");

        report.append("Period: ")
                .append(endDate.minusDays(6).format(DATE_FORMAT))
                .append(" to ")
                .append(endDate.format(DATE_FORMAT))
                .append("\n\n");

        report.append(String.format(
                Locale.US,
                "%-13s %10s %10s %10s %10s%n",
                "Date",
                "Calories",
                "Protein",
                "Carbs",
                "Fat"
        ));

        report.append("----------------------------------------\n");

        for (Map.Entry<LocalDate, NutritionSummary> entry
                : weeklyData.entrySet()) {

            NutritionSummary summary = entry.getValue();

            report.append(String.format(
                    Locale.US,
                    "%-13s %10.2f %10.2f %10.2f %10.2f%n",
                    entry.getKey().format(DATE_FORMAT),
                    summary.getTotalCalories(),
                    summary.getTotalProtein(),
                    summary.getTotalCarbohydrates(),
                    summary.getTotalFat()
            ));
        }

        report.append("========================================\n");

        return report.toString();
    }

    private UserProfile getUser(String userId) {

        if (userId == null || userId.isBlank()) {
            throw new IllegalArgumentException(
                    "User ID cannot be empty."
            );
        }

        return userRepository.findById(userId)
                .orElseThrow(() ->
                        new IllegalArgumentException(
                                "User profile not found."
                        ));
    }

    private void validateDate(LocalDate date) {

        if (date == null) {
            throw new IllegalArgumentException(
                    "Report date cannot be null."
            );
        }
    }

    private void appendNutrient(
            StringBuilder report,
            String nutrient,
            double consumed,
            double target,
            String unit) {

        report.append(String.format(
                Locale.US,
                "%-15s: %.2f / %.2f %s%n",
                nutrient,
                consumed,
                target,
                unit
        ));
    }

    private void appendProgress(
            StringBuilder report,
            String nutrient,
            double consumed,
            double target) {

        double percentage = (consumed / target) * 100.0;

        report.append(String.format(
                Locale.US,
                "%-15s: %.2f%%%n",
                nutrient,
                percentage
        ));
    }
}