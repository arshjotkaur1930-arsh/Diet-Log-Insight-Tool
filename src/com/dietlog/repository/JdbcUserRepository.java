package com.dietlog.repository;

import java.sql.Connection;
import java.sql.PreparedStatement;
import java.sql.ResultSet;
import java.sql.SQLException;
import java.util.ArrayList;
import java.util.List;
import java.util.Optional;

import com.dietlog.model.UserProfile;
import com.dietlog.util.DBConnection;

public class JdbcUserRepository implements UserRepository {

    @Override
    public void save(UserProfile user) {

        String sql = "INSERT INTO users "
                + "(user_id, name, age, calories, protein, "
                + "carbohydrates, fat, created_date) "
                + "VALUES (?, ?, ?, ?, ?, ?, ?, ?)";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, user.getUserId());
            statement.setString(2, user.getName());
            statement.setInt(3, user.getAge());
            statement.setDouble(4, user.getDailyCalorieTarget());
            statement.setDouble(5, user.getProteinTarget());
            statement.setDouble(6, user.getCarbohydrateTarget());
            statement.setDouble(7, user.getFatTarget());
            statement.setDate(8,
                    java.sql.Date.valueOf(user.getCreatedDate()));

            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to save user profile.", e);
        }
    }

    @Override
    public Optional<UserProfile> findById(String userId) {

        String sql = "SELECT * FROM users WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                if (result.next()) {
                    return Optional.of(mapUser(result));
                }
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to find user profile.", e);
        }

        return Optional.empty();
    }

    @Override
    public List<UserProfile> findAll() {

        List<UserProfile> users = new ArrayList<>();

        String sql = "SELECT * FROM users";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql);
             ResultSet result = statement.executeQuery()) {

            while (result.next()) {
                users.add(mapUser(result));
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to retrieve user profiles.", e);
        }

        return users;
    }

    @Override
    public boolean existsById(String userId) {

        String sql = "SELECT COUNT(*) FROM users WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId);

            try (ResultSet result = statement.executeQuery()) {

                return result.next() && result.getInt(1) > 0;
            }

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to check user existence.", e);
        }
    }

    @Override
    public void deleteById(String userId) {

        String sql = "DELETE FROM users WHERE user_id = ?";

        try (Connection connection = DBConnection.getConnection();
             PreparedStatement statement =
                     connection.prepareStatement(sql)) {

            statement.setString(1, userId);
            statement.executeUpdate();

        } catch (SQLException e) {
            throw new IllegalStateException(
                    "Unable to delete user profile.", e);
        }
    }

    private UserProfile mapUser(ResultSet result)
            throws SQLException {

        return new UserProfile(
                result.getString("user_id"),
                result.getString("name"),
                result.getInt("age"),
                result.getDouble("calories"),
                result.getDouble("protein"),
                result.getDouble("carbohydrates"),
                result.getDouble("fat"),
                result.getDate("created_date").toLocalDate()
        );
    }
}