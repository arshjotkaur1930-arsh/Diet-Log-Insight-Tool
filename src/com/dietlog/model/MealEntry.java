package com.dietlog.model;

import java.time.LocalDate;
import java.util.Objects;

/**
 * Represents an individual food consumption record.
 *
 * Each entry connects a user, food item, meal category,
 * consumption date and quantity.
 */
public class MealEntry {

    private final String entryId;
    private final String userId;
    private final String foodId;
    private final MealType mealType;
    private final LocalDate date;
    private final double quantityInGrams;

    public MealEntry(String entryId,
                     String userId,
                     String foodId,
                     MealType mealType,
                     LocalDate date,
                     double quantityInGrams) {

        this.entryId = validateText(entryId, "Entry ID");
        this.userId = validateText(userId, "User ID");
        this.foodId = validateText(foodId, "Food ID");

        this.mealType = Objects.requireNonNull(
                mealType, "Meal type cannot be null."
        );

        this.date = Objects.requireNonNull(
                date, "Date cannot be null."
        );

        if (!Double.isFinite(quantityInGrams)
                || quantityInGrams <= 0) {

            throw new IllegalArgumentException(
                    "Quantity must be a positive finite number."
            );
        }

        this.quantityInGrams = quantityInGrams;
    }

    private static String validateText(String value, String field) {

        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(
                    field + " cannot be empty."
            );
        }

        return value.trim();
    }

    public String getEntryId() {
        return entryId;
    }

    public String getUserId() {
        return userId;
    }

    public String getFoodId() {
        return foodId;
    }

    public MealType getMealType() {
        return mealType;
    }

    public LocalDate getDate() {
        return date;
    }

    public double getQuantityInGrams() {
        return quantityInGrams;
    }

    @Override
    public boolean equals(Object object) {

        if (this == object) {
            return true;
        }

        if (!(object instanceof MealEntry other)) {
            return false;
        }

        return entryId.equals(other.entryId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(entryId);
    }

    @Override
    public String toString() {

        return "MealEntry{" +
                "entryId='" + entryId + '\'' +
                ", userId='" + userId + '\'' +
                ", foodId='" + foodId + '\'' +
                ", mealType=" + mealType +
                ", date=" + date +
                ", quantityInGrams=" + quantityInGrams +
                '}';
    }
}