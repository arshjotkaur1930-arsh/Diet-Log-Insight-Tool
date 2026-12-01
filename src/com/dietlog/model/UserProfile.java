package com.dietlog.model;

import java.time.LocalDate;
import java.util.Objects;

public class UserProfile {


/**
 * Represents a registered user of the Diet Log Insight Tool.
 * Stores personal information and daily nutritional targets.
 */

    private final String userId;
    private String name;
    private int age;
    private double dailyCalorieTarget;
    private double proteinTarget;
    private double carbohydrateTarget;
    private double fatTarget;
    private final LocalDate createdDate;

    public UserProfile(String userId, String name, int age,
                       double dailyCalorieTarget,
                       double proteinTarget,
                       double carbohydrateTarget,
                       double fatTarget) {

        this(userId, name, age, dailyCalorieTarget,
             proteinTarget, carbohydrateTarget, fatTarget,
             LocalDate.now());
    }

    public UserProfile(String userId, String name, int age,
                       double dailyCalorieTarget,
                       double proteinTarget,
                       double carbohydrateTarget,
                       double fatTarget,
                       LocalDate createdDate) {

        this.userId = requireText(userId, "User ID");
        this.name = requireText(name, "Name");

        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException(
                    "Age must be between 1 and 120.");
        }

        validateTarget(dailyCalorieTarget, "Calorie target");
        validateTarget(proteinTarget, "Protein target");
        validateTarget(carbohydrateTarget, "Carbohydrate target");
        validateTarget(fatTarget, "Fat target");

        if (createdDate == null) {
            throw new IllegalArgumentException(
                    "Created date cannot be null.");
        }

        this.age = age;
        this.dailyCalorieTarget = dailyCalorieTarget;
        this.proteinTarget = proteinTarget;
        this.carbohydrateTarget = carbohydrateTarget;
        this.fatTarget = fatTarget;
        this.createdDate = createdDate;
    }
    
    private static String requireText(String value, String fieldName) {
        if (value == null || value.isBlank()) {
            throw new IllegalArgumentException(fieldName + " cannot be empty.");
        }
        return value.trim();
    }

    private static void validateTarget(double value, String fieldName) {
        if (!Double.isFinite(value) || value <= 0) {
            throw new IllegalArgumentException(
                fieldName + " must be a positive finite number."
            );
        }
    }

    public String getUserId() {
        return userId;
    }

    public String getName() {
        return name;
    }

    public int getAge() {
        return age;
    }

    public double getDailyCalorieTarget() {
        return dailyCalorieTarget;
    }

    public double getProteinTarget() {
        return proteinTarget;
    }

    public double getCarbohydrateTarget() {
        return carbohydrateTarget;
    }

    public double getFatTarget() {
        return fatTarget;
    }

    public LocalDate getCreatedDate() {
        return createdDate;
    }

    public void setName(String name) {
        this.name = requireText(name, "Name");
    }

    public void setAge(int age) {
        if (age <= 0 || age > 120) {
            throw new IllegalArgumentException("Invalid age.");
        }
        this.age = age;
    }

    public void updateNutritionTargets(double calories,
                                       double protein,
                                       double carbohydrates,
                                       double fat) {

        validateTarget(calories, "Calorie target");
        validateTarget(protein, "Protein target");
        validateTarget(carbohydrates, "Carbohydrate target");
        validateTarget(fat, "Fat target");

        this.dailyCalorieTarget = calories;
        this.proteinTarget = protein;
        this.carbohydrateTarget = carbohydrates;
        this.fatTarget = fat;
    }

    @Override
    public boolean equals(Object object) {
        if (this == object) {
            return true;
        }

        if (!(object instanceof UserProfile other)) {
            return false;
        }

        return userId.equals(other.userId);
    }

    @Override
    public int hashCode() {
        return Objects.hash(userId);
    }

    @Override
    public String toString() {
        return "UserProfile{" +
                "userId='" + userId + '\'' +
                ", name='" + name + '\'' +
                ", age=" + age +
                ", dailyCalorieTarget=" + dailyCalorieTarget +
                ", proteinTarget=" + proteinTarget +
                ", carbohydrateTarget=" + carbohydrateTarget +
                ", fatTarget=" + fatTarget +
                ", createdDate=" + createdDate +
                '}';
    }
}


