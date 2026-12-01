package com.dietlog.model;

/**
 * Represents the total nutritional consumption
 * of a user for a particular day.
 *
 * Stores aggregated nutritional values.
 */
public class NutritionSummary {

    private double totalCalories;
    private double totalProtein;
    private double totalCarbohydrates;
    private double totalFat;

    public NutritionSummary() {
        this.totalCalories = 0.0;
        this.totalProtein = 0.0;
        this.totalCarbohydrates = 0.0;
        this.totalFat = 0.0;
    }

    public NutritionSummary(double totalCalories,
                            double totalProtein,
                            double totalCarbohydrates,
                            double totalFat) {

        setTotalCalories(totalCalories);
        setTotalProtein(totalProtein);
        setTotalCarbohydrates(totalCarbohydrates);
        setTotalFat(totalFat);
    }

    public double getTotalCalories() {
        return totalCalories;
    }

    public double getTotalProtein() {
        return totalProtein;
    }

    public double getTotalCarbohydrates() {
        return totalCarbohydrates;
    }

    public double getTotalFat() {
        return totalFat;
    }

    public void setTotalCalories(double calories) {
        validateValue(calories, "Calories");
        this.totalCalories = calories;
    }

    public void setTotalProtein(double protein) {
        validateValue(protein, "Protein");
        this.totalProtein = protein;
    }

    public void setTotalCarbohydrates(double carbohydrates) {
        validateValue(carbohydrates, "Carbohydrates");
        this.totalCarbohydrates = carbohydrates;
    }

    public void setTotalFat(double fat) {
        validateValue(fat, "Fat");
        this.totalFat = fat;
    }

    /**
     * Adds nutritional values to the existing summary.
     */
    public void addNutrition(double calories,
                             double protein,
                             double carbohydrates,
                             double fat) {

        validateValue(calories, "Calories");
        validateValue(protein, "Protein");
        validateValue(carbohydrates, "Carbohydrates");
        validateValue(fat, "Fat");

        this.totalCalories += calories;
        this.totalProtein += protein;
        this.totalCarbohydrates += carbohydrates;
        this.totalFat += fat;
    }

    private static void validateValue(double value, String field) {

        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                    field + " must be a non-negative finite number."
            );
        }
    }

    @Override
    public String toString() {

        return String.format(
                "Nutrition Summary:%n" +
                "Calories: %.2f kcal%n" +
                "Protein: %.2f g%n" +
                "Carbohydrates: %.2f g%n" +
                "Fat: %.2f g",
                totalCalories,
                totalProtein,
                totalCarbohydrates,
                totalFat
        );
    }
}