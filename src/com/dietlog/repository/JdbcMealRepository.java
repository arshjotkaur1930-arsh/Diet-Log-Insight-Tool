package com.dietlog.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.time.LocalDate;
import java.util.ArrayList;
import java.util.List;

import com.dietlog.model.MealEntry;
import com.dietlog.model.MealType;
import com.dietlog.util.DBConnection;

public class JdbcMealRepository implements MealRepository {

    @Override
    public void save(MealEntry entry) {

        String sql = "INSERT INTO meals "
                + "(entry_id, user_id, food_id, meal_type, "
                + "meal_date, quantity_in_grams) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, entry.getEntryId());
            statement.setString(2, entry.getUserId());
            statement.setString(3, entry.getFoodId());
            statement.setString(4, entry.getMealType().name());
            statement.setDate(5,
                    java.sql.Date.valueOf(entry.getDate()));
            statement.setDouble(6, entry.getQuantityInGrams());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to save meal entry.", e);
        }
    }

    @Override
    public List<MealEntry> findAll() {

        List<MealEntry> meals = new ArrayList<>();

        String sql = "SELECT * FROM meals";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                meals.add(mapMeal(result));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve meal entries.", e);
        }

        return meals;
    }

    @Override
    public List<MealEntry> findByUserId(String userId) {

        String sql = "SELECT * FROM meals WHERE user_id = ?";

        return executeMealQuery(sql, userId);
    }

    @Override
    public List<MealEntry> findByDate(LocalDate date) {

        String sql = "SELECT * FROM meals WHERE meal_date = ?";

        List<MealEntry> meals = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setDate(1, java.sql.Date.valueOf(date));

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    meals.add(mapMeal(result));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve meals by date.", e);
        }

        return meals;
    }

    @Override
    public List<MealEntry> findByUserIdAndDate(
            String userId, LocalDate date) {

        String sql = "SELECT * FROM meals "
                + "WHERE user_id = ? AND meal_date = ?";

        List<MealEntry> meals = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId);
            statement.setDate(2, java.sql.Date.valueOf(date));

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    meals.add(mapMeal(result));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve meals by user and date.", e);
        }

        return meals;
    }

    @Override
    public boolean existsById(String entryId) {

        String sql = "SELECT COUNT(*) FROM meals WHERE entry_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, entryId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next() && result.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to check meal existence.", e);
        }
    }

    @Override
    public void deleteById(String entryId) {

        String sql = "DELETE FROM meals WHERE entry_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, entryId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to delete meal entry.", e);
        }
    }

    private List<MealEntry> executeMealQuery(
            String sql, String userId) {

        List<MealEntry> meals = new ArrayList<>();

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                while (result.next()) {
                    meals.add(mapMeal(result));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve meal entries.", e);
        }

        return meals;
    }

    private MealEntry mapMeal(ResultSet result)
            throws SQLException {

        return new MealEntry(
                result.getString("entry_id"),
                result.getString("user_id"),
                result.getString("food_id"),
                MealType.valueOf(result.getString("meal_type")),
                result.getDate("meal_date").toLocalDate(),
                result.getDouble("quantity_in_grams")
        );
    }
}