package com.dietlog.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dietlog.model.FoodItem;
import com.dietlog.util.DBConnection;

public class JdbcFoodRepository implements FoodRepository {

    @Override
    public void save(FoodItem food) {

        String sql = "INSERT INTO foods "
                + "(food_id, name, calories, protein, carbohydrates, fat) "
                + "VALUES (?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, food.getFoodId());
            statement.setString(2, food.getName());
            statement.setDouble(3, food.getCaloriesPer100g());
            statement.setDouble(4, food.getProteinPer100g());
            statement.setDouble(5, food.getCarbohydratesPer100g());
            statement.setDouble(6, food.getFatPer100g());

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to save food item.", e);
        }
    }

    @Override
    public Optional<FoodItem> findById(String foodId) {

        String sql = "SELECT * FROM foods WHERE food_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, foodId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapFood(result));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to find food item.", e);
        }

        return Optional.empty();
    }

    @Override
    public List<FoodItem> findAll() {

        List<FoodItem> foods = new ArrayList<>();

        String sql = "SELECT * FROM foods";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                foods.add(mapFood(result));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve food catalogue.", e);
        }

        return foods;
    }

    @Override
    public boolean existsById(String foodId) {

        String sql = "SELECT COUNT(*) FROM foods WHERE food_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, foodId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next() && result.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to check food existence.", e);
        }
    }

    @Override
    public void deleteById(String foodId) {

        String sql = "DELETE FROM foods WHERE food_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, foodId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to delete food item.", e);
        }
    }

    private FoodItem mapFood(ResultSet result)
            throws SQLException {

        return new FoodItem(
                result.getString("food_id"),
                result.getString("name"),
                result.getDouble("calories"),
                result.getDouble("protein"),
                result.getDouble("carbohydrates"),
                result.getDouble("fat")
        );
    }
}