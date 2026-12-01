
package com.dietlog.model;

import java.util.Objects;

/**
 * Represents a food item in the food catalogue.
 * Nutritional values are maintained per 100 grams.
 *
 * FoodItem is immutable to protect catalogue data
 * from accidental modification.
 */
public class FoodItem {

    private final String foodId;
    private final String name;
    private final double caloriesPer100g;
    private final double proteinPer100g;
    private final double carbohydratesPer100g;
    private final double fatPer100g;

    public FoodItem(String foodId, String name,
                    double caloriesPer100g,
                    double proteinPer100g,
                    double carbohydratesPer100g,
                    double fatPer100g) {

        this.foodId = validateText(foodId, "Food ID");
        this.name = validateText(name, "Food name");

        validateNutrition(caloriesPer100g, "Calories");
        validateNutrition(proteinPer100g, "Protein");
        validateNutrition(carbohydratesPer100g, "Carbohydrates");
        validateNutrition(fatPer100g, "Fat");

        this.caloriesPer100g = caloriesPer100g;
        this.proteinPer100g = proteinPer100g;
        this.carbohydratesPer100g = carbohydratesPer100g;
        this.fatPer100g = fatPer100g;
    }

    private static String validateText(String value, String field) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                field + " cannot be empty."
            );
        }

        return value.trim();
    }

    private static void validateNutrition(double value, String field) {

        if (!Double.isFinite(value) || value < 0) {
            throw new IllegalArgumentException(
                field + " must be a non-negative finite number."
            );
        }
    }

    public String getFoodId() {
        return foodId;
    }

    public String getName() {
        return name;
    }

    public double getCaloriesPer100g() {
        return caloriesPer100g;
    }

    public double getProteinPer100g() {
        return proteinPer100g;
    }

    public double getCarbohydratesPer100g() {
        return carbohydratesPer100g;
    }

    public double getFatPer100g() {
        return fatPer100g;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof FoodItem other)) {
            return false;
        }

        return foodId.equals(other.foodId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(foodId);
    }

    @Override
    public String toString() {

        return "FoodItem{" +
                "foodId='" + foodId + '\'' +
                ", name='" + name + '\'' +
                ", calories=" + caloriesPer100g +
                ", protein=" + proteinPer100g +
                ", carbohydrates=" + carbohydratesPer100g +
                ", fat=" + fatPer100g +
                '}';
    }
}

