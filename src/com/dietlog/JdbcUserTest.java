package com.dietlog;

import java.util.Optional;

import com.dietlog.model.UserProfile;
import com.dietlog.repository.JdbcUserRepository;

public class JdbcUserTest {

    public static void main(String[] args) {

        JdbcUserRepository repository = new JdbcUserRepository();

        String testId = "USR-JDBC-TEST";

        try {

            // Remove an old test record if it exists
            repository.deleteById(testId);

            // Create a test user
            UserProfile user = new UserProfile(
                    testId,
                    "JDBC Test User",
                    21,
                    2000,
                    100,
                    250,
                    65
            );

            // Insert user into MySQL
            repository.save(user);

            System.out.println("1. User inserted successfully!");

            // Retrieve user from MySQL
            Optional<UserProfile> result =
                    repository.findById(testId);

            if (result.isPresent()) {
                System.out.println("2. User retrieved successfully!");
                System.out.println(result.get());
            }

            // Check user existence
            System.out.println(
                    "3. User exists: " + repository.existsById(testId)
            );

            // Display total users
            System.out.println(
                    "4. Total users: " + repository.findAll().size()
            );

            // Delete test user
            repository.deleteById(testId);

            System.out.println(
                    "5. User deleted: " + !repository.existsById(testId)
            );

        } catch (Exception e) {
            System.out.println("JDBC User Test Failed!");
            e.printStackTrace();
        }
    }
}